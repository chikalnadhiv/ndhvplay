//! Cancellation token shared by stream resolution, downloads, and video fetches.

/// Asked during a wait for a stream: whether what it's for is moot now (the song was
/// skipped), so the wait ends without another request.
pub type Cancel<'a> = &'a (dyn Fn() -> bool + Send + Sync);

/// A wait for a stream ended early: what it was for is moot.
#[derive(Debug)]
pub struct Cancelled;

impl std::fmt::Display for Cancelled {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.write_str("no longer wanted")
    }
}

impl std::error::Error for Cancelled {}
