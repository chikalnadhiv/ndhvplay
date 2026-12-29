import AVFoundation
import Foundation
import MediaPlayer

@MainActor
final class PlaybackController: ObservableObject {
    @Published var homeShelves: [Shelf] = []
    @Published var homeContinuation: String?
    @Published var exploreData: ExploreLoadedPayload?
    @Published var searchResults: SearchResultsPayload?
    @Published var isSearching = false

    @Published var queue: [Track] = []
    @Published var currentIndex: Int?
    @Published var isPlaying = false
    @Published var positionMs: UInt64 = 0
    @Published var durationMs: UInt64 = 0
    @Published var volume: Float = 0.85

    @Published var lyrics: [LyricLinePayload] = []
    @Published var lyricsSynced = false
    @Published var statusMessage: String?

    var currentTrack: Track? {
        guard let idx = currentIndex, queue.indices.contains(idx) else { return nil }
        return queue[idx]
    }

    private var core: NdhvplayCore?
    private var generation: UInt64 = 0
    private var pollTimer: Timer?
    private var cachedArtwork: MPMediaItemArtwork?
    private var lastArtworkURL: URL?

    init() {
        configureAudioSession()
        configureRemoteCommands()
        startCore()
    }

    private func startCore() {
        let fm = FileManager.default
        let appSupport = fm.urls(for: .applicationSupportDirectory, in: .userDomainMask).first
            ?? fm.temporaryDirectory
        let dataDir = appSupport.appendingPathComponent("ndhvplay", isDirectory: true)
        try? fm.createDirectory(at: dataDir, withIntermediateDirectories: true)

        let lang = Locale.preferredLanguages.first
        core = NdhvplayCore(dataDir: dataDir.path, language: lang, volume: volume)
        core?.loadHome()
        core?.loadExplore()

        pollTimer = Timer.scheduledTimer(withTimeInterval: 0.2, repeats: true) { [weak self] _ in
            Task { @MainActor in
                self?.tick()
            }
        }
    }

    private func configureAudioSession() {
        let session = AVAudioSession.sharedInstance()
        do {
            try session.setCategory(.playback, mode: .default, options: [])
            try session.setActive(true)
        } catch {
            statusMessage = "Audio session error: \(error.localizedDescription)"
        }
    }

    private func configureRemoteCommands() {
        let center = MPRemoteCommandCenter.shared()
        center.playCommand.addTarget { [weak self] _ in
            Task { @MainActor in self?.resume() }
            return .success
        }
        center.pauseCommand.addTarget { [weak self] _ in
            Task { @MainActor in self?.pause() }
            return .success
        }
        center.togglePlayPauseCommand.addTarget { [weak self] _ in
            Task { @MainActor in self?.togglePlayPause() }
            return .success
        }
        center.nextTrackCommand.addTarget { [weak self] _ in
            Task { @MainActor in self?.playNext() }
            return .success
        }
        center.previousTrackCommand.addTarget { [weak self] _ in
            Task { @MainActor in self?.playPrevious() }
            return .success
        }
        center.changePlaybackPositionCommand.addTarget { [weak self] event in
            guard let posEvent = event as? MPChangePlaybackPositionCommandEvent else {
                return .commandFailed
            }
            let ms = UInt64(max(0, posEvent.positionTime * 1000.0))
            Task { @MainActor in self?.seek(toMs: ms) }
            return .success
        }
    }

    func play(track: Track, inList list: [Track]? = nil) {
        if let list {
            queue = list
            currentIndex = list.firstIndex(where: { $0.id == track.id }) ?? 0
        } else if let existing = queue.firstIndex(where: { $0.id == track.id }) {
            currentIndex = existing
        } else {
            queue.append(track)
            currentIndex = queue.count - 1
        }
        startCurrentTrack()
    }

    private func startCurrentTrack() {
        guard let track = currentTrack else { return }
        generation &+= 1
        positionMs = 0
        durationMs = UInt64((track.duration ?? 0) * 1000)
        isPlaying = true
        lyrics = []
        lyricsSynced = false

        core?.play(videoId: track.id, generation: generation, positionMs: -1)
        core?.loadLyrics(
            videoId: track.id,
            title: track.title,
            artist: track.artists.first?.name,
            durationSec: track.duration.map(Int32.init)
        )
        loadArtworkIfNeeded(for: track)
        publishNowPlaying()
    }

    func togglePlayPause() {
        if isPlaying {
            pause()
        } else {
            resume()
        }
    }

    func pause() {
        core?.pause()
        isPlaying = false
        publishNowPlaying()
    }

    func resume() {
        core?.resume()
        isPlaying = true
        publishNowPlaying()
    }

    func playNext() {
        guard let idx = currentIndex, idx + 1 < queue.count else { return }
        currentIndex = idx + 1
        startCurrentTrack()
    }

    func playPrevious() {
        if positionMs > 3000 {
            seek(toMs: 0)
            return
        }
        guard let idx = currentIndex, idx > 0 else { return }
        currentIndex = idx - 1
        startCurrentTrack()
    }

    func seek(toMs ms: UInt64) {
        positionMs = ms
        core?.seek(positionMs: ms)
        publishNowPlaying()
    }

    func search(_ query: String) {
        let trimmed = query.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        isSearching = true
        core?.search(query: trimmed)
    }

    func refreshHome() {
        core?.loadHome()
    }

    private func tick() {
        guard let core else { return }

        if let snap = core.playbackSnapshot() {
            isPlaying = snap.playing
            positionMs = snap.position_ms
            if let dur = snap.duration_ms, dur > 0 {
                durationMs = dur
            }
            publishNowPlaying()
        }

        for event in core.pollEvents() {
            handleEvent(event)
        }
    }

    private func handleEvent(_ event: RawMobileEvent) {
        switch event.type {
        case "HomeLoaded":
            if let payload = event.data?.decode(HomeLoadedPayload.self) {
                homeShelves = payload.shelves
                homeContinuation = payload.continuation
            }
        case "HomeMoreLoaded":
            if let payload = event.data?.decode(HomeLoadedPayload.self) {
                homeShelves.append(contentsOf: payload.shelves)
                homeContinuation = payload.continuation
            }
        case "ExploreLoaded":
            if let payload = event.data?.decode(ExploreLoadedPayload.self) {
                exploreData = payload
            }
        case "SearchResults":
            isSearching = false
            if let payload = event.data?.decode(SearchResultsPayload.self) {
                searchResults = payload
            }
        case "LyricsLoaded":
            if let payload = event.data?.decode(LyricsLoadedPayload.self),
               payload.video_id == currentTrack?.id {
                lyrics = payload.lines
                lyricsSynced = payload.synced
            }
        case "PlaybackFinished":
            if let payload = event.data?.decode(GenerationPayload.self),
               payload.generation == generation {
                playNext()
            }
        case "PlaybackError":
            if let msg = event.data?.decode(String.self) {
                statusMessage = msg
                isPlaying = false
            }
        case "Offline":
            statusMessage = "Offline"
        case "BackendMessage":
            if let msg = event.data?.decode(String.self) {
                statusMessage = msg
            }
        default:
            break
        }
    }

    private func loadArtworkIfNeeded(for track: Track) {
        guard let url = track.bestThumbURL, url != lastArtworkURL else { return }
        lastArtworkURL = url
        cachedArtwork = nil
        Task.detached { [weak self] in
            guard let (data, _) = try? await URLSession.shared.data(from: url),
                  let image = UIImage(data: data) else { return }
            let artwork = MPMediaItemArtwork(boundsSize: image.size) { _ in image }
            await MainActor.run {
                self?.cachedArtwork = artwork
                self?.publishNowPlaying()
            }
        }
    }

    private func publishNowPlaying() {
        guard let track = currentTrack else {
            MPNowPlayingInfoCenter.default().nowPlayingInfo = nil
            return
        }
        var info: [String: Any] = [
            MPMediaItemPropertyTitle: track.title,
            MPMediaItemPropertyArtist: track.artistLine,
            MPNowPlayingInfoPropertyElapsedPlaybackTime: Double(positionMs) / 1000.0,
            MPMediaItemPropertyPlaybackDuration: Double(durationMs) / 1000.0,
            MPNowPlayingInfoPropertyPlaybackRate: isPlaying ? 1.0 : 0.0,
        ]
        if let artwork = cachedArtwork {
            info[MPMediaItemPropertyArtwork] = artwork
        }
        MPNowPlayingInfoCenter.default().nowPlayingInfo = info
    }
}
