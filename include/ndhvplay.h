#ifndef NDHVPLAY_H
#define NDHVPLAY_H

#include <stdbool.h>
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

/** Applies mobile audio/playback settings serialized as JSON. */
void ndhvplay_apply_settings(CoreSession *session, const char *json);

/** Returns current Neon Auth status as JSON. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_auth_status_json(CoreSession *session);

/** Signs in with email and password against Neon Auth. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_auth_sign_in_json(
    CoreSession *session,
    const char *email,
    const char *password,
    const char *device_id
);

/** Registers a new account against Neon Auth. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_auth_sign_up_json(
    CoreSession *session,
    const char *name,
    const char *email,
    const char *password,
    const char *device_id
);

/** Verifies the stored Neon Auth session. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_auth_verify_json(CoreSession *session);

/** Signs out of Neon Auth and clears the stored session. */
void ndhvplay_auth_sign_out(CoreSession *session);

/** Pulls synced user data JSON from the backend. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_user_sync_pull_json(CoreSession *session);

/** Pushes user data JSON to the backend. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_user_sync_push_json(CoreSession *session, const char *payload_json);

/** Starts a Listen Together room as host. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_jam_start_json(CoreSession *session, const char *name);

/** Joins an existing Listen Together room by code. Caller must free with `ndhvplay_free_string`. */
char *ndhvplay_jam_join_json(CoreSession *session, const char *code, const char *name);

/** Leaves or ends the current Listen Together room. */
void ndhvplay_jam_leave(CoreSession *session, bool end_room);

/** Sets Listen Together guest permissions as host. */
void ndhvplay_jam_set_control(CoreSession *session, bool control, bool queue);

/** Broadcasts host playback state to the Listen Together room. */
void ndhvplay_jam_sync_host(
    CoreSession *session,
    const char *video_id,
    const char *title,
    const char *artist,
    int32_t duration_sec,
    bool playing,
    uint64_t pos_ms
);

/** Sends a search query. */
void ndhvplay_search(CoreSession *session, const char *query);

/** Requests live search suggestions for `query`. */
void ndhvplay_suggest(CoreSession *session, const char *query, uint64_t round);

/** Requests the Home feed. */
void ndhvplay_load_home(CoreSession *session);

/** Requests the Explore feed. */
void ndhvplay_load_explore(CoreSession *session);

/** Requests the next page of the Home feed using `token`. */
void ndhvplay_load_home_more(CoreSession *session, const char *token);

/** Requests a video stream URL for `video_id`. */
void ndhvplay_request_video(CoreSession *session, const char *video_id, uint32_t max_height);

/** Translates lyrics lines. */
void ndhvplay_translate_lyrics(
    CoreSession *session,
    const char *video_id,
    const char *source,
    const char *lines_json,
    const char *target,
    uint64_t generation
);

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
