#ifndef NDHVPLAY_H
#define NDHVPLAY_H

#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

/** Opaque handle to a headless ndhvplay core session. */
typedef struct CoreSession CoreSession;

/**
 * Starts a headless CoreSession and returns an opaque pointer, or NULL on failure.
 * `data_dir` must be a valid NUL-terminated UTF-8 path string.
 * `language` may be NULL or a valid NUL-terminated BCP-47/locale string.
 */
CoreSession *ndhvplay_start(const char *data_dir, const char *language, float volume);

/** Destroys a CoreSession previously created by ndhvplay_start. */
void ndhvplay_destroy(CoreSession *session);

/** Requests playback of `video_id`. Pass a negative `position_ms` to start from 0. */
void ndhvplay_play(CoreSession *session, const char *video_id, uint64_t generation, int64_t position_ms);

/** Pauses playback. */
void ndhvplay_pause(CoreSession *session);

/** Resumes playback. */
void ndhvplay_resume(CoreSession *session);

/** Stops playback. */
void ndhvplay_stop(CoreSession *session);

/** Seeks to `position_ms`. */
void ndhvplay_seek(CoreSession *session, uint64_t position_ms);

/** Sets output volume in `0.0..=1.0`. */
void ndhvplay_set_volume(CoreSession *session, float volume);

/** Sends a search query. */
void ndhvplay_search(CoreSession *session, const char *query);

/** Requests live search suggestions for `query`. */
void ndhvplay_suggest(CoreSession *session, const char *query, uint64_t round);

/** Requests the Home feed. */
void ndhvplay_load_home(CoreSession *session);

/** Requests the Explore feed. */
void ndhvplay_load_explore(CoreSession *session);

/** Requests lyrics for a track. Pass a negative `duration_sec` when unknown. */
void ndhvplay_load_lyrics(
    CoreSession *session,
    const char *video_id,
    const char *title,
    const char *artist,
    int32_t duration_sec
);

/**
 * Returns the current PlaybackSnapshot serialized as JSON.
 * Caller must free the returned string with `ndhvplay_free_string`.
 */
char *ndhvplay_playback_snapshot_json(CoreSession *session);

/**
 * Drains pending MobileEvents as a JSON array.
 * Caller must free the returned string with `ndhvplay_free_string`.
 */
char *ndhvplay_poll_events_json(CoreSession *session);

/** Frees a C string returned by `ndhvplay_*_json`. */
void ndhvplay_free_string(char *ptr);

#ifdef __cplusplus
}
#endif

#endif /* NDHVPLAY_H */
