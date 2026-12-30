//! Public headless session facade and C-ABI FFI for mobile (Android JNI / iOS Swift).
//!
//! Wraps [`crate::backend::Backend`] and [`crate::audio::AudioHandle`] without any
//! desktop windowing or `egui` dependencies.

use std::ffi::{CStr, CString, c_char};
use std::path::PathBuf;
use std::sync::Arc;
use std::sync::atomic::Ordering;
use std::time::Duration;

use crossbeam_channel::{Receiver, unbounded};
use serde::Serialize;

use crate::audio::{self, AudioCmd, AudioEvent, AudioHandle};
use crate::backend::{Backend, Req, Resp};
use crate::destination::Destination;
use crate::model::{Card, Link, Shelf, Track};

/// Live playback snapshot for mobile MediaSession / MPNowPlayingInfoCenter.
#[derive(Clone, Copy, Debug, Default, PartialEq, Serialize)]
pub struct PlaybackSnapshot {
    pub playing: bool,
    pub position_ms: u64,
    pub duration_ms: Option<u64>,
    pub volume: f32,
}

#[derive(Debug, Serialize)]
pub struct LyricPartPayload {
    pub start_ms: i32,
    pub dur_ms: i32,
    pub text: String,
}

#[derive(Debug, Serialize)]
pub struct LyricLinePayload {
    pub start_ms: i32,
    pub text: String,
    pub parts: Vec<LyricPartPayload>,
}

#[derive(Debug, Serialize)]
pub struct LyricSourcePayload {
    pub provider: String,
    pub synced: bool,
    pub word_synced: bool,
    pub lines: Vec<LyricLinePayload>,
}

#[derive(Debug, Serialize)]
pub struct MoodPayload {
    pub title: String,
    pub params: String,
    pub color: u32,
}

#[derive(Debug, Serialize)]
pub struct MoodGroupPayload {
    pub title: String,
    pub moods: Vec<MoodPayload>,
}

#[derive(Debug, Serialize)]
pub struct JamMemberPayload {
    pub id: String,
    pub name: String,
}

/// High-level events drained by the mobile host whenever `wake` fires.
#[derive(Debug, Serialize)]
#[serde(tag = "type", content = "data")]
pub enum MobileEvent {
    PlaybackStarted { generation: u64 },
    PlaybackFinished { generation: u64 },
    PlaybackEnding { generation: u64 },
    PlaybackError(String),
    HomeLoaded {
        shelves: Vec<Shelf>,
        continuation: Option<String>,
    },
    HomeMoreLoaded {
        shelves: Vec<Shelf>,
        continuation: Option<String>,
    },
    ExploreLoaded {
        new_albums: Vec<Card>,
        charts: Vec<Card>,
        top: Vec<Track>,
        moods: Vec<MoodGroupPayload>,
    },
    SearchResults {
        query: String,
        tracks: Vec<Track>,
        videos: Vec<Track>,
        albums: Vec<Card>,
        artists: Vec<Card>,
        playlists: Vec<Card>,
    },
    Suggestions {
        query: String,
        terms: Vec<String>,
        hits: Vec<Card>,
    },
    LyricsLoaded {
        video_id: String,
        synced: bool,
        lines: Vec<LyricLinePayload>,
        sources: Vec<LyricSourcePayload>,
    },
    LyricsTranslated {
        video_id: String,
        source: String,
        target: String,
        lines: Vec<Option<String>>,
    },
    JamWelcome {
        you: String,
        host: String,
        control: bool,
        queue: bool,
        members: Vec<JamMemberPayload>,
    },
    JamMembers {
        host: String,
        members: Vec<JamMemberPayload>,
    },
    JamControl {
        control: bool,
        queue: bool,
    },
    JamState {
        vid: String,
        pos_ms: u64,
        playing: bool,
        tracks: Vec<Track>,
    },
    JamTick {
        vid: String,
        pos_ms: u64,
        playing: bool,
    },
    JamNotice(String),
    JamClosed(String),
    JamReconnecting,
    VideoStreamLoaded {
        video_id: String,
        url: Option<String>,
        hls: Option<String>,
        user_agent: String,
        width: u32,
        height: u32,
    },
    Offline,
    BackendMessage(String),
}

#[cfg(target_os = "android")]
mod android_log {
    use std::ffi::CString;
    use std::os::raw::{c_char, c_int};

    unsafe extern "C" {
        fn __android_log_write(prio: c_int, tag: *const c_char, text: *const c_char) -> c_int;
    }

    struct Logger;

    impl log::Log for Logger {
        fn enabled(&self, metadata: &log::Metadata) -> bool {
            metadata.level() <= log::Level::Info
        }
        fn log(&self, record: &log::Record) {
            if !self.enabled(record.metadata()) {
                return;
            }
            let prio = match record.level() {
                log::Level::Error => 6,
                log::Level::Warn => 5,
                log::Level::Info => 4,
                log::Level::Debug => 3,
                log::Level::Trace => 2,
            };
            let tag = c"ndhvplay";
            if let Ok(msg) = CString::new(format!("[{}] {}", record.target(), record.args())) {
                unsafe { __android_log_write(prio, tag.as_ptr(), msg.as_ptr()) };
            }
        }
        fn flush(&self) {}
    }

    static LOGGER: Logger = Logger;

    pub fn init() {
        let _ = log::set_logger(&LOGGER);
        log::set_max_level(log::LevelFilter::Info);
        std::panic::set_hook(Box::new(|info| {
            let tag = c"ndhvplay";
            if let Ok(msg) = CString::new(format!("PANIC: {info}")) {
                unsafe { __android_log_write(6, tag.as_ptr(), msg.as_ptr()) };
            }
        }));
    }
}

/// Headless core session owning the audio engine and YouTube Music network runtime.
pub struct CoreSession {
    data_dir: PathBuf,
    backend: Backend,
    audio: AudioHandle,
    audio_rx: Receiver<AudioEvent>,
    resp_rx: Receiver<Resp>,
    jam: std::sync::Mutex<Option<crate::jam::Jam>>,
    wanted_video: std::sync::Mutex<Option<Arc<()>>>,
}

impl CoreSession {

/// Starts the audio engine and network backend using `data_dir` for caches and tokens.
    pub fn start(
        data_dir: PathBuf,
        language: Option<&str>,
        volume: f32,
        wake: Arc<dyn Fn() + Send + Sync>,
    ) -> anyhow::Result<Self> {
        #[cfg(target_os = "android")]
        android_log::init();
        crate::i18n::init(language);
        crate::proxy::init(&data_dir);

        let (audio_tx, audio_rx) = unbounded();
        let wake_audio = wake.clone();
        let audio = audio::spawn(volume.clamp(0.0, 1.0), true, Destination::default(), audio_tx, move || {
            wake_audio();
        });

        let (resp_tx, resp_rx) = unbounded();
        let backend = Backend::new(data_dir.clone(), resp_tx, audio.clone(), wake)?;

        crate::lyrics::set_netease_enabled(true);
        Ok(Self {
            data_dir,
            backend,
            audio,
            audio_rx,
            resp_rx,
            jam: std::sync::Mutex::new(None),
            wanted_video: std::sync::Mutex::new(None),
        })
    }

    /// Requests playback of `video_id` for `generation` (incremented per track change).
    pub fn play(&self, video_id: String, generation: u64, position_ms: Option<u64>) {
        self.audio.status.wanted_gen.store(generation, Ordering::Relaxed);
        self.backend.request(Req::Play {
            video_id,
            generation,
            at: position_ms.map(Duration::from_millis).unwrap_or(Duration::ZERO),
            report: true,
            song_of: None,
            song: None,
            ask: None,
        });
    }

    pub fn pause(&self) {
        self.audio.send(AudioCmd::Pause);
    }

    pub fn resume(&self) {
        self.audio.send(AudioCmd::Resume);
    }

    pub fn stop(&self) {
        self.audio.send(AudioCmd::Stop);
    }

    pub fn seek(&self, position_ms: u64) {
        self.audio.send(AudioCmd::Seek(Duration::from_millis(position_ms)));
    }

    pub fn set_volume(&self, volume: f32) {
        self.audio.set_volume(volume.clamp(0.0, 1.0));
    }

    pub fn apply_settings(&self, json: &str) {
        #[derive(serde::Deserialize)]
        struct SettingsPayload {
            gapless: Option<bool>,
            skip_silence: Option<bool>,
            crossfade_secs: Option<u32>,
            normalize: Option<String>,
            log_volume: Option<bool>,
            pause_fade: Option<bool>,
            eq_enabled: Option<bool>,
            eq_preset: Option<String>,
        }

        let Ok(p) = serde_json::from_str::<SettingsPayload>(json) else { return };
        if let Some(v) = p.gapless {
            self.audio.set_gapless(v);
        }
        if let Some(v) = p.skip_silence {
            self.audio.set_skip_silence(v);
        }
        if let Some(v) = p.crossfade_secs {
            self.audio.set_crossfade(v.min(12));
        }
        if let Some(ref norm) = p.normalize {
            let level = match norm.as_str() {
                "Off" => crate::audio::Normalize::Off,
                "Quiet" => crate::audio::Normalize::Quiet,
                "Loud" => crate::audio::Normalize::Loud,
                _ => crate::audio::Normalize::Normal,
            };
            self.audio.set_normalize(level);
        }
        if let Some(v) = p.log_volume {
            self.audio.set_log_volume(v);
        }
        if let Some(v) = p.pause_fade {
            self.audio.set_pause_fade(v);
        }
        if p.eq_enabled.is_some() || p.eq_preset.is_some() {
            let enabled = p.eq_enabled.unwrap_or(false);
            let preset_name = p.eq_preset.as_deref().unwrap_or("Flat");
            let gains = crate::audio::eq::PRESETS
                .iter()
                .find(|(name, _)| name.eq_ignore_ascii_case(preset_name))
                .map(|(_, g)| *g)
                .unwrap_or([0.0; 10]);
            self.audio.set_eq(enabled, &gains, true, 0);
        }
    }

    pub fn auth_status_json(&self) -> String {
        let configured = crate::auth::base_url().is_some();
        let session = crate::auth::load_session(&self.data_dir);
        serde_json::json!({
            "configured": configured,
            "authenticated": session.is_some(),
            "user": session.map(|s| s.user),
        })
        .to_string()
    }

    pub fn auth_sign_in_json(&self, email: &str, password: &str, device_id: &str) -> String {
        let Some(url) = crate::auth::base_url() else {
            return serde_json::json!({ "ok": false, "error": "Auth server is not configured" }).to_string();
        };
        let dev = (!device_id.trim().is_empty()).then_some(device_id.trim());
        match crate::auth::sign_in_with_device(&url, email, password, dev) {
            Ok(session) => {
                if let Err(e) = crate::auth::save_session(&self.data_dir, &session) {
                    log::warn!("failed to save auth session: {e:#}");
                }
                serde_json::json!({ "ok": true, "user": session.user }).to_string()
            }
            Err(err) => serde_json::json!({ "ok": false, "error": err }).to_string(),
        }
    }

    pub fn auth_sign_up_json(&self, name: &str, email: &str, password: &str, device_id: &str) -> String {
        let Some(url) = crate::auth::base_url() else {
            return serde_json::json!({ "ok": false, "error": "Auth server is not configured" }).to_string();
        };
        let dev = (!device_id.trim().is_empty()).then_some(device_id.trim());
        match crate::auth::sign_up_with_device(&url, name, email, password, dev) {
            Ok(session) => {
                if let Err(e) = crate::auth::save_session(&self.data_dir, &session) {
                    log::warn!("failed to save auth session: {e:#}");
                }
                serde_json::json!({ "ok": true, "user": session.user }).to_string()
            }
            Err(err) => serde_json::json!({ "ok": false, "error": err }).to_string(),
        }
    }

    pub fn auth_verify_json(&self) -> String {
        let Some(url) = crate::auth::base_url() else {
            return serde_json::json!({ "status": "unconfigured" }).to_string();
        };
        let Some(session) = crate::auth::load_session(&self.data_dir) else {
            return serde_json::json!({ "status": "none" }).to_string();
        };
        match crate::auth::verify_session(&url, &session) {
            crate::auth::VerifyOutcome::Valid(updated) => {
                let _ = crate::auth::save_session(&self.data_dir, &updated);
                serde_json::json!({ "status": "valid", "user": updated.user }).to_string()
            }
            crate::auth::VerifyOutcome::Invalid => {
                crate::auth::clear_session(&self.data_dir);
                serde_json::json!({ "status": "invalid" }).to_string()
            }
            crate::auth::VerifyOutcome::Offline => {
                serde_json::json!({ "status": "offline", "user": session.user }).to_string()
            }
        }
    }

    pub fn auth_sign_out(&self) {
        if let (Some(url), Some(session)) = (crate::auth::base_url(), crate::auth::load_session(&self.data_dir)) {
            crate::auth::sign_out(&url, &session);
        }
        crate::auth::clear_session(&self.data_dir);
    }

    pub fn auth_oauth_url_json(&self, provider: &str, device_id: &str) -> String {
        let Some(base_url) = crate::auth::base_url() else {
            return serde_json::json!({ "ok": false, "error": "Auth is not configured" }).to_string();
        };
        let url = crate::auth::oauth_start_url(&base_url, provider, "android", None, Some(device_id));
        serde_json::json!({ "ok": true, "url": url }).to_string()
    }

    pub fn auth_save_oauth_json(&self, token: String, id: String, name: String, email: String) -> String {
        let session = crate::auth::Session {
            token: Some(token),
            cookie: None,
            user: crate::auth::User { id, name, email },
        };
        if let Err(e) = crate::auth::save_session(&self.data_dir, &session) {
            return serde_json::json!({ "ok": false, "error": e.to_string() }).to_string();
        }
        serde_json::json!({ "ok": true, "user": session.user }).to_string()
    }

    fn sync_endpoint(&self) -> Option<String> {
        let raw = std::env::var("NDHVPLAY_AUTH_API_URL")
            .ok()
            .or_else(|| option_env!("NDHVPLAY_AUTH_API_URL").map(str::to_owned))?;
        let trimmed = raw.trim().trim_end_matches('/');
        if trimmed.is_empty() {
            return None;
        }
        let base = trimmed.strip_suffix("/api/auth").unwrap_or(trimmed);
        Some(format!("{base}/api/user/sync"))
    }

    pub fn user_sync_pull_json(&self) -> String {
        let Some(url) = self.sync_endpoint() else {
            return serde_json::json!({ "ok": false, "unconfigured": true }).to_string();
        };
        let Some(session) = crate::auth::load_session(&self.data_dir) else {
            return serde_json::json!({ "ok": false, "error": "Not signed in" }).to_string();
        };
        let Ok(rt) = tokio::runtime::Builder::new_current_thread().enable_all().build() else {
            return serde_json::json!({ "ok": false, "error": "Runtime error" }).to_string();
        };
        rt.block_on(async move {
            let client = crate::proxy::http();
            let mut req = client.get(&url);
            if let Some(tok) = session.token.as_deref().filter(|t| !t.is_empty()) {
                req = req.bearer_auth(tok);
            }
            if let Some(cookie) = session.cookie.as_deref().filter(|c| !c.is_empty()) {
                req = req.header(reqwest::header::COOKIE, cookie);
            }
            match req.send().await {
                Ok(resp) if resp.status().is_success() => resp
                    .text()
                    .await
                    .unwrap_or_else(|_| serde_json::json!({ "ok": false }).to_string()),
                Ok(resp) => serde_json::json!({ "ok": false, "status": resp.status().as_u16() }).to_string(),
                Err(e) => serde_json::json!({ "ok": false, "error": e.to_string() }).to_string(),
            }
        })
    }

    pub fn user_sync_push_json(&self, payload_json: &str) -> String {
        let Some(url) = self.sync_endpoint() else {
            return serde_json::json!({ "ok": false, "unconfigured": true }).to_string();
        };
        let Some(session) = crate::auth::load_session(&self.data_dir) else {
            return serde_json::json!({ "ok": false, "error": "Not signed in" }).to_string();
        };
        let Ok(rt) = tokio::runtime::Builder::new_current_thread().enable_all().build() else {
            return serde_json::json!({ "ok": false, "error": "Runtime error" }).to_string();
        };
        let body_str = payload_json.to_owned();
        rt.block_on(async move {
            let client = crate::proxy::http();
            let mut req = client
                .post(&url)
                .header(reqwest::header::CONTENT_TYPE, "application/json")
                .body(body_str);
            if let Some(tok) = session.token.as_deref().filter(|t| !t.is_empty()) {
                req = req.bearer_auth(tok);
            }
            if let Some(cookie) = session.cookie.as_deref().filter(|c| !c.is_empty()) {
                req = req.header(reqwest::header::COOKIE, cookie);
            }
            match req.send().await {
                Ok(resp) if resp.status().is_success() => serde_json::json!({ "ok": true }).to_string(),
                Ok(resp) => serde_json::json!({ "ok": false, "status": resp.status().as_u16() }).to_string(),
                Err(e) => serde_json::json!({ "ok": false, "error": e.to_string() }).to_string(),
            }
        })
    }

    pub fn jam_start_json(&self, name: &str) -> String {
        let code = crate::jam::new_code();
        let display = if name.trim().is_empty() { "Guest" } else { name.trim() };
        let conn = crate::jam::Jam::start(&self.backend, code.clone(), true, display.to_owned());
        *self.jam.lock().unwrap() = Some(conn);
        serde_json::json!({
            "ok": true,
            "code": code,
            "share_link": crate::jam::share_link(&code),
        })
        .to_string()
    }

    pub fn jam_join_json(&self, code: &str, name: &str) -> String {
        let Some(norm) = crate::jam::normalize_code(code) else {
            return serde_json::json!({ "ok": false, "error": "Kode room tidak valid (harus 6 karakter)." }).to_string();
        };
        let display = if name.trim().is_empty() { "Guest" } else { name.trim() };
        let conn = crate::jam::Jam::start(&self.backend, norm.clone(), false, display.to_owned());
        *self.jam.lock().unwrap() = Some(conn);
        serde_json::json!({
            "ok": true,
            "code": norm,
            "share_link": crate::jam::share_link(&norm),
        })
        .to_string()
    }

    pub fn jam_leave(&self, end_room: bool) {
        if let Some(j) = self.jam.lock().unwrap().take() {
            if end_room {
                j.end();
            } else {
                j.leave();
            }
        }
    }

    pub fn jam_set_control(&self, control: bool, queue: bool) {
        if let Some(j) = self.jam.lock().unwrap().as_ref() {
            j.set_control(control, queue);
        }
    }

    pub fn jam_sync_host(&self, video_id: &str, title: &str, artist: &str, duration_sec: Option<u32>, playing: bool, pos_ms: u64) {
        let guard = self.jam.lock().unwrap();
        let Some(j) = guard.as_ref() else { return };
        let track = Track {
            id: video_id.to_owned(),
            title: title.to_owned(),
            artists: if artist.is_empty() { Vec::new() } else { vec![Link { name: artist.to_owned(), id: None }] },
            album: None,
            duration: duration_sec,
            thumbs: Vec::new(),
            track_nr: None,
            plays: None,
            music_video: false,
            video: false,
            explicit: false,
            stands_for: None,
        };
        j.send_state(&crate::jam::RoomState {
            queue: vec![track],
            index: 0,
            by: std::collections::HashMap::new(),
            owner: std::collections::HashMap::new(),
            entries: Vec::new(),
            vid: video_id.to_owned(),
            pos: pos_ms,
            playing,
            play_now: false,
            guest_waiting: crate::jam::GuestCap::default(),
        });
    }

    /// Sends a search query to YouTube Music.
    pub fn search(&self, query: String) {
        self.backend.request(Req::Search(query));
    }

    /// Requests live search suggestions and top hits for `query`.
    pub fn suggest(&self, query: String, round: u64) {
        self.backend.request(Req::Suggest { query, round });
    }

    /// Requests the Home feed.
    pub fn load_home(&self) {
        self.backend.request(Req::Home(None, false));
    }

    /// Requests the Explore feed (new releases, charts, top songs, moods & genres).
    pub fn load_explore(&self) {
        self.backend.request(Req::Explore(Vec::new()));
    }

    /// Requests the next page of the Home feed using a continuation token.
    pub fn load_home_more(&self, token: String) {
        self.backend.request(Req::HomeMore(token, false));
    }

    /// Requests synced/plain lyrics for a track.
    pub fn request_video(&self, video_id: String, max_height: u32) {
        let token = Arc::new(());
        let weak = Arc::downgrade(&token);
        *self.wanted_video.lock().unwrap() = Some(token);
        self.backend.request(Req::VideoStream {
            video_id,
            max_height,
            wanted: weak,
        });
    }

    pub fn load_lyrics(&self, video_id: String, title: String, artist: String, duration_sec: Option<u32>) {
        let track = Track {
            id: video_id,
            title,
            artists: if artist.is_empty() { vec![] } else { vec![Link { name: artist, id: None }] },
            album: None,
            duration: duration_sec,
            thumbs: vec![],
            track_nr: None,
            plays: None,
            music_video: false,
            video: false,
            explicit: false,
            stands_for: None,
        };
        self.backend.request(Req::Lyrics { track, edit: 0 });
    }

    pub fn translate_lyrics(&self, video_id: String, source: String, lines: Vec<String>, target: String, generation: u64) {
        self.backend.request(Req::LyricsExtras {
            video_id,
            source,
            lines,
            lang: None,
            target,
            translate: true,
            generation,
        });
    }

    /// Returns the current playback state without blocking.
    pub fn playback_snapshot(&self) -> PlaybackSnapshot {
        PlaybackSnapshot {
            playing: self.audio.status.playing.load(Ordering::Relaxed),
            position_ms: self.audio.status.position().as_millis() as u64,
            duration_ms: self.audio.status.duration().map(|d| d.as_millis() as u64),
            volume: self.audio.volume(),
        }
    }

    /// Drains pending audio and backend events without blocking.
    pub fn poll_events(&self) -> Vec<MobileEvent> {
        let mut out = Vec::new();
        while let Ok(ev) = self.audio_rx.try_recv() {
            match ev {
                AudioEvent::Started { generation } => out.push(MobileEvent::PlaybackStarted { generation }),
                AudioEvent::Finished { generation } => out.push(MobileEvent::PlaybackFinished { generation }),
                AudioEvent::Ending { generation } => out.push(MobileEvent::PlaybackEnding { generation }),
                AudioEvent::Error(msg) => out.push(MobileEvent::PlaybackError(msg)),
                AudioEvent::Interrupted { failure, .. } => out.push(MobileEvent::PlaybackError(failure.reason)),
                AudioEvent::PrepareNext { .. } | AudioEvent::GaplessAdvanced { .. } => {}
            }
        }
        while let Ok(resp) = self.resp_rx.try_recv() {
            match resp {
                Resp::Error(error) => out.push(MobileEvent::PlaybackError(error)),
                Resp::PlayError { msg, .. } => out.push(MobileEvent::PlaybackError(msg)),
                Resp::Offline => out.push(MobileEvent::Offline),
                Resp::Home(page) => out.push(MobileEvent::HomeLoaded {
                    shelves: page.shelves,
                    continuation: page.continuation,
                }),
                Resp::HomeMore(page) => out.push(MobileEvent::HomeMoreLoaded {
                    shelves: page.shelves,
                    continuation: page.continuation,
                }),
                Resp::Explore(ex) => out.push(MobileEvent::ExploreLoaded {
                    new_albums: ex.new_albums,
                    charts: ex.charts,
                    top: ex.top,
                    moods: ex.moods
                        .into_iter()
                        .map(|g| MoodGroupPayload {
                            title: g.title,
                            moods: g.moods
                                .into_iter()
                                .map(|m| MoodPayload { title: m.title, params: m.params, color: m.color })
                                .collect(),
                        })
                        .collect(),
                }),
                Resp::Search(results) => out.push(MobileEvent::SearchResults {
                    query: results.query,
                    tracks: results.tracks,
                    videos: results.videos,
                    albums: results.albums,
                    artists: results.artists,
                    playlists: results.playlists,
                }),
                Resp::Suggest { query, terms, hits, .. } => out.push(MobileEvent::Suggestions {
                    query,
                    terms: terms.into_iter().map(|s| s.text).collect(),
                    hits,
                }),
                Resp::Lyrics { video_id, lyrics, .. } => {
                    let sources: Vec<LyricSourcePayload> = lyrics
                        .sources
                        .iter()
                        .filter_map(|src| {
                            let lines: Vec<LyricLinePayload> = src
                                .lines
                                .iter()
                                .filter(|l| !l.text.trim().is_empty())
                                .map(|l| LyricLinePayload {
                                    start_ms: l.start,
                                    text: l.text.clone(),
                                    parts: l
                                        .parts
                                        .iter()
                                        .filter(|p| !p.bg)
                                        .map(|p| LyricPartPayload {
                                            start_ms: p.start,
                                            dur_ms: p.dur,
                                            text: p.text.clone(),
                                        })
                                        .collect(),
                                })
                                .collect();
                            if lines.is_empty() {
                                return None;
                            }
                            let word_synced = matches!(src.sync, crate::lyrics::Sync::Word)
                                || lines.iter().any(|l| !l.parts.is_empty());
                            Some(LyricSourcePayload {
                                provider: format!("{:?}", src.provider),
                                synced: !matches!(src.sync, crate::lyrics::Sync::None),
                                word_synced,
                                lines,
                            })
                        })
                        .collect();
                    let chosen = sources
                        .iter()
                        .find(|s| s.word_synced)
                        .or_else(|| sources.iter().find(|s| s.synced))
                        .or_else(|| sources.first());
                    let synced = chosen.is_some_and(|s| s.synced);
                    let lines = chosen
                        .map(|s| {
                            s.lines
                                .iter()
                                .map(|l| LyricLinePayload {
                                    start_ms: l.start_ms,
                                    text: l.text.clone(),
                                    parts: l
                                        .parts
                                        .iter()
                                        .map(|p| LyricPartPayload {
                                            start_ms: p.start_ms,
                                            dur_ms: p.dur_ms,
                                            text: p.text.clone(),
                                        })
                                        .collect(),
                                })
                                .collect()
                        })
                        .unwrap_or_default();
                    out.push(MobileEvent::LyricsLoaded { video_id, synced, lines, sources });
                }
                Resp::LyricsExtras { video_id, source, target, extras, .. } => {
                    out.push(MobileEvent::LyricsTranslated {
                        video_id,
                        source,
                        target,
                        lines: extras.trans,
                    });
                }
                Resp::VideoStream { video_id, stream, .. } => {
                    let (url, hls, user_agent, width, height) = match stream {
                        Some(s) => (Some(s.url), s.hls, s.user_agent, s.width, s.height),
                        None => (None, None, String::new(), 0, 0),
                    };
                    out.push(MobileEvent::VideoStreamLoaded {
                        video_id,
                        url,
                        hls,
                        user_agent,
                        width,
                        height,
                    });
                }
                other => out.push(MobileEvent::BackendMessage(format!("{:?}", std::mem::discriminant(&other)))),
            }
        }
        if let Some(j) = self.jam.lock().unwrap().as_ref() {
            while let Some(ev) = j.try_recv() {
                match ev {
                    crate::jam::Event::Welcome { you, host, control, queue, members } => {
                        out.push(MobileEvent::JamWelcome {
                            you,
                            host,
                            control,
                            queue,
                            members: members
                                .into_iter()
                                .map(|m| JamMemberPayload { id: m.id, name: m.name })
                                .collect(),
                        });
                    }
                    crate::jam::Event::Members { host, members } => {
                        out.push(MobileEvent::JamMembers {
                            host,
                            members: members
                                .into_iter()
                                .map(|m| JamMemberPayload { id: m.id, name: m.name })
                                .collect(),
                        });
                    }
                    crate::jam::Event::Control { on, queue } => {
                        out.push(MobileEvent::JamControl { control: on, queue });
                    }
                    crate::jam::Event::State(s, at) => {
                        out.push(MobileEvent::JamState {
                            vid: s.vid.clone(),
                            pos_ms: crate::jam::Tick { vid: s.vid, pos: s.pos, playing: s.playing }
                                .position_at(at)
                                .as_millis() as u64,
                            playing: s.playing,
                            tracks: s.queue,
                        });
                    }
                    crate::jam::Event::Tick(t, at) => {
                        out.push(MobileEvent::JamTick {
                            vid: t.vid.clone(),
                            pos_ms: t.position_at(at).as_millis() as u64,
                            playing: t.playing,
                        });
                    }
                    crate::jam::Event::Notice(msg) => out.push(MobileEvent::JamNotice(msg)),
                    crate::jam::Event::Closed(msg) => out.push(MobileEvent::JamClosed(msg)),
                    crate::jam::Event::Reconnecting => out.push(MobileEvent::JamReconnecting),
                    crate::jam::Event::Req { .. } => {}
                }
            }
        }
        out
    }
}

/// C-ABI FFI entry points for Android (JNI/JNA) and iOS (Swift).
pub mod ffi {
    use super::*;

    unsafe fn cstr_to_str<'a>(ptr: *const c_char) -> Option<&'a str> {
        if ptr.is_null() {
            return None;
        }
        // SAFETY: caller guarantees `ptr` is a valid NUL-terminated C string.
        unsafe { CStr::from_ptr(ptr) }.to_str().ok()
    }

    fn to_c_string(s: String) -> *mut c_char {
        CString::new(s).map(CString::into_raw).unwrap_or(std::ptr::null_mut())
    }

    /// Starts a headless [`CoreSession`] and returns an opaque pointer, or null on failure.
    ///
    /// # Safety
    /// `data_dir` must be a valid NUL-terminated UTF-8 path string, and `language` must
    /// either be null or a valid NUL-terminated UTF-8 string.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_start(
        data_dir: *const c_char,
        language: *const c_char,
        volume: f32,
    ) -> *mut CoreSession {
        let Some(dir) = (unsafe { cstr_to_str(data_dir) }) else {
            return std::ptr::null_mut();
        };
        let lang = unsafe { cstr_to_str(language) };
        match CoreSession::start(PathBuf::from(dir), lang, volume, Arc::new(|| {})) {
            Ok(session) => Box::into_raw(Box::new(session)),
            Err(err) => {
                log::error!("ndhvplay_start failed: {err:#}");
                std::ptr::null_mut()
            }
        }
    }

    /// Destroys a [`CoreSession`] previously created by [`ndhvplay_start`].
    ///
    /// # Safety
    /// `session` must be null or a pointer returned by [`ndhvplay_start`] that has not
    /// already been freed.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_destroy(session: *mut CoreSession) {
        if !session.is_null() {
            // SAFETY: caller transfers ownership of `session` back to Rust.
            drop(unsafe { Box::from_raw(session) });
        }
    }

    /// Requests playback of `video_id`. Pass a negative `position_ms` to start from 0.
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer and `video_id` a valid NUL-terminated UTF-8 string.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_play(
        session: *mut CoreSession,
        video_id: *const c_char,
        generation: u64,
        position_ms: i64,
    ) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(id) = (unsafe { cstr_to_str(video_id) }) else { return };
        let pos = (position_ms >= 0).then_some(position_ms as u64);
        s.play(id.to_owned(), generation, pos);
    }

    /// Pauses playback.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_pause(session: *mut CoreSession) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.pause();
        }
    }

    /// Resumes playback.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_resume(session: *mut CoreSession) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.resume();
        }
    }

    /// Stops playback.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_stop(session: *mut CoreSession) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.stop();
        }
    }

    /// Seeks to `position_ms`.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_seek(session: *mut CoreSession, position_ms: u64) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.seek(position_ms);
        }
    }

    /// Sets output volume in `0.0..=1.0`.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_set_volume(session: *mut CoreSession, volume: f32) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.set_volume(volume);
        }
    }

    /// Applies mobile audio/playback settings serialized as JSON.
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer and `json` a valid NUL-terminated UTF-8 string.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_apply_settings(session: *mut CoreSession, json: *const c_char) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(j) = (unsafe { cstr_to_str(json) }) else { return };
        s.apply_settings(j);
    }

    /// Returns current Neon Auth status as JSON. Caller must free with [`ndhvplay_free_string`].
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_auth_status_json(session: *mut CoreSession) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else {
            return std::ptr::null_mut();
        };
        to_c_string(s.auth_status_json())
    }

    /// Signs in with email and password against Neon Auth. Caller must free with [`ndhvplay_free_string`].
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer; `email` and `password` must be valid NUL-terminated UTF-8 strings.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_auth_sign_in_json(
        session: *mut CoreSession,
        email: *const c_char,
        password: *const c_char,
        device_id: *const c_char,
    ) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else {
            return std::ptr::null_mut();
        };
        let e = unsafe { cstr_to_str(email) }.unwrap_or_default();
        let p = unsafe { cstr_to_str(password) }.unwrap_or_default();
        let d = unsafe { cstr_to_str(device_id) }.unwrap_or_default();
        to_c_string(s.auth_sign_in_json(e, p, d))
    }

    /// Registers a new account against Neon Auth. Caller must free with [`ndhvplay_free_string`].
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer; `name`, `email`, and `password` must be valid NUL-terminated UTF-8 strings.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_auth_sign_up_json(
        session: *mut CoreSession,
        name: *const c_char,
        email: *const c_char,
        password: *const c_char,
        device_id: *const c_char,
    ) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else {
            return std::ptr::null_mut();
        };
        let n = unsafe { cstr_to_str(name) }.unwrap_or_default();
        let e = unsafe { cstr_to_str(email) }.unwrap_or_default();
        let p = unsafe { cstr_to_str(password) }.unwrap_or_default();
        let d = unsafe { cstr_to_str(device_id) }.unwrap_or_default();
        to_c_string(s.auth_sign_up_json(n, e, p, d))
    }

    /// Verifies the stored Neon Auth session. Caller must free with [`ndhvplay_free_string`].
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_auth_verify_json(session: *mut CoreSession) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else {
            return std::ptr::null_mut();
        };
        to_c_string(s.auth_verify_json())
    }

    /// Signs out of Neon Auth and clears the stored session.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_auth_sign_out(session: *mut CoreSession) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.auth_sign_out();
        }
    }

    /// Returns the OAuth browser URL for `provider` ("google" or "facebook"). Caller must free with [`ndhvplay_free_string`].
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_auth_oauth_url_json(
        session: *mut CoreSession,
        provider: *const c_char,
        device_id: *const c_char,
    ) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else { return std::ptr::null_mut() };
        let p = unsafe { cstr_to_str(provider) }.unwrap_or("google");
        let dev = unsafe { cstr_to_str(device_id) }.unwrap_or_default();
        to_c_string(s.auth_oauth_url_json(p, dev))
    }

    /// Saves an OAuth session received from the `ndhvplay://auth` deep link. Caller must free with [`ndhvplay_free_string`].
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_auth_save_oauth_json(
        session: *mut CoreSession,
        token: *const c_char,
        id: *const c_char,
        name: *const c_char,
        email: *const c_char,
    ) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else { return std::ptr::null_mut() };
        let tok = unsafe { cstr_to_str(token) }.unwrap_or_default().to_owned();
        let uid = unsafe { cstr_to_str(id) }.unwrap_or_default().to_owned();
        let uname = unsafe { cstr_to_str(name) }.unwrap_or_default().to_owned();
        let uemail = unsafe { cstr_to_str(email) }.unwrap_or_default().to_owned();
        to_c_string(s.auth_save_oauth_json(tok, uid, uname, uemail))
    }

    /// Pulls synced user data JSON from the backend. Caller must free with [`ndhvplay_free_string`].
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_user_sync_pull_json(session: *mut CoreSession) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else { return std::ptr::null_mut() };
        to_c_string(s.user_sync_pull_json())
    }

    /// Pushes user data JSON to the backend. Caller must free with [`ndhvplay_free_string`].
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_user_sync_push_json(
        session: *mut CoreSession,
        payload_json: *const c_char,
    ) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else { return std::ptr::null_mut() };
        let body = unsafe { cstr_to_str(payload_json) }.unwrap_or("{}");
        to_c_string(s.user_sync_push_json(body))
    }

    /// Starts a Listen Together room as host. Caller must free with [`ndhvplay_free_string`].
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_jam_start_json(
        session: *mut CoreSession,
        name: *const c_char,
    ) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else { return std::ptr::null_mut() };
        let n = unsafe { cstr_to_str(name) }.unwrap_or("Guest");
        to_c_string(s.jam_start_json(n))
    }

    /// Joins an existing Listen Together room by code. Caller must free with [`ndhvplay_free_string`].
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_jam_join_json(
        session: *mut CoreSession,
        code: *const c_char,
        name: *const c_char,
    ) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else { return std::ptr::null_mut() };
        let c = unsafe { cstr_to_str(code) }.unwrap_or_default();
        let n = unsafe { cstr_to_str(name) }.unwrap_or("Guest");
        to_c_string(s.jam_join_json(c, n))
    }

    /// Leaves or ends the current Listen Together room.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_jam_leave(session: *mut CoreSession, end_room: bool) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.jam_leave(end_room);
        }
    }

    /// Sets Listen Together guest permissions as host.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_jam_set_control(session: *mut CoreSession, control: bool, queue: bool) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.jam_set_control(control, queue);
        }
    }

    /// Broadcasts host playback state to the Listen Together room.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_jam_sync_host(
        session: *mut CoreSession,
        video_id: *const c_char,
        title: *const c_char,
        artist: *const c_char,
        duration_sec: i32,
        playing: bool,
        pos_ms: u64,
    ) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let vid = unsafe { cstr_to_str(video_id) }.unwrap_or_default();
        if vid.is_empty() {
            return;
        }
        let t = unsafe { cstr_to_str(title) }.unwrap_or_default();
        let a = unsafe { cstr_to_str(artist) }.unwrap_or_default();
        let dur = (duration_sec >= 0).then_some(duration_sec as u32);
        s.jam_sync_host(vid, t, a, dur, playing, pos_ms);
    }

    /// Sends a search query.
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer and `query` a valid NUL-terminated UTF-8 string.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_search(session: *mut CoreSession, query: *const c_char) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(q) = (unsafe { cstr_to_str(query) }) else { return };
        s.search(q.to_owned());
    }

    /// Requests live search suggestions for `query`.
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer and `query` a valid NUL-terminated UTF-8 string.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_suggest(session: *mut CoreSession, query: *const c_char, round: u64) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(q) = (unsafe { cstr_to_str(query) }) else { return };
        s.suggest(q.to_owned(), round);
    }

    /// Requests the Home feed.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_load_home(session: *mut CoreSession) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.load_home();
        }
    }

    /// Requests the Explore feed.
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_load_explore(session: *mut CoreSession) {
        if let Some(s) = unsafe { session.as_ref() } {
            s.load_explore();
        }
    }

    /// Requests the next page of the Home feed using `token`.
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer and `token` a valid NUL-terminated UTF-8 string.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_load_home_more(session: *mut CoreSession, token: *const c_char) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(tok) = (unsafe { cstr_to_str(token) }) else { return };
        if !tok.is_empty() {
            s.load_home_more(tok.to_owned());
        }
    }

    /// Requests lyrics for a track. Pass a negative `duration_sec` when unknown.
    ///
    /// # Safety
    /// `session` must be a valid [`CoreSession`] pointer; `video_id`, `title`, and `artist`
    /// must be valid NUL-terminated UTF-8 strings (or null for `artist`).
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_request_video(
        session: *mut CoreSession,
        video_id: *const c_char,
        max_height: u32,
    ) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(id) = (unsafe { cstr_to_str(video_id) }) else { return };
        if !id.is_empty() {
            s.request_video(id.to_owned(), max_height.max(240));
        }
    }

    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_translate_lyrics(
        session: *mut CoreSession,
        video_id: *const c_char,
        source: *const c_char,
        lines_json: *const c_char,
        target: *const c_char,
        generation: u64,
    ) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(id) = (unsafe { cstr_to_str(video_id) }) else { return };
        let src = unsafe { cstr_to_str(source) }.unwrap_or_default();
        let raw_lines = unsafe { cstr_to_str(lines_json) }.unwrap_or("[]");
        let tgt = unsafe { cstr_to_str(target) }.unwrap_or("id");
        let lines: Vec<String> = serde_json::from_str(raw_lines).unwrap_or_default();
        if !lines.is_empty() {
            s.translate_lyrics(id.to_owned(), src.to_owned(), lines, tgt.to_owned(), generation);
        }
    }

    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_load_lyrics(
        session: *mut CoreSession,
        video_id: *const c_char,
        title: *const c_char,
        artist: *const c_char,
        duration_sec: i32,
    ) {
        let Some(s) = (unsafe { session.as_ref() }) else { return };
        let Some(id) = (unsafe { cstr_to_str(video_id) }) else { return };
        let t = unsafe { cstr_to_str(title) }.unwrap_or_default();
        let a = unsafe { cstr_to_str(artist) }.unwrap_or_default();
        let dur = (duration_sec >= 0).then_some(duration_sec as u32);
        s.load_lyrics(id.to_owned(), t.to_owned(), a.to_owned(), dur);
    }

    /// Returns the current [`PlaybackSnapshot`] serialized as JSON. Caller must free with [`ndhvplay_free_string`].
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_playback_snapshot_json(session: *mut CoreSession) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else {
            return std::ptr::null_mut();
        };
        serde_json::to_string(&s.playback_snapshot()).map(to_c_string).unwrap_or(std::ptr::null_mut())
    }

    /// Drains pending [`MobileEvent`]s as a JSON array. Caller must free with [`ndhvplay_free_string`].
    ///
    /// # Safety
    /// `session` must be null or a valid [`CoreSession`] pointer.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_poll_events_json(session: *mut CoreSession) -> *mut c_char {
        let Some(s) = (unsafe { session.as_ref() }) else {
            return std::ptr::null_mut();
        };
        serde_json::to_string(&s.poll_events()).map(to_c_string).unwrap_or(std::ptr::null_mut())
    }

    /// Frees a C string returned by this module.
    ///
    /// # Safety
    /// `ptr` must be null or a pointer returned by a `ndhvplay_*_json` function that has not been freed.
    #[unsafe(no_mangle)]
    pub unsafe extern "C" fn ndhvplay_free_string(ptr: *mut c_char) {
        if !ptr.is_null() {
            // SAFETY: caller transfers ownership of `ptr` back to Rust.
            drop(unsafe { CString::from_raw(ptr) });
        }
    }
}

/// Initializes `ndk_context` with the Android `JavaVM` and `Context` before `cpal` opens audio.
#[cfg(target_os = "android")]
#[unsafe(no_mangle)]
pub extern "system" fn Java_com_ndhvplay_app_NdhvplayAndroidBridge_initContext<'local>(
    mut unowned_env: jni::EnvUnowned<'local>,
    _class: jni::objects::JClass<'local>,
    context: jni::objects::JObject<'local>,
) {
    static ONCE: std::sync::Once = std::sync::Once::new();
    ONCE.call_once(|| {
        let _ = unowned_env.with_env(|env| -> jni::errors::Result<()> {
            let vm = env.get_java_vm()?;
            let global = env.new_global_ref(context)?;
            let vm_ptr = vm.get_raw();
            let ctx_ptr = global.as_raw();
            std::mem::forget(global);
            unsafe { ndk_context::initialize_android_context(vm_ptr.cast(), ctx_ptr.cast()) };
            Ok(())
        });
    });
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn mobile_events_and_snapshot_serialize_to_json() {
        let snap = PlaybackSnapshot {
            playing: true,
            position_ms: 12_345,
            duration_ms: Some(180_000),
            volume: 0.75,
        };
        let snap_json = serde_json::to_string(&snap).unwrap();
        assert!(snap_json.contains("\"playing\":true"));
        assert!(snap_json.contains("\"position_ms\":12345"));

        let events = vec![
            MobileEvent::PlaybackStarted { generation: 3 },
            MobileEvent::PlaybackError("network timeout".to_owned()),
            MobileEvent::Offline,
        ];
        let ev_json = serde_json::to_string(&events).unwrap();
        assert!(ev_json.contains("\"type\":\"PlaybackStarted\""));
        assert!(ev_json.contains("\"type\":\"PlaybackError\""));
        assert!(ev_json.contains("\"type\":\"Offline\""));
    }
}
