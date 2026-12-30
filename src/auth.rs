//! Neon Auth (Better Auth) client and persistent session storage.
//!
//! When `NEON_AUTH_BASE_URL` is configured (at build time or in the environment),
//! the app requires a registered/signed-in account before the main player UI
//! can be used. Sessions are stored in the OS credential store via `vault`.

use std::path::Path;

use serde::{Deserialize, Serialize};
use url::Url;

const VAULT_KEY: &str = "ndhvplay-auth";

#[derive(Clone, Debug, PartialEq, Eq, Serialize, Deserialize)]
pub struct User {
    pub id: String,
    pub name: String,
    pub email: String,
}

#[derive(Clone, Debug, PartialEq, Eq, Serialize, Deserialize)]
pub struct Session {
    pub token: Option<String>,
    pub cookie: Option<String>,
    pub user: User,
}

#[derive(Clone, Debug, PartialEq, Eq)]
pub enum VerifyOutcome {
    Valid(Session),
    Invalid,
    Offline,
}

fn env_url(runtime_val: Option<String>, build_val: Option<&'static str>) -> Option<String> {
    let raw = runtime_val.as_deref().or(build_val)?;
    let trimmed = raw.trim().trim_end_matches('/');
    (!trimmed.is_empty()).then(|| trimmed.to_owned())
}

fn site_auth_api_url() -> Option<String> {
    env_url(
        std::env::var("NDHVPLAY_AUTH_API_URL").ok(),
        option_env!("NDHVPLAY_AUTH_API_URL"),
    )
}

fn neon_auth_base_url() -> Option<String> {
    env_url(
        std::env::var("NEON_AUTH_BASE_URL").ok(),
        option_env!("NEON_AUTH_BASE_URL"),
    )
}

/// Base URL for authentication: prefers `NDHVPLAY_AUTH_API_URL` (the site's
/// `/api/auth` proxy that enforces admin bans) and falls back to `NEON_AUTH_BASE_URL`.
pub fn base_url() -> Option<String> {
    site_auth_api_url().or_else(neon_auth_base_url)
}

fn uses_site_api(base_url: &str) -> bool {
    let normalized = base_url.trim().trim_end_matches('/');
    site_auth_api_url().as_deref() == Some(normalized)
        || normalized.ends_with("/api/auth")
}

/// Origin (`scheme://host[:port]`) for Better Auth CSRF checks on POST requests.
fn origin_of(base_url: &str) -> Option<String> {
    let u = Url::parse(base_url).ok()?;
    let host = u.host_str()?;
    Some(match u.port() {
        Some(port) => format!("{}://{host}:{port}", u.scheme()),
        None => format!("{}://{host}", u.scheme()),
    })
}

pub fn load_session(data_dir: &Path) -> Option<Session> {
    let bytes = crate::vault::get(VAULT_KEY, data_dir)?;
    serde_json::from_slice(&bytes).ok()
}

pub fn save_session(data_dir: &Path, session: &Session) -> anyhow::Result<()> {
    let bytes = serde_json::to_vec(session)?;
    crate::vault::set(VAULT_KEY, data_dir, &bytes)
}

pub fn clear_session(data_dir: &Path) {
    crate::vault::delete(VAULT_KEY, data_dir);
}

pub fn validate_register_input(name: &str, email: &str, password: &str) -> Result<(), String> {
    if name.trim().is_empty() {
        return Err(crate::tr!("auth-error-name-required").to_owned());
    }
    validate_login_input(email, password)?;
    if password.chars().count() < 8 {
        return Err(crate::tr!("auth-error-password-short").to_owned());
    }
    Ok(())
}

pub fn validate_login_input(email: &str, password: &str) -> Result<(), String> {
    let email = email.trim();
    if email.is_empty() || !email.contains('@') || !email.split('@').nth(1).is_some_and(|d| d.contains('.')) {
        return Err(crate::tr!("auth-error-email-invalid").to_owned());
    }
    if password.is_empty() {
        return Err(crate::tr!("auth-error-password-required").to_owned());
    }
    Ok(())
}

fn run_async<F, T>(fut: F) -> Result<T, String>
where
    F: std::future::Future<Output = Result<T, String>>,
{
    let rt = tokio::runtime::Builder::new_current_thread()
        .enable_all()
        .build()
        .map_err(|e| e.to_string())?;
    rt.block_on(fut)
}

fn attach_auth_headers(mut req: reqwest::RequestBuilder, base_url: &str, session: Option<&Session>) -> reqwest::RequestBuilder {
    if let Some(origin) = origin_of(base_url) {
        req = req.header(reqwest::header::ORIGIN, origin);
    }
    if let Some(s) = session {
        if let Some(token) = s.token.as_deref().filter(|t| !t.is_empty()) {
            req = req.bearer_auth(token);
        }
        if let Some(cookie) = s.cookie.as_deref().filter(|c| !c.is_empty()) {
            req = req.header(reqwest::header::COOKIE, cookie);
        }
    }
    req
}

fn extract_cookies(headers: &reqwest::header::HeaderMap) -> Option<String> {
    let pairs: Vec<String> = headers
        .get_all(reqwest::header::SET_COOKIE)
        .iter()
        .filter_map(|v| v.to_str().ok())
        .filter_map(|raw| raw.split(';').next().map(str::trim))
        .filter(|pair| pair.contains('='))
        .map(str::to_owned)
        .collect();
    (!pairs.is_empty()).then(|| pairs.join("; "))
}

fn parse_error_message(body: &str, status: reqwest::StatusCode) -> String {
    #[derive(Deserialize)]
    struct ErrBody {
        message: Option<String>,
        error: Option<String>,
    }
    if let Ok(parsed) = serde_json::from_str::<ErrBody>(body)
        && let Some(msg) = parsed.message.or(parsed.error).map(|m| m.trim().to_owned())
        && !msg.is_empty()
    {
        return msg;
    }
    format!("HTTP {}", status.as_u16())
}

fn parse_auth_response(body: &str, header_token: Option<&str>, cookie: Option<String>) -> Result<Session, String> {
    #[derive(Deserialize)]
    struct AuthUser {
        id: String,
        name: String,
        email: String,
        #[serde(default)]
        banned: Option<bool>,
        #[serde(default, rename = "banReason")]
        ban_reason: Option<String>,
    }
    #[derive(Deserialize)]
    struct AuthResp {
        token: Option<String>,
        user: Option<AuthUser>,
    }
    let parsed: AuthResp = serde_json::from_str(body).map_err(|_| crate::tr!("auth-error-unexpected-response").to_owned())?;
    let auth_user = parsed.user.ok_or_else(|| crate::tr!("auth-error-unexpected-response").to_owned())?;
    if auth_user.banned == Some(true) {
        let reason = auth_user
            .ban_reason
            .map(|r| r.trim().to_owned())
            .filter(|r| !r.is_empty())
            .unwrap_or_else(|| "Account has been deactivated by an administrator.".to_owned());
        return Err(reason);
    }
    let user = User {
        id: auth_user.id,
        name: auth_user.name,
        email: auth_user.email,
    };
    let token = parsed
        .token
        .or_else(|| header_token.map(str::to_owned))
        .filter(|t| !t.is_empty());
    Ok(Session { token, cookie, user })
}

fn parse_session_response(body: &str, existing: &Session) -> Option<Session> {
    #[derive(Deserialize)]
    struct SessionUser {
        id: String,
        name: String,
        email: String,
        #[serde(default)]
        banned: Option<bool>,
    }
    #[derive(Deserialize)]
    struct SessionResp {
        user: Option<SessionUser>,
        session: Option<SessionMeta>,
    }
    #[derive(Deserialize)]
    struct SessionMeta {
        token: Option<String>,
    }
    let trimmed = body.trim();
    if trimmed.is_empty() || trimmed == "null" {
        return None;
    }
    let parsed: SessionResp = serde_json::from_str(trimmed).ok()?;
    let su = parsed.user?;
    if su.banned == Some(true) {
        return None;
    }
    let user = User {
        id: su.id,
        name: su.name,
        email: su.email,
    };
    let token = parsed
        .session
        .and_then(|s| s.token)
        .filter(|t| !t.is_empty())
        .or_else(|| existing.token.clone());
    Some(Session {
        token,
        cookie: existing.cookie.clone(),
        user,
    })
}

pub fn sign_up(base_url: &str, name: &str, email: &str, password: &str) -> Result<Session, String> {
    sign_up_with_device(base_url, name, email, password, None)
}

pub fn sign_up_with_device(
    base_url: &str,
    name: &str,
    email: &str,
    password: &str,
    device_id: Option<&str>,
) -> Result<Session, String> {
    validate_register_input(name, email, password)?;
    let path = if uses_site_api(base_url) { "register" } else { "sign-up/email" };
    let url = format!("{base_url}/{path}");
    let mut payload = serde_json::json!({
        "name": name.trim(),
        "email": email.trim(),
        "password": password,
    });
    if let Some(did) = device_id.map(str::trim).filter(|s| !s.is_empty()) {
        payload["deviceId"] = serde_json::json!(did);
    }
    run_async(async move {
        let client = crate::proxy::http();
        let req = attach_auth_headers(client.post(&url), base_url, None).json(&payload);
        let resp = match req.send().await {
            Ok(r) => r,
            Err(e) => {
                if uses_site_api(base_url) {
                    if let Some(fallback) = neon_auth_base_url().filter(|f| f != base_url) {
                        let fb_url = format!("{fallback}/sign-up/email");
                        let fb_req = attach_auth_headers(client.post(&fb_url), &fallback, None).json(&payload);
                        if let Ok(fb_resp) = fb_req.send().await {
                            let status = fb_resp.status();
                            let header_token = fb_resp
                                .headers()
                                .get("set-auth-token")
                                .and_then(|v| v.to_str().ok())
                                .map(str::to_owned);
                            let cookie = extract_cookies(fb_resp.headers());
                            let body = fb_resp.text().await.map_err(|err| crate::tr!("auth-error-network", error = err.to_string()))?;
                            if !status.is_success() {
                                return Err(parse_error_message(&body, status));
                            }
                            return parse_auth_response(&body, header_token.as_deref(), cookie);
                        }
                    }
                }
                return Err(crate::tr!("auth-error-network", error = e.to_string()));
            }
        };
        let status = resp.status();
        let header_token = resp
            .headers()
            .get("set-auth-token")
            .and_then(|v| v.to_str().ok())
            .map(str::to_owned);
        let cookie = extract_cookies(resp.headers());
        let body = resp.text().await.map_err(|e| crate::tr!("auth-error-network", error = e.to_string()))?;
        if !status.is_success() {
            return Err(parse_error_message(&body, status));
        }
        parse_auth_response(&body, header_token.as_deref(), cookie)
    })
}

pub fn sign_in(base_url: &str, email: &str, password: &str) -> Result<Session, String> {
    sign_in_with_device(base_url, email, password, None)
}

pub fn sign_in_with_device(
    base_url: &str,
    email: &str,
    password: &str,
    device_id: Option<&str>,
) -> Result<Session, String> {
    validate_login_input(email, password)?;
    let path = if uses_site_api(base_url) { "login" } else { "sign-in/email" };
    let url = format!("{base_url}/{path}");
    let mut payload = serde_json::json!({
        "email": email.trim(),
        "password": password,
    });
    if let Some(did) = device_id.map(str::trim).filter(|s| !s.is_empty()) {
        payload["deviceId"] = serde_json::json!(did);
    }
    run_async(async move {
        let client = crate::proxy::http();
        let req = attach_auth_headers(client.post(&url), base_url, None).json(&payload);
        let resp = match req.send().await {
            Ok(r) => r,
            Err(e) => {
                if uses_site_api(base_url) {
                    if let Some(fallback) = neon_auth_base_url().filter(|f| f != base_url) {
                        let fb_url = format!("{fallback}/sign-in/email");
                        let fb_req = attach_auth_headers(client.post(&fb_url), &fallback, None).json(&payload);
                        if let Ok(fb_resp) = fb_req.send().await {
                            let status = fb_resp.status();
                            let header_token = fb_resp
                                .headers()
                                .get("set-auth-token")
                                .and_then(|v| v.to_str().ok())
                                .map(str::to_owned);
                            let cookie = extract_cookies(fb_resp.headers());
                            let body = fb_resp.text().await.map_err(|err| crate::tr!("auth-error-network", error = err.to_string()))?;
                            if !status.is_success() {
                                return Err(parse_error_message(&body, status));
                            }
                            return parse_auth_response(&body, header_token.as_deref(), cookie);
                        }
                    }
                }
                return Err(crate::tr!("auth-error-network", error = e.to_string()));
            }
        };
        let status = resp.status();
        let header_token = resp
            .headers()
            .get("set-auth-token")
            .and_then(|v| v.to_str().ok())
            .map(str::to_owned);
        let cookie = extract_cookies(resp.headers());
        let body = resp.text().await.map_err(|e| crate::tr!("auth-error-network", error = e.to_string()))?;
        if !status.is_success() {
            return Err(parse_error_message(&body, status));
        }
        parse_auth_response(&body, header_token.as_deref(), cookie)
    })
}

pub fn verify_session(base_url: &str, session: &Session) -> VerifyOutcome {
    let path = if uses_site_api(base_url) { "session" } else { "get-session" };
    let url = format!("{base_url}/{path}");
    let res = run_async(async move {
        let client = crate::proxy::http();
        let req = attach_auth_headers(client.get(&url), base_url, Some(session));
        let resp = req.send().await.map_err(|e| e.to_string())?;
        let status = resp.status();
        if status == reqwest::StatusCode::UNAUTHORIZED || status == reqwest::StatusCode::FORBIDDEN {
            return Ok(VerifyOutcome::Invalid);
        }
        if !status.is_success() {
            return Ok(VerifyOutcome::Offline);
        }
        let body = resp.text().await.map_err(|e| e.to_string())?;
        Ok(match parse_session_response(&body, session) {
            Some(updated) => VerifyOutcome::Valid(updated),
            None => VerifyOutcome::Invalid,
        })
    });
    res.unwrap_or(VerifyOutcome::Offline)
}

pub fn sign_out(base_url: &str, session: &Session) {
    let site_api = uses_site_api(base_url);
    let url = if site_api {
        format!("{base_url}/session")
    } else {
        format!("{base_url}/sign-out")
    };
    let _ = run_async(async move {
        let client = crate::proxy::http();
        let req = if site_api {
            attach_auth_headers(client.delete(&url), base_url, Some(session))
        } else {
            attach_auth_headers(client.post(&url), base_url, Some(session)).json(&serde_json::json!({}))
        };
        let _ = req.send().await;
        Ok(())
    });
}

pub fn oauth_start_url(
    base_url: &str,
    provider: &str,
    platform: &str,
    port: Option<u16>,
    device_id: Option<&str>,
) -> String {
    let base = site_auth_api_url().unwrap_or_else(|| base_url.trim_end_matches('/').to_owned());
    let mut url = format!("{}/oauth/{}?platform={}", base.trim_end_matches('/'), provider, platform);
    if let Some(p) = port {
        url.push_str(&format!("&port={p}"));
    }
    if let Some(d) = device_id.filter(|s| !s.is_empty()) {
        if let Ok(mut parsed) = url::Url::parse(&url) {
            parsed.query_pairs_mut().append_pair("deviceId", d);
            return parsed.to_string();
        }
    }
    url
}

fn open_system_browser(url: &str) -> Result<(), String> {
    #[cfg(target_os = "windows")]
    {
        std::process::Command::new("cmd")
            .args(["/C", "start", "", url])
            .spawn()
            .map_err(|e| e.to_string())?;
        return Ok(());
    }
    #[cfg(target_os = "macos")]
    {
        std::process::Command::new("open")
            .arg(url)
            .spawn()
            .map_err(|e| e.to_string())?;
        return Ok(());
    }
    #[cfg(all(unix, not(target_os = "macos"), not(target_os = "android")))]
    {
        std::process::Command::new("xdg-open")
            .arg(url)
            .spawn()
            .map_err(|e| e.to_string())?;
        return Ok(());
    }
    #[allow(unreachable_code)]
    Err("Unsupported platform".to_owned())
}

pub fn oauth_sign_in(base_url: &str, provider: &str) -> Result<Session, String> {
    use std::io::{Read, Write};
    use std::net::TcpListener;

    let listener = TcpListener::bind("127.0.0.1:0").map_err(|e| e.to_string())?;
    let port = listener.local_addr().map_err(|e| e.to_string())?.port();
    listener.set_nonblocking(true).map_err(|e| e.to_string())?;

    let url = oauth_start_url(base_url, provider, "desktop", Some(port), None);
    open_system_browser(&url)?;

    let deadline = std::time::Instant::now() + std::time::Duration::from_secs(120);
    loop {
        match listener.accept() {
            Ok((mut stream, _)) => {
                let mut buf = [0u8; 4096];
                let n = stream.read(&mut buf).unwrap_or(0);
                let req = String::from_utf8_lossy(&buf[..n]);
                let path = req
                    .lines()
                    .next()
                    .and_then(|l| l.split_whitespace().nth(1))
                    .unwrap_or("/");
                if !path.starts_with("/callback") {
                    let _ = stream.write_all(b"HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\n\r\n");
                    continue;
                }
                let parsed = url::Url::parse(&format!("http://127.0.0.1{path}")).map_err(|e| e.to_string())?;
                let mut token = None;
                let mut id = None;
                let mut name = None;
                let mut email = None;
                for (k, v) in parsed.query_pairs() {
                    match k.as_ref() {
                        "token" => token = Some(v.into_owned()),
                        "id" => id = Some(v.into_owned()),
                        "name" => name = Some(v.into_owned()),
                        "email" => email = Some(v.into_owned()),
                        _ => {}
                    }
                }
                let html = "<html><body style='font-family:sans-serif;background:#0c0a0e;color:#f4f1f8;text-align:center;padding:48px'><h2>Login Berhasil</h2><p>Silakan tutup tab ini dan kembali ke aplikasi ndhvplay.</p></body></html>";
                let resp = format!(
                    "HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                    html.len(),
                    html
                );
                let _ = stream.write_all(resp.as_bytes());
                let (Some(token), Some(id), Some(email)) = (token, id, email) else {
                    return Err("Data login OAuth tidak lengkap".to_owned());
                };
                return Ok(Session {
                    token: Some(token),
                    cookie: None,
                    user: User {
                        id,
                        name: name.unwrap_or_else(|| email.clone()),
                        email,
                    },
                });
            }
            Err(e) if e.kind() == std::io::ErrorKind::WouldBlock => {
                if std::time::Instant::now() > deadline {
                    return Err("Waktu login OAuth habis".to_owned());
                }
                std::thread::sleep(std::time::Duration::from_millis(80));
            }
            Err(e) => return Err(e.to_string()),
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn origin_keeps_scheme_host_and_port() {
        assert_eq!(origin_of("https://ep-cool.neonauth.us-east-2.aws.neon.tech/neondb/auth").as_deref(), Some("https://ep-cool.neonauth.us-east-2.aws.neon.tech"));
        assert_eq!(origin_of("http://localhost:3000/api/auth").as_deref(), Some("http://localhost:3000"));
        assert_eq!(origin_of("not a url"), None);
    }

    #[test]
    fn parses_auth_response_with_body_or_header_token() {
        let body = r#"{"token":"tok_123","user":{"id":"u1","name":"Nadhif","email":"n@example.com"}}"#;
        let s = parse_auth_response(body, None, Some("sid=abc".to_owned())).unwrap();
        assert_eq!(s.token.as_deref(), Some("tok_123"));
        assert_eq!(s.cookie.as_deref(), Some("sid=abc"));
        assert_eq!(s.user.name, "Nadhif");
        assert_eq!(s.user.email, "n@example.com");

        let body_no_tok = r#"{"user":{"id":"u2","name":"A","email":"a@b.co"}}"#;
        let s2 = parse_auth_response(body_no_tok, Some("hdr_tok"), None).unwrap();
        assert_eq!(s2.token.as_deref(), Some("hdr_tok"));
    }

    #[test]
    fn parses_get_session_and_null() {
        let existing = Session {
            token: Some("old".to_owned()),
            cookie: Some("c=1".to_owned()),
            user: User { id: "u1".to_owned(), name: "Old".to_owned(), email: "a@b.com".to_owned() },
        };
        assert_eq!(parse_session_response("null", &existing), None);
        let valid = r#"{"session":{"token":"new"},"user":{"id":"u1","name":"New","email":"a@b.com"}}"#;
        let updated = parse_session_response(valid, &existing).unwrap();
        assert_eq!(updated.token.as_deref(), Some("new"));
        assert_eq!(updated.user.name, "New");
        assert_eq!(updated.cookie.as_deref(), Some("c=1"));
    }

    #[test]
    fn extracts_error_message_from_json() {
        let msg = parse_error_message(r#"{"code":"USER_ALREADY_EXISTS","message":"User already exists"}"#, reqwest::StatusCode::UNPROCESSABLE_ENTITY);
        assert_eq!(msg, "User already exists");
        assert_eq!(parse_error_message("bad gateway", reqwest::StatusCode::BAD_GATEWAY), "HTTP 502");
    }

    #[test]
    fn validates_register_and_login_inputs() {
        assert!(validate_register_input("", "a@b.com", "12345678").is_err());
        assert!(validate_register_input("Nadhif", "invalid", "12345678").is_err());
        assert!(validate_register_input("Nadhif", "a@b.com", "short").is_err());
        assert!(validate_register_input("Nadhif", "a@b.com", "12345678").is_ok());
        assert!(validate_login_input("a@b.com", "").is_err());
        assert!(validate_login_input("a@b.com", "x").is_ok());
    }

    #[test]
    fn saves_loads_and_clears_session() {
        let dir = std::env::temp_dir().join(format!("ndhvplay-auth-test-{}", uuid::Uuid::new_v4()));
        std::fs::create_dir_all(&dir).unwrap();
        let session = Session {
            token: Some("tok".to_owned()),
            cookie: None,
            user: User { id: "1".to_owned(), name: "Test".to_owned(), email: "t@example.com".to_owned() },
        };
        save_session(&dir, &session).unwrap();
        assert_eq!(load_session(&dir), Some(session));
        clear_session(&dir);
        assert_eq!(load_session(&dir), None);
        let _ = std::fs::remove_dir_all(&dir);
    }

    #[test]
    fn rejects_banned_user_on_auth_and_session() {
        let banned_auth = r#"{"token":"tok","user":{"id":"u1","name":"Nadhif","email":"n@example.com","banned":true,"banReason":"Account disabled"}}"#;
        assert_eq!(parse_auth_response(banned_auth, None, None).unwrap_err(), "Account disabled");

        let existing = Session {
            token: Some("old".to_owned()),
            cookie: None,
            user: User { id: "u1".to_owned(), name: "Nadhif".to_owned(), email: "n@example.com".to_owned() },
        };
        let banned_session = r#"{"session":{"token":"new"},"user":{"id":"u1","name":"Nadhif","email":"n@example.com","banned":true}}"#;
        assert_eq!(parse_session_response(banned_session, &existing), None);
    }

    #[test]
    fn detects_site_auth_api_url() {
        assert!(uses_site_api("http://localhost:3000/api/auth"));
        assert!(uses_site_api("https://ndhvplay.example.com/api/auth/"));
        assert!(!uses_site_api("https://ep-cool.neonauth.us-east-2.aws.neon.tech/neondb/auth"));
    }
}
