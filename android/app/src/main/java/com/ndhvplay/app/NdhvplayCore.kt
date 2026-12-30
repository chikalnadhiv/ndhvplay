package com.ndhvplay.app

import android.content.Context
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import java.io.Closeable

internal object NdhvplayAndroidBridge {
    init {
        System.loadLibrary("ndhvplay")
    }

    @JvmStatic
    external fun initContext(context: Context)
}

internal interface NdhvplayNative : Library {
    fun ndhvplay_start(dataDir: String, language: String?, volume: Float): Pointer?
    fun ndhvplay_destroy(session: Pointer?)
    fun ndhvplay_play(session: Pointer?, videoId: String, generation: Long, positionMs: Long)
    fun ndhvplay_pause(session: Pointer?)
    fun ndhvplay_resume(session: Pointer?)
    fun ndhvplay_stop(session: Pointer?)
    fun ndhvplay_seek(session: Pointer?, positionMs: Long)
    fun ndhvplay_set_volume(session: Pointer?, volume: Float)
    fun ndhvplay_apply_settings(session: Pointer?, json: String)
    fun ndhvplay_auth_status_json(session: Pointer?): Pointer?
    fun ndhvplay_auth_sign_in_json(session: Pointer?, email: String, password: String, deviceId: String): Pointer?
    fun ndhvplay_auth_sign_up_json(session: Pointer?, name: String, email: String, password: String, deviceId: String): Pointer?
    fun ndhvplay_auth_verify_json(session: Pointer?): Pointer?
    fun ndhvplay_auth_sign_out(session: Pointer?)
    fun ndhvplay_auth_oauth_url_json(session: Pointer?, provider: String, deviceId: String): Pointer?
    fun ndhvplay_auth_save_oauth_json(session: Pointer?, token: String, id: String, name: String, email: String): Pointer?
    fun ndhvplay_user_sync_pull_json(session: Pointer?): Pointer?
    fun ndhvplay_user_sync_push_json(session: Pointer?, payloadJson: String): Pointer?
    fun ndhvplay_jam_start_json(session: Pointer?, name: String): Pointer?
    fun ndhvplay_jam_join_json(session: Pointer?, code: String, name: String): Pointer?
    fun ndhvplay_jam_leave(session: Pointer?, endRoom: Boolean)
    fun ndhvplay_jam_set_control(session: Pointer?, control: Boolean, queue: Boolean)
    fun ndhvplay_jam_sync_host(
        session: Pointer?,
        videoId: String,
        title: String,
        artist: String,
        durationSec: Int,
        playing: Boolean,
        posMs: Long,
    )
    fun ndhvplay_search(session: Pointer?, query: String)
    fun ndhvplay_suggest(session: Pointer?, query: String, round: Long)
    fun ndhvplay_load_home(session: Pointer?)
    fun ndhvplay_load_explore(session: Pointer?)
    fun ndhvplay_load_home_more(session: Pointer?, token: String)
    fun ndhvplay_load_lyrics(session: Pointer?, videoId: String, title: String, artist: String?, durationSec: Int)
    fun ndhvplay_translate_lyrics(
        session: Pointer?,
        videoId: String,
        source: String,
        linesJson: String,
        target: String,
        generation: Long,
    )
    fun ndhvplay_request_video(session: Pointer?, videoId: String, maxHeight: Int)
    fun ndhvplay_playback_snapshot_json(session: Pointer?): Pointer?
    fun ndhvplay_poll_events_json(session: Pointer?): Pointer?
    fun ndhvplay_free_string(ptr: Pointer?)

    companion object {
        val INSTANCE: NdhvplayNative by lazy {
            Native.load("ndhvplay", NdhvplayNative::class.java)
        }
    }
}

class NdhvplayCore(
    context: Context,
    dataDir: String,
    language: String? = null,
    initialVolume: Float = 0.8f,
) : Closeable {
    init {
        NdhvplayAndroidBridge.initContext(context.applicationContext)
    }

    private val native = NdhvplayNative.INSTANCE
    private var session: Pointer? = native.ndhvplay_start(dataDir, language, initialVolume)
        ?: error("ndhvplay_start returned null")

    fun play(videoId: String, generation: Long, positionMs: Long = -1L) {
        native.ndhvplay_play(session, videoId, generation, positionMs)
    }

    fun pause() = native.ndhvplay_pause(session)
    fun resume() = native.ndhvplay_resume(session)
    fun stop() = native.ndhvplay_stop(session)
    fun seek(positionMs: Long) = native.ndhvplay_seek(session, positionMs)
    fun setVolume(volume: Float) = native.ndhvplay_set_volume(session, volume)
    fun applySettings(json: String) = native.ndhvplay_apply_settings(session, json)
    fun authStatusJson(): String? = takeString(native.ndhvplay_auth_status_json(session))
    fun authSignInJson(email: String, password: String, deviceId: String = ""): String? =
        takeString(native.ndhvplay_auth_sign_in_json(session, email, password, deviceId))
    fun authSignUpJson(name: String, email: String, password: String, deviceId: String = ""): String? =
        takeString(native.ndhvplay_auth_sign_up_json(session, name, email, password, deviceId))
    fun authVerifyJson(): String? = takeString(native.ndhvplay_auth_verify_json(session))
    fun authSignOut() = native.ndhvplay_auth_sign_out(session)
    fun authOAuthUrlJson(provider: String, deviceId: String = ""): String? =
        takeString(native.ndhvplay_auth_oauth_url_json(session, provider, deviceId))
    fun authSaveOAuthJson(token: String, id: String, name: String, email: String): String? =
        takeString(native.ndhvplay_auth_save_oauth_json(session, token, id, name, email))
    fun userSyncPullJson(): String? = takeString(native.ndhvplay_user_sync_pull_json(session))
    fun userSyncPushJson(payloadJson: String): String? =
        takeString(native.ndhvplay_user_sync_push_json(session, payloadJson))
    fun jamStartJson(name: String): String? = takeString(native.ndhvplay_jam_start_json(session, name))
    fun jamJoinJson(code: String, name: String): String? = takeString(native.ndhvplay_jam_join_json(session, code, name))
    fun jamLeave(endRoom: Boolean) = native.ndhvplay_jam_leave(session, endRoom)
    fun jamSetControl(control: Boolean, queue: Boolean) = native.ndhvplay_jam_set_control(session, control, queue)
    fun jamSyncHost(
        videoId: String,
        title: String,
        artist: String,
        durationSec: Int?,
        playing: Boolean,
        posMs: Long,
    ) = native.ndhvplay_jam_sync_host(session, videoId, title, artist, durationSec ?: -1, playing, posMs)
    fun search(query: String) = native.ndhvplay_search(session, query)
    fun suggest(query: String, round: Long) = native.ndhvplay_suggest(session, query, round)
    fun loadHome() = native.ndhvplay_load_home(session)
    fun loadExplore() = native.ndhvplay_load_explore(session)
    fun loadHomeMore(token: String) = native.ndhvplay_load_home_more(session, token)
    fun loadLyrics(videoId: String, title: String, artist: String?, durationSec: Int?) =
        native.ndhvplay_load_lyrics(session, videoId, title, artist, durationSec ?: -1)
    fun translateLyrics(videoId: String, source: String, linesJson: String, target: String, generation: Long) =
        native.ndhvplay_translate_lyrics(session, videoId, source, linesJson, target, generation)
    fun requestVideo(videoId: String, maxHeight: Int = 480) =
        native.ndhvplay_request_video(session, videoId, maxHeight)

    fun playbackSnapshotJson(): String? = takeString(native.ndhvplay_playback_snapshot_json(session))

    fun pollEventsJson(): String? = takeString(native.ndhvplay_poll_events_json(session))

    private fun takeString(ptr: Pointer?): String? {
        if (ptr == null || ptr == Pointer.NULL) return null
        return try {
            ptr.getString(0, "UTF-8")
        } finally {
            native.ndhvplay_free_string(ptr)
        }
    }

    override fun close() {
        val s = session ?: return
        session = null
        native.ndhvplay_destroy(s)
    }
}
