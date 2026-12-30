package com.ndhvplay.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.graphics.drawable.BitmapDrawable
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.provider.Settings
import java.security.MessageDigest
import android.view.Surface
import android.view.TextureView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.blur
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale

data class TrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val durationSec: Int?,
    val thumbUrl: String?,
    val playable: Boolean = true,
)

data class ShelfUi(
    val title: String,
    val strapline: String?,
    val isSongs: Boolean,
    val items: List<TrackItem>,
)

data class LyricPartUi(
    val startMs: Long,
    val durMs: Long,
    val text: String,
)

data class LyricLineUi(
    val startMs: Long,
    val text: String,
    val parts: List<LyricPartUi> = emptyList(),
)

data class LyricSourceUi(
    val provider: String,
    val synced: Boolean,
    val wordSynced: Boolean,
    val lines: List<LyricLineUi>,
)

data class UserPlaylist(
    val id: String,
    val name: String,
    val tracks: List<TrackItem>,
)

data class AuthUserUi(
    val id: String,
    val name: String,
    val email: String,
)

data class VideoStreamUi(
    val videoId: String,
    val url: String,
    val userAgent: String,
    val width: Int,
    val height: Int,
)

data class ListeningStatsUi(
    val totalPlays: Int = 0,
    val totalSeconds: Long = 0L,
    val topArtists: List<Pair<String, Int>> = emptyList(),
    val topTracks: List<Pair<TrackItem, Int>> = emptyList(),
)

data class AppUpdateInfo(
    val version: String,
    val notes: String,
    val apkUrl: String?,
    val releaseUrl: String,
    val publishedAt: String,
)

private enum class MobileTab { Home, Explore, Library }
data class MoodUi(
    val title: String,
    val params: String,
    val color: Long,
)

data class MoodGroupUi(
    val title: String,
    val moods: List<MoodUi>,
)

private enum class RepeatMode { Off, All, One }
private enum class NowPlayingTheme(val id: String, val label: String, val desc: String) {
    Default("default", "Default", "Gradien warna sampul klasik"),
    SpinningRecord("spinning_record", "Spinning Record", "Piringan hitam berputar saat diputar"),
    ReCover("recover", "reCover", "Latar belakang sampul album blur penuh"),
    AppleMusicRefine("apple_music_refine", "Apple Music Refine", "Lirik besar fokus & gradien kaya"),
    Burn("burn", "Burn", "Aksen api hangat oranye-merah"),
    Expressive("expressive", "Expressive", "Animasi skala lirik lebih ekspresif"),
    Spotlight("spotlight", "Spotlight", "Sorotan cahaya panggung di lirik aktif"),
    ColorfulVocals("colorful_vocals", "Colorful Vocals", "Warna vokal mengikuti warna sampul"),
    AppleMusic("apple_music", "Apple Music", "Gaya Apple Music dengan teks putih bersih"),
    Material3("material_3", "Material 3", "Warna tonal dinamis dari sampul album"),
}
private enum class LyricStylePreset(val id: String, val label: String, val author: String) {
    Classic("classic", "Classic", "ndhvplay"),
    AppleMusic("apple_music", "Apple Music", "tposejank"),
    LyricGlow("lyric_glow", "Lyric Glow", "MatiuxXcd"),
    Burn("burn", "Burn", "semicolonhope"),
    OpacityKaraoke("opacity_karaoke", "Opacity Karaoke", "semicolonhope"),
    Spotlight("spotlight", "Spotlight", "boidushya"),
}
private enum class SearchFilter(val label: String) {
    All("All"),
    Songs("Songs"),
    Videos("Videos"),
    Albums("Albums"),
    Artists("Artists"),
    Playlists("Playlists"),
}

private var BgObsidian by mutableStateOf(Color(0xFF0C0A0E))
private var SurfaceGlass by mutableStateOf(Color(0xFF18151E))
private var SurfaceCard by mutableStateOf(Color(0xFF231F2C))
private var TextPrimary by mutableStateOf(Color(0xFFF4F1F8))
private var TextDim by mutableStateOf(Color(0xFFB2ACBA))
private var AccentColor by mutableStateOf(Color(0xFFE84A5F))
private val Hairline = Color.White.copy(alpha = 0.08f)

private fun applyGlobalTheme(themeId: String) {
    when (themeId) {
        "spinning_record" -> {
            BgObsidian = Color(0xFF0D0C0B)
            SurfaceGlass = Color(0xFF191714)
            SurfaceCard = Color(0xFF26221D)
            AccentColor = Color(0xFFF59E0B)
        }
        "recover" -> {
            BgObsidian = Color(0xFF0A0D12)
            SurfaceGlass = Color(0xFF141A23)
            SurfaceCard = Color(0xFF1E2733)
            AccentColor = Color(0xFF38BDF8)
        }
        "apple_music_refine" -> {
            BgObsidian = Color(0xFF0F090C)
            SurfaceGlass = Color(0xFF1C1217)
            SurfaceCard = Color(0xFF2A1A22)
            AccentColor = Color(0xFFFA243C)
        }
        "burn" -> {
            BgObsidian = Color(0xFF120907)
            SurfaceGlass = Color(0xFF21110D)
            SurfaceCard = Color(0xFF301812)
            AccentColor = Color(0xFFFF6B2B)
        }
        "expressive" -> {
            BgObsidian = Color(0xFF0C0814)
            SurfaceGlass = Color(0xFF181126)
            SurfaceCard = Color(0xFF241A38)
            AccentColor = Color(0xFFA855F7)
        }
        "spotlight" -> {
            BgObsidian = Color(0xFF050507)
            SurfaceGlass = Color(0xFF111116)
            SurfaceCard = Color(0xFF1B1B22)
            AccentColor = Color(0xFF60A5FA)
        }
        "colorful_vocals" -> {
            BgObsidian = Color(0xFF07100E)
            SurfaceGlass = Color(0xFF101E1B)
            SurfaceCard = Color(0xFF182D28)
            AccentColor = Color(0xFF10B981)
        }
        "apple_music" -> {
            BgObsidian = Color(0xFF0A0A0C)
            SurfaceGlass = Color(0xFF17171B)
            SurfaceCard = Color(0xFF232329)
            AccentColor = Color(0xFFFA2D48)
        }
        "material_3" -> {
            BgObsidian = Color(0xFF0D0F17)
            SurfaceGlass = Color(0xFF171B28)
            SurfaceCard = Color(0xFF21273A)
            AccentColor = Color(0xFF818CF8)
        }
        else -> {
            BgObsidian = Color(0xFF0C0A0E)
            SurfaceGlass = Color(0xFF18151E)
            SurfaceCard = Color(0xFF231F2C)
            AccentColor = Color(0xFFE84A5F)
        }
    }
}

private val NdhvplayColorScheme = darkColorScheme(
    primary = AccentColor,
    onPrimary = Color.White,
    background = BgObsidian,
    surface = SurfaceGlass,
    surfaceVariant = SurfaceCard,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextDim,
)

private var pendingOAuthUri by mutableStateOf<Uri?>(null)

class MainActivity : ComponentActivity() {
    private fun verifyReleaseIntegrity(): Boolean {
        if (BuildConfig.DEBUG) return true
        if (Debug.isDebuggerConnected() || Debug.waitingForDebugger()) return false
        if ((applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) return false
        val expectedSha256 = "36B4C6641610D83507A22318C6DFD4DD390202B482D34C3AFF4F54F1086C4A08"
        val certBytes: ByteArray = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val sigs = info.signingInfo?.apkContentsSigners
                sigs?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
                @Suppress("DEPRECATION")
                info.signatures?.firstOrNull()?.toByteArray()
            }
        }.getOrNull() ?: return false
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        val hex = digest.joinToString("") { "%02X".format(it) }
        return hex == expectedSha256
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.takeIf { it.scheme == "ndhvplay" && it.host == "auth" }?.let {
            pendingOAuthUri = it
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!verifyReleaseIntegrity()) {
            finishAffinity()
            return
        }
        intent?.data?.takeIf { it.scheme == "ndhvplay" && it.host == "auth" }?.let {
            pendingOAuthUri = it
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        val dataDir = filesDir.resolve("ndhvplay").apply { mkdirs() }.absolutePath
        val lang = Locale.getDefault().toLanguageTag()
        UpdateCheckWorker.schedule(applicationContext)

        setContent {
            val dynamicScheme = darkColorScheme(
                primary = AccentColor,
                onPrimary = Color.White,
                background = BgObsidian,
                surface = SurfaceGlass,
                surfaceVariant = SurfaceCard,
                onBackground = TextPrimary,
                onSurface = TextPrimary,
                onSurfaceVariant = TextDim,
            )
            MaterialTheme(colorScheme = dynamicScheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = BgObsidian) {
                    NdhvplayApp(dataDir = dataDir, language = lang)
                }
            }
        }
    }
}

private fun bestThumbUrl(thumbs: JSONArray?): String? {
    if (thumbs == null || thumbs.length() == 0) return null
    var bestUrl: String? = null
    var bestWidth = -1
    for (i in 0 until thumbs.length()) {
        val obj = thumbs.optJSONObject(i) ?: continue
        val url = obj.optString("url").takeIf { it.isNotEmpty() } ?: continue
        val w = obj.optInt("width", 0)
        if (w >= bestWidth) {
            bestWidth = w
            bestUrl = url
        }
    }
    return bestUrl
}

private fun highResThumbUrl(url: String?): String? {
    if (url.isNullOrEmpty()) return null
    if (url.contains("googleusercontent.com") || url.contains("ggpht.com")) {
        return url
            .replace(Regex("=w\\d+-h\\d+[^&?]*"), "=w720-h720-l90-rj")
            .replace(Regex("=s\\d+[^&?]*"), "=s720")
    }
    if (url.contains("ytimg.com/vi/")) {
        return url
            .replace("/default.jpg", "/hqdefault.jpg")
            .replace("/mqdefault.jpg", "/hqdefault.jpg")
    }
    return url
}

private fun parseTrack(t: JSONObject?): TrackItem? {
    t ?: return null
    val id = t.optString("id")
    if (id.isEmpty()) return null
    val artistsArr = t.optJSONArray("artists")
    val artistNames = buildList {
        if (artistsArr != null) {
            for (i in 0 until artistsArr.length()) {
                val name = artistsArr.optJSONObject(i)?.optString("name").orEmpty()
                if (name.isNotEmpty()) add(name)
            }
        }
    }.joinToString(", ")
    val duration = if (t.has("duration") && !t.isNull("duration")) t.optInt("duration") else null
    return TrackItem(
        id = id,
        title = t.optString("title"),
        artist = artistNames,
        durationSec = duration,
        thumbUrl = bestThumbUrl(t.optJSONArray("thumbs")),
        playable = true,
    )
}

private fun parseCardAsDisplay(c: JSONObject?): TrackItem? {
    c ?: return null
    val target = c.optJSONObject("target")
    if (target != null) {
        if (target.has("Song")) {
            return parseTrack(target.optJSONObject("Song"))
        }
        val id = target.optString("Album")
            .ifEmpty { target.optString("Playlist") }
            .ifEmpty { target.optString("Artist") }
        if (id.isNotEmpty()) {
            return TrackItem(
                id = id,
                title = c.optString("title"),
                artist = c.optString("subtitle"),
                durationSec = null,
                thumbUrl = bestThumbUrl(c.optJSONArray("thumbs")),
                playable = false,
            )
        }
    }
    val fallbackId = c.optString("id")
    if (fallbackId.isEmpty()) return null
    return TrackItem(
        id = fallbackId,
        title = c.optString("title"),
        artist = c.optString("subtitle"),
        durationSec = null,
        thumbUrl = bestThumbUrl(c.optJSONArray("thumbs")),
        playable = false,
    )
}

private fun parseShelves(rawShelves: JSONArray): List<ShelfUi> = buildList {
    for (s in 0 until rawShelves.length()) {
        val shelf = rawShelves.getJSONObject(s)
        val title = shelf.optString("title").ifEmpty { "Recommended" }
        val strap = shelf.optString("strapline").takeIf { it.isNotEmpty() && it != "null" }
        val kind = shelf.optJSONObject("kind") ?: continue

        val songsObj = kind.optJSONObject("Songs")
        if (songsObj != null) {
            val tracksArr = songsObj.optJSONArray("tracks") ?: JSONArray()
            val list = (0 until tracksArr.length()).mapNotNull { parseTrack(tracksArr.optJSONObject(it)) }
            if (list.isNotEmpty()) {
                add(ShelfUi(title = title, strapline = strap, isSongs = true, items = list))
            }
            continue
        }

        val cardsArr = kind.optJSONArray("Cards")
        if (cardsArr != null) {
            val list = (0 until cardsArr.length()).mapNotNull { parseCardAsDisplay(cardsArr.optJSONObject(it)) }
            if (list.isNotEmpty()) {
                add(ShelfUi(title = title, strapline = strap, isSongs = false, items = list))
            }
        }
    }
}

private fun loadSearchHistory(context: Context): List<String> {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString("search_history", "[]") ?: "[]"
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotEmpty) }
    }.getOrDefault(emptyList())
}

private fun saveSearchHistory(context: Context, history: List<String>) {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val arr = JSONArray(history.take(15))
    prefs.edit().putString("search_history", arr.toString()).apply()
}

private fun loadPlaylists(context: Context): List<UserPlaylist> {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString("user_playlists", "[]") ?: "[]"
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            val id = obj.optString("id").takeIf(String::isNotEmpty) ?: return@mapNotNull null
            val name = obj.optString("name").takeIf(String::isNotEmpty) ?: return@mapNotNull null
            val tracksArr = obj.optJSONArray("tracks") ?: JSONArray()
            val tracks = (0 until tracksArr.length()).mapNotNull { j ->
                val t = tracksArr.optJSONObject(j) ?: return@mapNotNull null
                val tid = t.optString("id").takeIf(String::isNotEmpty) ?: return@mapNotNull null
                TrackItem(
                    id = tid,
                    title = t.optString("title"),
                    artist = t.optString("artist"),
                    durationSec = if (t.has("durationSec") && !t.isNull("durationSec")) t.optInt("durationSec") else null,
                    thumbUrl = t.optString("thumbUrl").takeIf(String::isNotEmpty),
                    playable = true,
                )
            }
            UserPlaylist(id = id, name = name, tracks = tracks)
        }
    }.getOrDefault(emptyList())
}

private fun savePlaylists(context: Context, playlists: List<UserPlaylist>) {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val arr = JSONArray()
    playlists.forEach { pl ->
        val tracksArr = JSONArray()
        pl.tracks.forEach { t ->
            tracksArr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("artist", t.artist)
                    put("durationSec", t.durationSec ?: JSONObject.NULL)
                    put("thumbUrl", t.thumbUrl ?: "")
                },
            )
        }
        arr.put(
            JSONObject().apply {
                put("id", pl.id)
                put("name", pl.name)
                put("tracks", tracksArr)
            },
        )
    }
    prefs.edit().putString("user_playlists", arr.toString()).apply()
}

private fun loadRecentTracks(context: Context): List<TrackItem> {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString("recent_tracks", "[]") ?: "[]"
    return runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                if (id.isEmpty()) continue
                add(
                    TrackItem(
                        id = id,
                        title = obj.optString("title"),
                        artist = obj.optString("artist"),
                        durationSec = obj.optInt("durationSec", -1).takeIf { it >= 0 },
                        thumbUrl = obj.optString("thumbUrl").takeIf { it.isNotEmpty() },
                        playable = obj.optBoolean("playable", true),
                    ),
                )
            }
        }
    }.getOrDefault(emptyList())
}

private fun saveRecentTracks(context: Context, tracks: List<TrackItem>) {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val arr = JSONArray()
    tracks.take(25).forEach { t ->
        arr.put(
            JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("artist", t.artist)
                put("durationSec", t.durationSec ?: -1)
                put("thumbUrl", t.thumbUrl ?: "")
                put("playable", t.playable)
            },
        )
    }
    prefs.edit().putString("recent_tracks", arr.toString()).apply()
}

private fun buildUserSyncPayloadJson(context: Context): String {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val historyArr = runCatching { JSONArray(prefs.getString("search_history", "[]") ?: "[]") }.getOrDefault(JSONArray())
    val recentArr = runCatching { JSONArray(prefs.getString("recent_tracks", "[]") ?: "[]") }.getOrDefault(JSONArray())
    val playlistsArr = runCatching { JSONArray(prefs.getString("user_playlists", "[]") ?: "[]") }.getOrDefault(JSONArray())
    val statsObj = runCatching {
        JSONObject(prefs.getString("listening_stats_json", "{}") ?: "{}")
    }.getOrDefault(JSONObject())
    val playedCount = prefs.getInt("songs_played_count", 0)
    return JSONObject().apply {
        put("searchHistory", historyArr)
        put("recentTracks", recentArr)
        put("playlists", playlistsArr)
        put("listeningStats", statsObj)
        put("songsPlayedCount", playedCount)
    }.toString()
}

private fun applyUserSyncData(context: Context, data: JSONObject) {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)

    // Merge searchHistory
    val remoteHist = data.optJSONArray("searchHistory") ?: JSONArray()
    val localHist = loadSearchHistory(context)
    val mergedHist = buildList {
        addAll(localHist)
        for (i in 0 until remoteHist.length()) {
            val term = remoteHist.optString(i).trim()
            if (term.isNotEmpty() && none { it.equals(term, ignoreCase = true) }) {
                add(term)
            }
        }
    }.take(15)
    saveSearchHistory(context, mergedHist)

    // Merge recentTracks
    val remoteRecent = data.optJSONArray("recentTracks") ?: JSONArray()
    val localRecent = loadRecentTracks(context)
    val mergedRecent = buildList {
        addAll(localRecent)
        for (i in 0 until remoteRecent.length()) {
            val obj = remoteRecent.optJSONObject(i) ?: continue
            val id = obj.optString("id")
            if (id.isEmpty() || any { it.id == id }) continue
            add(
                TrackItem(
                    id = id,
                    title = obj.optString("title"),
                    artist = obj.optString("artist"),
                    durationSec = obj.optInt("durationSec", -1).takeIf { it >= 0 },
                    thumbUrl = obj.optString("thumbUrl").takeIf { it.isNotEmpty() },
                    playable = obj.optBoolean("playable", true),
                ),
            )
        }
    }.take(25)
    saveRecentTracks(context, mergedRecent)

    // Merge playlists by id
    val remotePls = data.optJSONArray("playlists") ?: JSONArray()
    val localPls = loadPlaylists(context)
    val mergedPls = localPls.toMutableList()
    for (i in 0 until remotePls.length()) {
        val obj = remotePls.optJSONObject(i) ?: continue
        val id = obj.optString("id")
        val name = obj.optString("name")
        if (id.isEmpty() || name.isEmpty() || mergedPls.any { it.id == id }) continue
        val tArr = obj.optJSONArray("tracks") ?: JSONArray()
        val tracks = (0 until tArr.length()).mapNotNull { j ->
            val t = tArr.optJSONObject(j) ?: return@mapNotNull null
            val tid = t.optString("id")
            if (tid.isEmpty()) return@mapNotNull null
            TrackItem(
                id = tid,
                title = t.optString("title"),
                artist = t.optString("artist"),
                durationSec = t.optInt("durationSec", -1).takeIf { it >= 0 },
                thumbUrl = t.optString("thumbUrl").takeIf { it.isNotEmpty() },
                playable = true,
            )
        }
        mergedPls.add(UserPlaylist(id = id, name = name, tracks = tracks))
    }
    savePlaylists(context, mergedPls)

    // Merge songsPlayedCount & listeningStats
    val localCount = prefs.getInt("songs_played_count", 0)
    val remoteCount = data.optInt("songsPlayedCount", 0)
    if (remoteCount > localCount) {
        prefs.edit().putInt("songs_played_count", remoteCount).apply()
    }
    val remoteStats = data.optJSONObject("listeningStats")
    if (remoteStats != null && remoteStats.length() > 0) {
        val localRaw = prefs.getString("listening_stats_json", null)
        val localStats = runCatching { if (localRaw != null) JSONObject(localRaw) else JSONObject() }.getOrDefault(JSONObject())
        if (remoteStats.optLong("totalSeconds", 0L) > localStats.optLong("totalSeconds", 0L)) {
            prefs.edit().putString("listening_stats_json", remoteStats.toString()).apply()
        }
    }
}

private fun saveLastTrack(context: Context, track: TrackItem) {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val obj = JSONObject().apply {
        put("id", track.id)
        put("title", track.title)
        put("artist", track.artist)
        put("durationSec", track.durationSec ?: -1)
        put("thumbUrl", track.thumbUrl ?: "")
        put("playable", track.playable)
    }
    prefs.edit().putString("last_track", obj.toString()).apply()
}

private fun loadLastTrack(context: Context): TrackItem? {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString("last_track", null) ?: return null
    return runCatching {
        val obj = JSONObject(raw)
        val id = obj.optString("id")
        if (id.isEmpty()) return null
        val dur = obj.optInt("durationSec", -1).takeIf { it >= 0 }
        val thumb = obj.optString("thumbUrl").takeIf { it.isNotEmpty() }
        TrackItem(
            id = id,
            title = obj.optString("title", ""),
            artist = obj.optString("artist", ""),
            durationSec = dur,
            thumbUrl = thumb,
            playable = obj.optBoolean("playable", true),
        )
    }.getOrNull()
}

private fun loadListeningStats(context: Context): ListeningStatsUi {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val totalPlays = prefs.getInt("songs_played_count", 0)
    val raw = prefs.getString("listening_stats_json", null) ?: return ListeningStatsUi(totalPlays = totalPlays)
    return runCatching {
        val obj = JSONObject(raw)
        val totalSec = obj.optLong("totalSeconds", 0L)
        val artistsObj = obj.optJSONObject("artists") ?: JSONObject()
        val artists = mutableListOf<Pair<String, Int>>()
        val keys = artistsObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            artists.add(k to artistsObj.optInt(k, 0))
        }
        val tracksArr = obj.optJSONArray("tracks") ?: JSONArray()
        val tracks = mutableListOf<Pair<TrackItem, Int>>()
        for (i in 0 until tracksArr.length()) {
            val t = tracksArr.optJSONObject(i) ?: continue
            val item = TrackItem(
                id = t.optString("id"),
                title = t.optString("title"),
                artist = t.optString("artist"),
                durationSec = t.optInt("durationSec", -1).takeIf { it >= 0 },
                thumbUrl = t.optString("thumbUrl").takeIf { it.isNotEmpty() },
                playable = true,
            )
            tracks.add(item to t.optInt("count", 1))
        }
        ListeningStatsUi(
            totalPlays = totalPlays.coerceAtLeast(tracks.sumOf { it.second }),
            totalSeconds = totalSec,
            topArtists = artists.sortedByDescending { it.second }.take(8),
            topTracks = tracks.sortedByDescending { it.second }.take(15),
        )
    }.getOrDefault(ListeningStatsUi(totalPlays = totalPlays))
}

private fun recordTrackPlayStats(context: Context, track: TrackItem): ListeningStatsUi {
    val prefs = context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString("listening_stats_json", null)
    val obj = runCatching { if (raw != null) JSONObject(raw) else JSONObject() }.getOrDefault(JSONObject())
    val totalSec = obj.optLong("totalSeconds", 0L) + (track.durationSec?.toLong() ?: 180L)
    obj.put("totalSeconds", totalSec)

    val artistsObj = obj.optJSONObject("artists") ?: JSONObject()
    val artistName = track.artist.trim()
    if (artistName.isNotEmpty()) {
        artistsObj.put(artistName, artistsObj.optInt(artistName, 0) + 1)
    }
    obj.put("artists", artistsObj)

    val tracksArr = obj.optJSONArray("tracks") ?: JSONArray()
    var found = false
    for (i in 0 until tracksArr.length()) {
        val t = tracksArr.optJSONObject(i) ?: continue
        if (t.optString("id") == track.id) {
            t.put("count", t.optInt("count", 1) + 1)
            found = true
            break
        }
    }
    if (!found) {
        tracksArr.put(
            JSONObject().apply {
                put("id", track.id)
                put("title", track.title)
                put("artist", track.artist)
                put("durationSec", track.durationSec ?: -1)
                put("thumbUrl", track.thumbUrl ?: "")
                put("count", 1)
            },
        )
    }
    obj.put("tracks", tracksArr)
    prefs.edit().putString("listening_stats_json", obj.toString()).apply()
    return loadListeningStats(context)
}

private fun compareVersions(remote: String, current: String): Int {
    val rParts = remote.trim().removePrefix("v").split("-", "+")[0].split(".").map { it.toIntOrNull() ?: 0 }
    val cParts = current.trim().removePrefix("v").split("-", "+")[0].split(".").map { it.toIntOrNull() ?: 0 }
    val len = maxOf(rParts.size, cParts.size)
    for (i in 0 until len) {
        val r = rParts.getOrElse(i) { 0 }
        val c = cParts.getOrElse(i) { 0 }
        if (r != c) return r.compareTo(c)
    }
    return 0
}

internal fun checkAppUpdate(currentVersion: String): AppUpdateInfo? {
    return runCatching {
        val conn = (URL("https://api.github.com/repos/chikalnadhiv/ndhvplay/releases?per_page=10").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ndhvplay-android/$currentVersion")
        }
        if (conn.responseCode != 200) return@runCatching checkAppUpdateWebFallback(currentVersion)
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val releases = JSONArray(body)
        for (rIdx in 0 until releases.length()) {
            val json = releases.optJSONObject(rIdx) ?: continue
            if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) continue
            val tag = json.optString("tag_name").removePrefix("v")
            if (tag.isEmpty() || compareVersions(tag, currentVersion) <= 0) continue
            val assets = json.optJSONArray("assets") ?: JSONArray()
            var apkUrl: String? = null
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                val name = a.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = a.optString("browser_download_url").takeIf { it.isNotEmpty() }
                    break
                }
            }
            if (apkUrl == null) continue
            val notes = json.optString("body", "")
            val htmlUrl = json.optString("html_url", "https://github.com/chikalnadhiv/ndhvplay/releases/latest")
            val published = json.optString("published_at", "").take(10)
            return@runCatching AppUpdateInfo(
                version = tag,
                notes = notes,
                apkUrl = apkUrl,
                releaseUrl = htmlUrl,
                publishedAt = published,
            )
        }
        null
    }.getOrNull() ?: checkAppUpdateWebFallback(currentVersion)
}

private fun checkAppUpdateWebFallback(currentVersion: String): AppUpdateInfo? {
    return runCatching {
        val latestConn = (URL("https://github.com/chikalnadhiv/ndhvplay/releases/latest").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "ndhvplay-android/$currentVersion")
        }
        val location = latestConn.getHeaderField("Location").orEmpty()
        val tagMatch = Regex("""/releases/tag/v?([^/?#]+)""").find(location) ?: return null
        val tag = tagMatch.groupValues[1].trim()
        if (tag.isEmpty() || compareVersions(tag, currentVersion) <= 0) return null

        val assetsUrl = "https://github.com/chikalnadhiv/ndhvplay/releases/expanded_assets/v$tag"
        val assetsConn = (URL(assetsUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "ndhvplay-android/$currentVersion")
        }
        if (assetsConn.responseCode != 200) return null
        val html = assetsConn.inputStream.bufferedReader().use { it.readText() }
        val apkMatch = Regex("""(/chikalnadhiv/ndhvplay/releases/download/[^"'\s<>]+\.apk)""", RegexOption.IGNORE_CASE).find(html)
            ?: return null
        val apkUrl = "https://github.com${apkMatch.groupValues[1]}"
        AppUpdateInfo(
            version = tag,
            notes = "Pembaruan ndhvplay v$tag tersedia.",
            apkUrl = apkUrl,
            releaseUrl = "https://github.com/chikalnadhiv/ndhvplay/releases/tag/v$tag",
            publishedAt = "",
        )
    }.getOrNull()
}

internal fun postUpdateNotification(context: Context, info: AppUpdateInfo) {
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    val channelId = "ndhvplay_updates"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        if (nm.getNotificationChannel(channelId) == null) {
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Pembaruan Aplikasi", NotificationManager.IMPORTANCE_HIGH),
            )
        }
    }
    val pi = PendingIntent.getActivity(
        context,
        2001,
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val notif = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_stat_ndhvplay)
        .setContentTitle("Pembaruan ndhvplay v${info.version} tersedia")
        .setContentText("Ketuk untuk memperbarui aplikasi ke versi terbaru.")
        .setContentIntent(pi)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()
    nm.notify(1003, notif)
}

private fun downloadAndInstallApk(
    context: Context,
    apkUrl: String,
    onProgress: (Float) -> Unit,
): Result<Unit> = runCatching {
    val dir = File(context.cacheDir, "updates").apply { mkdirs() }
    val outFile = File(dir, "ndhvplay-update.apk")
    val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15000
        readTimeout = 30000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "ndhvplay-android")
    }
    val total = conn.contentLengthLong.coerceAtLeast(1L)
    var downloaded = 0L
    conn.inputStream.use { input ->
        FileOutputStream(outFile).use { output ->
            val buf = ByteArray(16384)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                output.write(buf, 0, read)
                downloaded += read
                onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
            }
        }
    }
    val apkUri = FileProvider.getUriForFile(context, "com.ndhvplay.app.fileprovider", outFile)
    val installIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(apkUri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(installIntent)
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60L, totalSec % 60L)
}

private fun greeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun NdhvplayApp(dataDir: String, language: String) {
    val activity = LocalContext.current as? ComponentActivity
    val appContext = LocalContext.current.applicationContext
    val currentAppVersion = remember {
        runCatching {
            appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName
                ?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: "1.2.3"
    }
    val deviceId = remember {
        runCatching {
            Settings.Secure.getString(appContext.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty()
    }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val prefs = remember { appContext.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE) }
    val core = remember { NdhvplayCore(context = appContext, dataDir = dataDir, language = language) }

    var authUser by remember { mutableStateOf<AuthUserUi?>(null) }
    var songsPlayedCount by remember { mutableIntStateOf(prefs.getInt("songs_played_count", 0)) }
    var listeningStats by remember { mutableStateOf(loadListeningStats(appContext)) }
    var showAuthGate by remember { mutableStateOf(false) }
    var authGateMandatory by remember { mutableStateOf(false) }

    LaunchedEffect(pendingOAuthUri) {
        val uri = pendingOAuthUri ?: return@LaunchedEffect
        pendingOAuthUri = null
        val tok = uri.getQueryParameter("token").orEmpty()
        val uid = uri.getQueryParameter("id").orEmpty()
        val uname = uri.getQueryParameter("name").orEmpty()
        val uemail = uri.getQueryParameter("email").orEmpty()
        if (tok.isNotEmpty() && uid.isNotEmpty() && uemail.isNotEmpty()) {
            val savedRaw = withContext(Dispatchers.IO) {
                core.authSaveOAuthJson(tok, uid, uname.ifEmpty { uemail }, uemail)
            }
            val savedObj = savedRaw?.let { runCatching { JSONObject(it) }.getOrNull() }
            if (savedObj?.optBoolean("ok", false) == true) {
                val u = savedObj.optJSONObject("user")
                authUser = AuthUserUi(
                    id = u?.optString("id", uid) ?: uid,
                    name = u?.optString("name", uname) ?: uname,
                    email = u?.optString("email", uemail) ?: uemail,
                )
                showAuthGate = false
                authGateMandatory = false
            }
        }
    }

    var pendingUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var latestCheckText by remember { mutableStateOf("Anda menggunakan versi terbaru ($currentAppVersion).") }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateDownloadProgress by remember { mutableStateOf<Float?>(null) }
    var updateErrorMsg by remember { mutableStateOf<String?>(null) }
    var showUpToDateDialog by remember { mutableStateOf(false) }

    val runUpdateCheck: () -> Unit = {
        if (!isCheckingUpdate) {
            isCheckingUpdate = true
            updateErrorMsg = null
            kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
                val found = withContext(Dispatchers.IO) { checkAppUpdate(currentAppVersion) }
                isCheckingUpdate = false
                if (found != null) {
                    pendingUpdate = found
                    latestCheckText = "Pembaruan v${found.version} tersedia!"
                    postUpdateNotification(appContext, found)
                } else {
                    latestCheckText = "Anda menggunakan versi terbaru ($currentAppVersion)."
                    showUpToDateDialog = true
                }
            }
        }
    }

    LaunchedEffect(core) {
        val statusRaw = withContext(Dispatchers.IO) { core.authStatusJson() }
        if (!statusRaw.isNullOrEmpty()) {
            runCatching {
                val obj = JSONObject(statusRaw)
                val u = obj.optJSONObject("user")
                if (obj.optBoolean("authenticated", false) && u != null) {
                    authUser = AuthUserUi(
                        id = u.optString("id"),
                        name = u.optString("name"),
                        email = u.optString("email"),
                    )
                }
            }
        }
        val verifyRaw = withContext(Dispatchers.IO) { core.authVerifyJson() }
        if (!verifyRaw.isNullOrEmpty()) {
            runCatching {
                val v = JSONObject(verifyRaw)
                when (v.optString("status")) {
                    "invalid" -> authUser = null
                    "valid" -> v.optJSONObject("user")?.let { u ->
                        authUser = AuthUserUi(u.optString("id"), u.optString("name"), u.optString("email"))
                    }
                }
            }
        }
        val initialSettings = JSONObject().apply {
            put("gapless", prefs.getBoolean("set_gapless", true))
            put("skip_silence", prefs.getBoolean("set_skip_silence", false))
            put("crossfade_secs", prefs.getInt("set_crossfade_secs", 0))
            put("normalize", prefs.getString("set_normalize_level", "Normal") ?: "Normal")
            put("log_volume", prefs.getBoolean("set_log_volume", true))
            put("pause_fade", prefs.getBoolean("set_pause_fade", true))
            put("eq_enabled", prefs.getBoolean("set_eq_enabled", false))
            put("eq_preset", prefs.getString("set_eq_preset", "Flat") ?: "Flat")
        }.toString()
        core.applySettings(initialSettings)
        val foundUpdate = withContext(Dispatchers.IO) { checkAppUpdate(currentAppVersion) }
        if (foundUpdate != null) {
            pendingUpdate = foundUpdate
            latestCheckText = "Pembaruan v${foundUpdate.version} tersedia!"
            postUpdateNotification(appContext, foundUpdate)
        }
    }

    DisposableEffect(core) {
        core.loadHome()
        core.loadExplore()
        onDispose { core.close() }
    }

    var activeTab by remember { mutableStateOf(MobileTab.Home) }
    var showSearch by remember { mutableStateOf(false) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showProfileDrawer by remember { mutableStateOf(false) }
    var showListenTogether by remember { mutableStateOf(false) }
    var showListeningStats by remember { mutableStateOf(false) }
    var showWhatsNew by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    var jamCode by remember { mutableStateOf<String?>(null) }
    var jamYouId by remember { mutableStateOf("") }
    var jamHostId by remember { mutableStateOf("") }
    var jamMembers by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var jamControl by remember { mutableStateOf(false) }
    var jamQueue by remember { mutableStateOf(true) }
    var jamStatusMsg by remember { mutableStateOf<String?>(null) }

    var query by remember { mutableStateOf("") }
    var searchHistory by remember { mutableStateOf(loadSearchHistory(appContext)) }
    var suggestTerms by remember { mutableStateOf<List<String>>(emptyList()) }
    var suggestHits by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var suggestRound by remember { mutableLongStateOf(0L) }
    var showSearchResults by remember { mutableStateOf(false) }
    var searchFilter by remember { mutableStateOf(SearchFilter.All) }

    var shelves by remember { mutableStateOf<List<ShelfUi>>(emptyList()) }
    var homeContinuation by remember { mutableStateOf<String?>(null) }
    var isHomeLoading by remember { mutableStateOf(true) }
    var isHomeLoadingMore by remember { mutableStateOf(false) }
    var searchTracks by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var searchVideos by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var searchAlbums by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var searchArtists by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var searchPlaylists by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var recentTracks by remember { mutableStateOf(loadRecentTracks(appContext)) }
    var playlists by remember { mutableStateOf(loadPlaylists(appContext)) }
    var npThemeId by remember { mutableStateOf(prefs.getString("set_np_theme", "default") ?: "default") }
    LaunchedEffect(npThemeId) { applyGlobalTheme(npThemeId) }
    var lyricStyleId by remember { mutableStateOf(prefs.getString("set_lyric_style", "classic") ?: "classic") }

    LaunchedEffect(authUser?.id) {
        if (authUser != null) {
            val pullRaw = withContext(Dispatchers.IO) { core.userSyncPullJson() }
            if (!pullRaw.isNullOrEmpty()) {
                runCatching {
                    val obj = JSONObject(pullRaw)
                    val data = obj.optJSONObject("data")
                    if (obj.optBoolean("ok", false) && data != null) {
                        applyUserSyncData(appContext, data)
                        searchHistory = loadSearchHistory(appContext)
                        recentTracks = loadRecentTracks(appContext)
                        playlists = loadPlaylists(appContext)
                        listeningStats = loadListeningStats(appContext)
                        songsPlayedCount = prefs.getInt("songs_played_count", songsPlayedCount)
                    }
                }
            }
        }
    }

    LaunchedEffect(authUser?.id, songsPlayedCount, playlists, searchHistory, recentTracks) {
        if (authUser != null) {
            delay(1500)
            val payload = buildUserSyncPayloadJson(appContext)
            withContext(Dispatchers.IO) { core.userSyncPushJson(payload) }
        }
    }
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    var trackToAdd by remember { mutableStateOf<TrackItem?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var exploreNewAlbums by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var exploreCharts by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var exploreTop by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var exploreMoods by remember { mutableStateOf<List<MoodGroupUi>>(emptyList()) }
    var isExploreLoading by remember { mutableStateOf(true) }
    var statusText by remember { mutableStateOf("") }
    var lastError by remember { mutableStateOf<String?>(null) }

    var currentTrack by remember { mutableStateOf(loadLastTrack(appContext)) }
    var lyricSources by remember { mutableStateOf<List<LyricSourceUi>>(emptyList()) }
    var selectedLyricIdx by remember { mutableStateOf(0) }
    var translatedLyrics by remember { mutableStateOf<List<String?>>(emptyList()) }
    var translateTarget by remember { mutableStateOf<String?>(null) }
    var isTranslating by remember { mutableStateOf(false) }
    var videoStream by remember { mutableStateOf<VideoStreamUi?>(null) }
    var isVideoLoading by remember { mutableStateOf(false) }
    var generation by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableStateOf<Long?>(null) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    var isShuffle by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableStateOf(RepeatMode.Off) }

    val runSearch: (String) -> Unit = { q ->
        val clean = q.trim()
        if (clean.isNotEmpty()) {
            query = clean
            showSearchResults = true
            searchFilter = SearchFilter.All
            val updated = (listOf(clean) + searchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(15)
            searchHistory = updated
            saveSearchHistory(appContext, updated)
            statusText = "Searching..."
            core.search(clean)
        }
    }

    val playItem: (TrackItem) -> Unit = { item ->
        if (item.playable) {
            if (authUser == null && songsPlayedCount >= 10) {
                core.pause()
                authGateMandatory = true
                showAuthGate = true
            } else {
                songsPlayedCount += 1
                prefs.edit().putInt("songs_played_count", songsPlayedCount).apply()
                listeningStats = recordTrackPlayStats(appContext, item)
                generation += 1
                currentTrack = item
                saveLastTrack(appContext, item)
                lyricSources = emptyList()
                selectedLyricIdx = 0
                translatedLyrics = emptyList()
                translateTarget = null
                isTranslating = false
                videoStream = null
                isVideoLoading = false
                lastError = null
                val updatedRecent = listOf(item) + recentTracks.filterNot { it.id == item.id }.take(24)
                recentTracks = updatedRecent
                saveRecentTracks(appContext, updatedRecent)
                core.play(item.id, generation)
                core.loadLyrics(item.id, item.title, item.artist, item.durationSec)
                statusText = "Loading ${item.title}..."
                if (jamCode != null && jamYouId.isNotEmpty() && jamYouId == jamHostId) {
                    core.jamSyncHost(item.id, item.title, item.artist, item.durationSec, true, 0L)
                }
            }
        } else {
            showSearch = true
            runSearch(item.title)
        }
    }

    BackHandler(enabled = true) {
        when {
            showSignOutDialog -> showSignOutDialog = false
            showExitDialog -> showExitDialog = false
            trackToAdd != null -> trackToAdd = null
            showCreatePlaylistDialog -> showCreatePlaylistDialog = false
            showNowPlaying -> showNowPlaying = false
            showSettings -> showSettings = false
            showListeningStats -> showListeningStats = false
            showWhatsNew -> showWhatsNew = false
            showListenTogether -> showListenTogether = false
            showProfileDrawer -> showProfileDrawer = false
            showSearch -> showSearch = false
            activeTab == MobileTab.Library && selectedPlaylistId != null -> selectedPlaylistId = null
            activeTab != MobileTab.Home -> activeTab = MobileTab.Home
            else -> showExitDialog = true
        }
    }

    val playablePool: () -> List<TrackItem> = {
        val activePl = playlists.firstOrNull { it.id == selectedPlaylistId }?.tracks ?: emptyList()
        (activePl + searchTracks + shelves.flatMap { it.items }.filter { it.playable } + recentTracks)
            .distinctBy { it.id }
    }

    val skipNext: (Boolean) -> Unit = { autoAdvance ->
        val pool = playablePool()
        if (pool.isNotEmpty()) {
            if (isShuffle) {
                val candidates = if (pool.size > 1) pool.filterNot { it.id == currentTrack?.id } else pool
                playItem(candidates.random())
            } else {
                val idx = pool.indexOfFirst { it.id == currentTrack?.id }
                if (idx >= 0 && idx + 1 < pool.size) {
                    playItem(pool[idx + 1])
                } else if (repeatMode == RepeatMode.All) {
                    playItem(pool.first())
                } else if (!autoAdvance && idx < 0) {
                    playItem(pool.first())
                }
            }
        }
    }

    val skipPrev: () -> Unit = {
        if (positionMs > 3000L) {
            core.seek(0L)
        } else {
            val pool = playablePool()
            if (pool.isNotEmpty()) {
                if (isShuffle) {
                    val candidates = if (pool.size > 1) pool.filterNot { it.id == currentTrack?.id } else pool
                    playItem(candidates.random())
                } else {
                    val idx = pool.indexOfFirst { it.id == currentTrack?.id }
                    if (idx > 0) {
                        playItem(pool[idx - 1])
                    } else if (repeatMode == RepeatMode.All) {
                        playItem(pool.last())
                    } else {
                        core.seek(0L)
                    }
                }
            }
        }
    }

    val addTrackToPlaylist: (String, TrackItem) -> Unit = { playlistId, track ->
        val updated = playlists.map { pl ->
            if (pl.id == playlistId && pl.tracks.none { it.id == track.id }) {
                pl.copy(tracks = pl.tracks + track)
            } else {
                pl
            }
        }
        playlists = updated
        savePlaylists(appContext, updated)
    }

    val createPlaylist: (String, TrackItem?) -> Unit = { name, initialTrack ->
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            val newPl = UserPlaylist(
                id = "pl_${System.currentTimeMillis()}",
                name = clean,
                tracks = listOfNotNull(initialTrack),
            )
            val updated = listOf(newPl) + playlists
            playlists = updated
            savePlaylists(appContext, updated)
        }
    }

    val handleTrackFinished: (Long) -> Unit = { finishedGen ->
        statusText = ""
        if (finishedGen == generation) {
            if (repeatMode == RepeatMode.One) {
                currentTrack?.let { playItem(it) }
            } else {
                skipNext(true)
            }
        }
    }
    val latestTrackFinished by rememberUpdatedState(handleTrackFinished)
    val latestTogglePlay by rememberUpdatedState { if (isPlaying) core.pause() else core.resume() }
    val latestSkipNext by rememberUpdatedState { skipNext(false) }
    val latestSkipPrev by rememberUpdatedState { skipPrev() }

    LaunchedEffect(query, showSearchResults) {
        if (!showSearchResults && query.isNotBlank()) {
            delay(if (showNowPlaying) 100 else 250)
            suggestRound += 1
            core.suggest(query.trim(), suggestRound)
        } else if (query.isBlank()) {
            suggestTerms = emptyList()
            suggestHits = emptyList()
        }
    }

    LaunchedEffect(core) {
        while (true) {
            core.playbackSnapshotJson()?.let { raw ->
                val snap = JSONObject(raw)
                val nextPlaying = snap.optBoolean("playing", false)
                if (nextPlaying != isPlaying) isPlaying = nextPlaying
                if (nextPlaying || showNowPlaying) {
                    positionMs = snap.optLong("position_ms", 0L)
                    durationMs = if (snap.has("duration_ms") && !snap.isNull("duration_ms")) {
                        snap.optLong("duration_ms")
                    } else {
                        null
                    }
                }
            }
            core.pollEventsJson()?.let { raw ->
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val ev = arr.getJSONObject(i)
                    when (ev.optString("type")) {
                        "HomeLoaded" -> {
                            val data = ev.getJSONObject("data")
                            shelves = parseShelves(data.optJSONArray("shelves") ?: JSONArray())
                            homeContinuation = data.optString("continuation").takeIf { it.isNotEmpty() && it != "null" }
                            isHomeLoading = false
                            isHomeLoadingMore = false
                            statusText = ""
                        }
                        "HomeMoreLoaded" -> {
                            val data = ev.getJSONObject("data")
                            val more = parseShelves(data.optJSONArray("shelves") ?: JSONArray())
                            shelves = shelves + more
                            homeContinuation = data.optString("continuation").takeIf { it.isNotEmpty() && it != "null" }
                            isHomeLoadingMore = false
                            statusText = ""
                        }
                        "ExploreLoaded" -> {
                            val data = ev.getJSONObject("data")
                            val albumsArr = data.optJSONArray("new_albums") ?: JSONArray()
                            val chartsArr = data.optJSONArray("charts") ?: JSONArray()
                            val topArr = data.optJSONArray("top") ?: JSONArray()
                            val moodsArr = data.optJSONArray("moods") ?: JSONArray()
                            exploreNewAlbums = (0 until albumsArr.length()).mapNotNull { parseCardAsDisplay(albumsArr.optJSONObject(it)) }
                            exploreCharts = (0 until chartsArr.length()).mapNotNull { parseCardAsDisplay(chartsArr.optJSONObject(it)) }
                            exploreTop = (0 until topArr.length()).mapNotNull { parseTrack(topArr.optJSONObject(it)) }
                            exploreMoods = (0 until moodsArr.length()).mapNotNull { gIdx ->
                                val g = moodsArr.optJSONObject(gIdx) ?: return@mapNotNull null
                                val mArr = g.optJSONArray("moods") ?: JSONArray()
                                val items = (0 until mArr.length()).mapNotNull { mIdx ->
                                    val m = mArr.optJSONObject(mIdx) ?: return@mapNotNull null
                                    MoodUi(
                                        title = m.optString("title"),
                                        params = m.optString("params"),
                                        color = m.optLong("color", 0xFFE84A5FL),
                                    )
                                }
                                if (items.isEmpty()) null else MoodGroupUi(title = g.optString("title"), moods = items)
                            }
                            isExploreLoading = false
                        }
                        "Suggestions" -> {
                            val data = ev.getJSONObject("data")
                            if (data.optString("query").equals(query.trim(), ignoreCase = true)) {
                                val termsArr = data.optJSONArray("terms") ?: JSONArray()
                                suggestTerms = (0 until termsArr.length()).mapNotNull {
                                    termsArr.optString(it).takeIf(String::isNotEmpty)
                                }
                                val hitsArr = data.optJSONArray("hits") ?: JSONArray()
                                suggestHits = (0 until hitsArr.length()).mapNotNull {
                                    parseCardAsDisplay(hitsArr.optJSONObject(it))
                                }
                            }
                        }
                        "JamWelcome" -> {
                            val data = ev.getJSONObject("data")
                            jamYouId = data.optString("you")
                            jamHostId = data.optString("host")
                            jamControl = data.optBoolean("control", false)
                            jamQueue = data.optBoolean("queue", true)
                            val mArr = data.optJSONArray("members") ?: JSONArray()
                            jamMembers = (0 until mArr.length()).mapNotNull { idx ->
                                val m = mArr.optJSONObject(idx) ?: return@mapNotNull null
                                m.optString("id") to m.optString("name")
                            }
                            jamStatusMsg = null
                        }
                        "JamMembers" -> {
                            val data = ev.getJSONObject("data")
                            jamHostId = data.optString("host")
                            val mArr = data.optJSONArray("members") ?: JSONArray()
                            jamMembers = (0 until mArr.length()).mapNotNull { idx ->
                                val m = mArr.optJSONObject(idx) ?: return@mapNotNull null
                                m.optString("id") to m.optString("name")
                            }
                        }
                        "JamControl" -> {
                            val data = ev.getJSONObject("data")
                            jamControl = data.optBoolean("control", false)
                            jamQueue = data.optBoolean("queue", true)
                        }
                        "JamState" -> {
                            if (jamYouId.isNotEmpty() && jamYouId != jamHostId) {
                                val data = ev.getJSONObject("data")
                                val vid = data.optString("vid")
                                val playing = data.optBoolean("playing", false)
                                val pos = data.optLong("pos_ms", 0L)
                                val tracksArr = data.optJSONArray("tracks") ?: JSONArray()
                                val remoteTrack = (0 until tracksArr.length())
                                    .mapNotNull { parseTrack(tracksArr.optJSONObject(it)) }
                                    .firstOrNull { it.id == vid }
                                if (vid.isNotEmpty() && currentTrack?.id != vid) {
                                    val t = remoteTrack ?: TrackItem(vid, "Jam Track", "", null, null, true)
                                    generation += 1
                                    currentTrack = t
                                    saveLastTrack(appContext, t)
                                    lyricSources = emptyList()
                                    selectedLyricIdx = 0
                                    translatedLyrics = emptyList()
                                    translateTarget = null
                                    isTranslating = false
                                    videoStream = null
                                    isVideoLoading = false
                                    core.play(vid, generation, pos)
                                    core.loadLyrics(t.id, t.title, t.artist, t.durationSec)
                                } else {
                                    if (playing && !isPlaying) core.resume()
                                    if (!playing && isPlaying) core.pause()
                                }
                            }
                        }
                        "JamTick" -> {
                            if (jamYouId.isNotEmpty() && jamYouId != jamHostId) {
                                val data = ev.getJSONObject("data")
                                val playing = data.optBoolean("playing", false)
                                if (playing && !isPlaying) core.resume()
                                if (!playing && isPlaying) core.pause()
                            }
                        }
                        "JamNotice" -> {
                            jamStatusMsg = ev.optString("data")
                        }
                        "JamClosed" -> {
                            jamCode = null
                            jamMembers = emptyList()
                            jamStatusMsg = ev.optString("data").ifEmpty { "Room ditutup." }
                        }
                        "JamReconnecting" -> {
                            jamStatusMsg = "Menghubungkan ulang..."
                        }
                        "LyricsTranslated" -> {
                            val data = ev.getJSONObject("data")
                            if (data.optString("video_id") == currentTrack?.id) {
                                val arr = data.optJSONArray("lines") ?: JSONArray()
                                val parsed = (0 until arr.length()).map { idx ->
                                    if (arr.isNull(idx)) null else arr.optString(idx).takeIf { it.isNotEmpty() && it != "null" }
                                }
                                if (parsed.any { !it.isNullOrBlank() }) {
                                    isTranslating = false
                                    translatedLyrics = parsed
                                }
                            }
                        }
                        "SearchResults" -> {
                            val data = ev.getJSONObject("data")
                            val songs = data.optJSONArray("tracks") ?: JSONArray()
                            val videos = data.optJSONArray("videos") ?: JSONArray()
                            val albums = data.optJSONArray("albums") ?: JSONArray()
                            val artists = data.optJSONArray("artists") ?: JSONArray()
                            val playlists = data.optJSONArray("playlists") ?: JSONArray()
                            searchTracks = (0 until songs.length()).mapNotNull { parseTrack(songs.optJSONObject(it)) }
                            searchVideos = (0 until videos.length()).mapNotNull { parseTrack(videos.optJSONObject(it)) }
                            searchAlbums = (0 until albums.length()).mapNotNull { parseCardAsDisplay(albums.optJSONObject(it)) }
                            searchArtists = (0 until artists.length()).mapNotNull { parseCardAsDisplay(artists.optJSONObject(it)) }
                            searchPlaylists = (0 until playlists.length()).mapNotNull { parseCardAsDisplay(playlists.optJSONObject(it)) }
                            statusText = ""
                        }
                        "VideoStreamLoaded" -> {
                            val data = ev.getJSONObject("data")
                            if (data.optString("video_id") == currentTrack?.id) {
                                isVideoLoading = false
                                val streamUrl = data.optString("url").takeIf { it.isNotEmpty() && it != "null" }
                                    ?: data.optString("hls").takeIf { it.isNotEmpty() && it != "null" }
                                videoStream = if (streamUrl != null) {
                                    VideoStreamUi(
                                        videoId = data.optString("video_id"),
                                        url = streamUrl,
                                        userAgent = data.optString("user_agent"),
                                        width = data.optInt("width", 16),
                                        height = data.optInt("height", 9),
                                    )
                                } else {
                                    null
                                }
                            }
                        }
                        "LyricsLoaded" -> {
                            val data = ev.getJSONObject("data")
                            if (data.optString("video_id") == currentTrack?.id) {
                                val srcArr = data.optJSONArray("sources") ?: JSONArray()
                                val parsedSources = (0 until srcArr.length()).mapNotNull { sIdx ->
                                    val srcObj = srcArr.optJSONObject(sIdx) ?: return@mapNotNull null
                                    val arrLines = srcObj.optJSONArray("lines") ?: JSONArray()
                                    val lines = (0 until arrLines.length()).map { idx ->
                                        val line = arrLines.getJSONObject(idx)
                                        val partsArr = line.optJSONArray("parts") ?: JSONArray()
                                        val parts = (0 until partsArr.length()).map { pIdx ->
                                            val p = partsArr.getJSONObject(pIdx)
                                            LyricPartUi(
                                                startMs = p.optLong("start_ms", 0L),
                                                durMs = p.optLong("dur_ms", 0L),
                                                text = p.optString("text"),
                                            )
                                        }
                                        LyricLineUi(
                                            startMs = line.optLong("start_ms", 0L),
                                            text = line.optString("text"),
                                            parts = parts,
                                        )
                                    }
                                    if (lines.isEmpty()) null else LyricSourceUi(
                                        provider = srcObj.optString("provider"),
                                        synced = srcObj.optBoolean("synced", false),
                                        wordSynced = srcObj.optBoolean("word_synced", false),
                                        lines = lines,
                                    )
                                }
                                lyricSources = parsedSources
                                val bestIdx = parsedSources.indexOfFirst { it.wordSynced }.takeIf { it >= 0 }
                                    ?: parsedSources.indexOfFirst { it.synced }.takeIf { it >= 0 }
                                    ?: 0
                                selectedLyricIdx = bestIdx
                            }
                        }
                        "PlaybackStarted" -> {
                            statusText = ""
                            lastError = null
                        }
                        "PlaybackFinished" -> {
                            val finishedGen = ev.optJSONObject("data")?.optLong("generation", -1L) ?: -1L
                            latestTrackFinished(finishedGen)
                        }
                        "PlaybackError" -> {
                            val msg = ev.optString("data")
                            statusText = "Error: $msg"
                            lastError = msg
                            isHomeLoading = false
                            isHomeLoadingMore = false
                        }
                        "Offline" -> {
                            isHomeLoading = false
                            isHomeLoadingMore = false
                            statusText = "Offline"
                        }
                    }
                }
            }
            delay(if (showNowPlaying) 100 else 250)
        }
    }

    DisposableEffect(core) {
        PlaybackService.onPlayPause = { latestTogglePlay() }
        PlaybackService.onNext = { latestSkipNext() }
        PlaybackService.onPrev = { latestSkipPrev() }
        PlaybackService.onStop = {
            core.stop()
            PlaybackService.stop(appContext)
        }
        PlaybackService.onSeekTo = { pos -> core.seek(pos) }
        onDispose {
            PlaybackService.onPlayPause = null
            PlaybackService.onNext = null
            PlaybackService.onPrev = null
            PlaybackService.onStop = null
            PlaybackService.onSeekTo = null
            PlaybackService.stop(appContext)
        }
    }

    LaunchedEffect(currentTrack, isPlaying, durationMs) {
        val track = currentTrack ?: return@LaunchedEffect
        val dur = durationMs ?: (track.durationSec?.times(1000L) ?: 0L)
        PlaybackService.update(
            context = appContext,
            title = track.title,
            artist = track.artist,
            thumbUrl = track.thumbUrl,
            isPlaying = isPlaying,
            positionMs = positionMs,
            durationMs = dur,
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(BgObsidian)) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            containerColor = Color.Transparent,
            bottomBar = {
                Column {
                    currentTrack?.let { track ->
                        FloatingPlayerBar(
                            track = track,
                            isPlaying = isPlaying,
                            positionMs = positionMs,
                            durationMs = durationMs,
                            statusText = statusText,
                            onClick = { showNowPlaying = true },
                            onTogglePlay = {
                                if (isPlaying) {
                                    core.pause()
                                } else if (generation == 0L) {
                                    playItem(track)
                                } else {
                                    core.resume()
                                }
                            },
                            onNext = { skipNext(false) },
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BgObsidian.copy(alpha = 0.96f)),
                    ) {
                        HorizontalDivider(color = Hairline, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val navItems = listOf(
                                Triple(MobileTab.Home, "Home", Icons.Rounded.Home),
                                Triple(MobileTab.Explore, "Explore", Icons.Rounded.Explore),
                                Triple(MobileTab.Library, "Library", Icons.Rounded.LibraryMusic),
                            )
                            navItems.forEach { (tab, label, icon) ->
                                val selected = activeTab == tab && !showSearch
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                        ) {
                                            showSearch = false
                                            activeTab = tab
                                            if (tab == MobileTab.Explore &&
                                                exploreNewAlbums.isEmpty() &&
                                                exploreCharts.isEmpty() &&
                                                exploreTop.isEmpty()
                                            ) {
                                                isExploreLoading = true
                                                core.loadExplore()
                                            }
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(18.dp)
                                            .height(2.dp)
                                            .clip(RoundedCornerShape(1.dp))
                                            .background(if (selected) AccentColor else Color.Transparent),
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (selected) TextPrimary else TextDim.copy(alpha = 0.72f),
                                        modifier = Modifier.size(21.dp),
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            fontSize = 11.sp,
                                        ),
                                        color = if (selected) TextPrimary else TextDim.copy(alpha = 0.72f),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                lastError?.let { err ->
                    Surface(
                        color = AccentColor.copy(alpha = 0.22f),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "Playback error: $err",
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                if (showSearch) {
                    SearchSpotifyView(
                        query = query,
                        onQueryChange = {
                            query = it
                            showSearchResults = false
                        },
                        onSearch = { runSearch(query) },
                        onBack = { showSearch = false },
                        showResults = showSearchResults,
                        filter = searchFilter,
                        onFilterChange = { searchFilter = it },
                        history = searchHistory,
                        onRemoveHistory = { term ->
                            val updated = searchHistory.filterNot { it == term }
                            searchHistory = updated
                            saveSearchHistory(appContext, updated)
                        },
                        onClearHistory = {
                            searchHistory = emptyList()
                            saveSearchHistory(appContext, emptyList())
                        },
                        suggestTerms = suggestTerms,
                        suggestHits = suggestHits,
                        tracks = searchTracks,
                        videos = searchVideos,
                        albums = searchAlbums,
                        artists = searchArtists,
                        playlists = searchPlaylists,
                        onPlay = playItem,
                        onAddToPlaylist = { trackToAdd = it },
                    )
                } else {
                    when (activeTab) {
                        MobileTab.Home -> HomeNdhvplayView(
                            shelves = shelves,
                            currentTrack = currentTrack,
                            isPlaying = isPlaying,
                            recentTracks = recentTracks,
                            isLoading = isHomeLoading,
                            isLoadingMore = isHomeLoadingMore,
                            hasMore = homeContinuation != null,
                            onLoadMore = {
                                val token = homeContinuation
                                if (token != null && !isHomeLoadingMore && !isHomeLoading) {
                                    isHomeLoadingMore = true
                                    core.loadHomeMore(token)
                                }
                            },
                            onRefresh = {
                                isHomeLoading = true
                                isHomeLoadingMore = false
                                homeContinuation = null
                                core.loadHome()
                            },
                            onOpenSearch = { showSearch = true },
                            authUser = authUser,
                            onOpenSettings = {
                                if (authUser != null) showProfileDrawer = true else showSettings = true
                            },
                            onTogglePlay = {
                                if (isPlaying) {
                                    core.pause()
                                } else if (generation == 0L) {
                                    currentTrack?.let(playItem)
                                } else {
                                    core.resume()
                                }
                            },
                            onPlay = playItem,
                        )
                        MobileTab.Explore -> ExploreView(
                            newAlbums = exploreNewAlbums,
                            charts = exploreCharts,
                            topSongs = exploreTop,
                            moodGroups = exploreMoods,
                            isLoading = isExploreLoading,
                            onRefresh = {
                                isExploreLoading = true
                                core.loadExplore()
                            },
                            onOpenSearch = { showSearch = true },
                            onMoodClick = { mood ->
                                showSearch = true
                                runSearch(mood.title)
                            },
                            onPlay = playItem,
                            onAddToPlaylist = { trackToAdd = it },
                        )
                        MobileTab.Library -> LibraryView(
                            playlists = playlists,
                            selectedPlaylistId = selectedPlaylistId,
                            onSelectPlaylist = { selectedPlaylistId = it },
                            onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                            onDeletePlaylist = { plId ->
                                val updated = playlists.filterNot { it.id == plId }
                                playlists = updated
                                savePlaylists(appContext, updated)
                                if (selectedPlaylistId == plId) selectedPlaylistId = null
                            },
                            onRemoveFromPlaylist = { plId, trackId ->
                                val updated = playlists.map { pl ->
                                    if (pl.id == plId) pl.copy(tracks = pl.tracks.filterNot { it.id == trackId }) else pl
                                }
                                playlists = updated
                                savePlaylists(appContext, updated)
                            },
                            recentTracks = recentTracks,
                            authUser = authUser,
                            onOpenSettings = {
                                if (authUser != null) showProfileDrawer = true else showSettings = true
                            },
                            onPlay = playItem,
                            onAddToPlaylist = { trackToAdd = it },
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showProfileDrawer && authUser != null,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
        ) {
            authUser?.let { user ->
                ProfileDrawerOverlay(
                    user = user,
                    songsPlayedCount = songsPlayedCount,
                    recentCount = recentTracks.size,
                    jamCode = jamCode,
                    onClose = { showProfileDrawer = false },
                    onSwitchAccount = {
                        showProfileDrawer = false
                        authGateMandatory = false
                        showAuthGate = true
                    },
                    onOpenRecent = {
                        showProfileDrawer = false
                        activeTab = MobileTab.Library
                        selectedPlaylistId = null
                    },
                    onOpenStats = {
                        showProfileDrawer = false
                        listeningStats = loadListeningStats(appContext)
                        showListeningStats = true
                    },
                    onOpenWhatsNew = {
                        showProfileDrawer = false
                        showWhatsNew = true
                    },
                    onOpenListenTogether = {
                        showProfileDrawer = false
                        showListenTogether = true
                    },
                    onOpenSettings = {
                        showProfileDrawer = false
                        showSettings = true
                    },
                    onSignOut = {
                        showSignOutDialog = true
                    },
                )
            }
        }

        AnimatedVisibility(
            visible = showListeningStats,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            ListeningStatsScreen(
                stats = listeningStats,
                onPlay = {
                    showListeningStats = false
                    playItem(it)
                },
                onBack = { showListeningStats = false },
            )
        }

        AnimatedVisibility(
            visible = showWhatsNew,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            WhatsNewScreen(
                currentVersion = currentAppVersion,
                statusText = latestCheckText,
                isChecking = isCheckingUpdate,
                updateInfo = pendingUpdate,
                downloadProgress = updateDownloadProgress,
                errorMsg = updateErrorMsg,
                onCheckUpdate = runUpdateCheck,
                onInstallUpdate = { info ->
                    if (info.apkUrl != null) {
                        updateErrorMsg = null
                        updateDownloadProgress = 0f
                        kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
                            val res = withContext(Dispatchers.IO) {
                                downloadAndInstallApk(appContext, info.apkUrl) { p ->
                                    updateDownloadProgress = p
                                }
                            }
                            updateDownloadProgress = null
                            res.onFailure {
                                updateErrorMsg = "Gagal mengunduh update: ${it.message}"
                            }
                        }
                    } else {
                        appContext.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(info.releaseUrl)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            },
                        )
                    }
                },
                onBack = { showWhatsNew = false },
            )
        }

        AnimatedVisibility(
            visible = showListenTogether,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            ListenTogetherScreen(
                defaultName = authUser?.name?.ifEmpty { "Guest" } ?: "Guest",
                jamCode = jamCode,
                isHost = jamYouId.isNotEmpty() && jamYouId == jamHostId,
                members = jamMembers,
                allowControl = jamControl,
                allowQueue = jamQueue,
                statusMsg = jamStatusMsg,
                onStartJam = { hostName ->
                    val raw = core.jamStartJson(hostName)
                    if (!raw.isNullOrEmpty()) {
                        runCatching {
                            val obj = JSONObject(raw)
                            if (obj.optBoolean("ok", false)) {
                                jamCode = obj.optString("code")
                                jamStatusMsg = null
                                currentTrack?.let { tr ->
                                    core.jamSyncHost(tr.id, tr.title, tr.artist, tr.durationSec, isPlaying, positionMs)
                                }
                            }
                        }
                    }
                },
                onJoinJam = { code, guestName ->
                    val raw = core.jamJoinJson(code, guestName)
                    if (!raw.isNullOrEmpty()) {
                        runCatching {
                            val obj = JSONObject(raw)
                            if (obj.optBoolean("ok", false)) {
                                jamCode = obj.optString("code")
                                jamStatusMsg = null
                            } else {
                                jamStatusMsg = obj.optString("error", "Gagal bergabung.")
                            }
                        }
                    }
                },
                onToggleControl = { ctrl, queue ->
                    jamControl = ctrl
                    jamQueue = queue
                    core.jamSetControl(ctrl, queue)
                },
                onLeaveJam = { endRoom ->
                    core.jamLeave(endRoom)
                    jamCode = null
                    jamMembers = emptyList()
                    jamStatusMsg = null
                },
                onBack = { showListenTogether = false },
            )
        }

        AnimatedVisibility(
            visible = showSettings,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            SettingsScreen(
                volume = volume,
                language = language,
                lastError = lastError,
                authUser = authUser,
                songsPlayedCount = songsPlayedCount,
                npThemeId = npThemeId,
                onSelectNpTheme = { themeId ->
                    npThemeId = themeId
                    prefs.edit().putString("set_np_theme", themeId).apply()
                },
                lyricStyleId = lyricStyleId,
                onSelectLyricStyle = { styleId ->
                    lyricStyleId = styleId
                    prefs.edit().putString("set_lyric_style", styleId).apply()
                },
                onVolumeChange = { v ->
                    volume = v
                    core.setVolume(v)
                },
                onApplySettings = { json -> core.applySettings(json) },
                onOpenAuth = {
                    authGateMandatory = false
                    showAuthGate = true
                },
                onSignOut = {
                    showSignOutDialog = true
                },
                onReloadHome = {
                    isHomeLoading = true
                    core.loadHome()
                    showSettings = false
                },
                onBack = { showSettings = false },
            )
        }

        LaunchedEffect(isTranslating, translateTarget, selectedLyricIdx, currentTrack?.id) {
            val target = translateTarget
            val trackId = currentTrack?.id
            if (!isTranslating || target == null || trackId == null) return@LaunchedEffect
            delay(2500)
            if (!isTranslating || translateTarget != target || currentTrack?.id != trackId) return@LaunchedEffect
            val src = lyricSources.getOrNull(selectedLyricIdx) ?: return@LaunchedEffect
            val rawLines = src.lines.map { it.text }
            val fallback = withContext(Dispatchers.IO) {
                translateLinesFallback(rawLines, target)
            }
            if (translateTarget == target && currentTrack?.id == trackId) {
                if (fallback.any { !it.isNullOrBlank() }) {
                    translatedLyrics = fallback
                }
                isTranslating = false
            }
        }

        LaunchedEffect(showNowPlaying, showSettings, showProfileDrawer, showListenTogether) {
            if (showNowPlaying || showSettings || showProfileDrawer || showListenTogether) {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
            }
        }

        AnimatedVisibility(
            visible = showNowPlaying && currentTrack != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            currentTrack?.let { track ->
                NowPlayingScreen(
                    track = track,
                    npThemeId = npThemeId,
                    onSelectNpTheme = { themeId ->
                        npThemeId = themeId
                        prefs.edit().putString("set_np_theme", themeId).apply()
                    },
                    lyricStyleId = lyricStyleId,
                    onSelectLyricStyle = { styleId ->
                        lyricStyleId = styleId
                        prefs.edit().putString("set_lyric_style", styleId).apply()
                    },
                    lyricSources = lyricSources,
                    selectedLyricIdx = selectedLyricIdx,
                    onSelectLyricSource = {
                        selectedLyricIdx = it
                        translatedLyrics = emptyList()
                        translateTarget = null
                        isTranslating = false
                    },
                    translatedLyrics = translatedLyrics,
                    translateTarget = translateTarget,
                    isTranslating = isTranslating,
                    onToggleTranslate = { targetLang ->
                        if (targetLang == null) {
                            translateTarget = null
                            translatedLyrics = emptyList()
                            isTranslating = false
                        } else {
                            val src = lyricSources.getOrNull(selectedLyricIdx)
                            if (src != null && src.lines.isNotEmpty()) {
                                translateTarget = targetLang
                                isTranslating = true
                                val arr = JSONArray()
                                src.lines.forEach { arr.put(it.text) }
                                core.translateLyrics(
                                    track.id,
                                    src.provider,
                                    arr.toString(),
                                    targetLang,
                                    generation,
                                )
                            }
                        }
                    },
                    videoStream = videoStream,
                    isVideoLoading = isVideoLoading,
                    onRequestVideo = {
                        isVideoLoading = true
                        core.requestVideo(track.id, 480)
                    },
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    volume = volume,
                    isShuffle = isShuffle,
                    repeatMode = repeatMode,
                    statusText = statusText,
                    onCollapse = { showNowPlaying = false },
                    onTogglePlay = { if (isPlaying) core.pause() else core.resume() },
                    onToggleShuffle = { isShuffle = !isShuffle },
                    onCycleRepeat = {
                        repeatMode = when (repeatMode) {
                            RepeatMode.Off -> RepeatMode.All
                            RepeatMode.All -> RepeatMode.One
                            RepeatMode.One -> RepeatMode.Off
                        }
                    },
                    onPrev = skipPrev,
                    onNext = { skipNext(false) },
                    onStop = {
                        core.stop()
                        showNowPlaying = false
                    },
                    onSeek = { ms -> core.seek(ms) },
                    onVolumeChange = { v ->
                        volume = v
                        core.setVolume(v)
                    },
                    onAddToPlaylist = { trackToAdd = track },
                )
            }
        }

        pendingUpdate?.let { info ->
            MandatoryUpdateDialog(
                info = info,
                downloadProgress = updateDownloadProgress,
                errorMsg = updateErrorMsg,
                onUpdateClick = {
                    if (info.apkUrl != null) {
                        updateErrorMsg = null
                        updateDownloadProgress = 0f
                        kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
                            val res = withContext(Dispatchers.IO) {
                                downloadAndInstallApk(appContext, info.apkUrl) { p ->
                                    updateDownloadProgress = p
                                }
                            }
                            updateDownloadProgress = null
                            res.onFailure {
                                updateErrorMsg = "Gagal mengunduh update: ${it.message}"
                            }
                        }
                    } else {
                        appContext.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(info.releaseUrl)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            },
                        )
                    }
                },
            )
        }

        if (showUpToDateDialog) {
            Dialog(
                onDismissRequest = { showUpToDateDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF14131A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .border(1.dp, Hairline, RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Aplikasi Sudah Terbaru",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Anda sudah menggunakan ndhvplay versi terbaru (v$currentAppVersion). Belum ada pembaruan baru yang tersedia.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDim,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { showUpToDateDialog = false },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentColor,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("OK", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (showAuthGate) {
            AuthGateDialog(
                mandatory = authGateMandatory,
                songsPlayedCount = songsPlayedCount,
                onSignIn = { email, password ->
                    withContext(Dispatchers.IO) { core.authSignInJson(email, password, deviceId) }
                },
                onSignUp = { name, email, password ->
                    withContext(Dispatchers.IO) { core.authSignUpJson(name, email, password, deviceId) }
                },
                onOAuth = { provider ->
                    val raw = withContext(Dispatchers.IO) { core.authOAuthUrlJson(provider, deviceId) }
                    val obj = raw?.let { runCatching { JSONObject(it) }.getOrNull() }
                    val url = obj?.optString("url").orEmpty()
                    if (url.isNotEmpty()) {
                        runCatching {
                            appContext.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    }
                },
                onAuthenticated = { user ->
                    authUser = user
                    showAuthGate = false
                    authGateMandatory = false
                },
                onDismiss = {
                    if (!authGateMandatory) showAuthGate = false
                },
            )
        }

        if (showSignOutDialog) {
            Dialog(
                onDismissRequest = { showSignOutDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF14131A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .border(1.dp, Hairline, RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(AccentColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = AccentColor,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Keluar dari akun?",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Anda harus masuk kembali untuk mendengarkan lagu jika batas mode tamu telah tercapai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDim,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showSignOutDialog = false },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            ) {
                                Text("Batal", color = TextPrimary, fontWeight = FontWeight.Medium)
                            }
                            Button(
                                onClick = {
                                    core.stop()
                                    PlaybackService.stop(appContext)
                                    isPlaying = false
                                    showNowPlaying = false
                                    core.authSignOut()
                                    authUser = null
                                    showSignOutDialog = false
                                    showProfileDrawer = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentColor,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            ) {
                                Text("Sign out", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (showExitDialog) {
            Dialog(
                onDismissRequest = { showExitDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF14131A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .border(1.dp, Hairline, RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(AccentColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = AccentColor,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Keluar dari ndhvplay?",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Apakah Anda yakin ingin menutup aplikasi?",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDim,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showExitDialog = false },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            ) {
                                Text("Batal", color = TextPrimary, fontWeight = FontWeight.Medium)
                            }
                            Button(
                                onClick = {
                                    showExitDialog = false
                                    core.stop()
                                    PlaybackService.stop(appContext)
                                    isPlaying = false
                                    activity?.finishAffinity()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentColor,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            ) {
                                Text("Keluar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (showCreatePlaylistDialog) {
            CreatePlaylistDialog(
                onDismiss = { showCreatePlaylistDialog = false },
                onConfirm = { name ->
                    createPlaylist(name, null)
                    showCreatePlaylistDialog = false
                },
            )
        }

        trackToAdd?.let { pendingTrack ->
            AddToPlaylistDialog(
                track = pendingTrack,
                playlists = playlists,
                onDismiss = { trackToAdd = null },
                onSelectPlaylist = { plId ->
                    addTrackToPlaylist(plId, pendingTrack)
                    trackToAdd = null
                },
                onCreateNew = { name ->
                    createPlaylist(name, pendingTrack)
                    trackToAdd = null
                },
            )
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = TextPrimary,
    selectedTextColor = TextPrimary,
    unselectedIconColor = TextDim,
    unselectedTextColor = TextDim,
    indicatorColor = SurfaceCard,
)

@Composable
private fun HomeNdhvplayView(
    shelves: List<ShelfUi>,
    currentTrack: TrackItem?,
    isPlaying: Boolean,
    recentTracks: List<TrackItem>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    hasMore: Boolean,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    authUser: AuthUserUi?,
    onOpenSettings: () -> Unit,
    onTogglePlay: () -> Unit,
    onPlay: (TrackItem) -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState, shelves.size, hasMore, isLoadingMore, isLoading) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible to layout.totalItemsCount
        }.collect { (lastVisible, totalCount) ->
            if (totalCount > 0 && lastVisible >= totalCount - 3 && hasMore && !isLoadingMore && !isLoading) {
                onLoadMore()
            }
        }
    }

    val heroEntry: Pair<String, TrackItem>? = remember(currentTrack, isPlaying, recentTracks, shelves) {
        when {
            currentTrack?.playable == true -> (if (isPlaying) "SEDANG DIPUTAR" else "DIJEDA") to currentTrack
            recentTracks.any { it.playable } -> "TERAKHIR DIPUTAR" to recentTracks.first { it.playable }
            else -> shelves.flatMap { it.items }.firstOrNull { it.playable }?.let { "PILIHAN UTAMA" to it }
        }
    }

    val quickStripItems: List<TrackItem> = remember(recentTracks, shelves, heroEntry) {
        val heroId = heroEntry?.second?.id
        val fromRecent = recentTracks.filter { it.playable && it.id != heroId }
        val pool = if (fromRecent.size >= 3) {
            fromRecent
        } else {
            (fromRecent + shelves.flatMap { it.items }.filter { it.playable && it.id != heroId })
                .distinctBy { it.id }
        }
        pool.take(8)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Editorial ndhvplay header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.mipmap.ic_launcher),
                        contentDescription = "ndhvplay logo",
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Column {
                        Text(
                            text = "ndhvplay",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp,
                            ),
                            color = TextPrimary,
                        )
                        Text(
                            text = greeting(),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDim,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceGlass)
                            .border(1.dp, Hairline, CircleShape)
                            .clickable(onClick = onOpenSearch),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = TextPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceGlass)
                            .border(1.dp, Hairline, CircleShape)
                            .clickable(onClick = onRefresh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            tint = TextDim,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceGlass)
                            .border(1.dp, Hairline, CircleShape)
                            .clickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center,
                    ) {
                        ProfileOrSettingsIcon(authUser = authUser)
                    }
                }
            }
        }

        if (isLoading && shelves.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = AccentColor)
                }
            }
        } else if (shelves.isEmpty() && heroEntry == null) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Belum ada feed beranda.", color = TextDim)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onRefresh) {
                        Text("Coba Lagi")
                    }
                }
            }
        }

        // Large Hero / Featured Card
        if (heroEntry != null) {
            val (badgeLabel, heroItem) = heroEntry
            val isHeroCurrent = currentTrack?.id == heroItem.id
            val isHeroPlaying = isHeroCurrent && isPlaying
            val handleHeroAction = {
                if (isHeroCurrent) onTogglePlay() else onPlay(heroItem)
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(224.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, AccentColor.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                        .clickable { handleHeroAction() },
                ) {
                    TrackThumbnail(
                        url = highResThumbUrl(heroItem.thumbUrl),
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.18f),
                                        Color.Black.copy(alpha = 0.52f),
                                        BgObsidian.copy(alpha = 0.96f),
                                    ),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(50))
                            .background(BgObsidian.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AccentColor),
                        )
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                            ),
                            color = TextPrimary,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                        ) {
                            Text(
                                text = heroItem.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (heroItem.artist.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = heroItem.artist,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextDim,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AccentColor)
                                .clickable { handleHeroAction() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isHeroPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isHeroPlaying) "Jeda" else "Putar",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }

        // Compact horizontal strip (replaces Spotify 2x3 grid)
        if (quickStripItems.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(AccentColor),
                        )
                        Text(
                            text = if (recentTracks.size >= 3) "Lanjutkan Cepat" else "Pilihan Cepat",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(quickStripItems, key = { "quick_${it.id}_${it.title}" }) { item ->
                            Row(
                                modifier = Modifier
                                    .width(216.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SurfaceGlass)
                                    .border(1.dp, Hairline, RoundedCornerShape(14.dp))
                                    .clickable { onPlay(item) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                TrackThumbnail(
                                    url = item.thumbUrl,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (item.artist.isNotEmpty()) {
                                        Text(
                                            text = item.artist,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextDim,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Editorial shelves with alternating showcase & framed glass cards
        itemsIndexed(shelves) { shelfIdx, shelf ->
            Column {
                shelf.strapline?.let { strap ->
                    Text(
                        text = strap.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = AccentColor.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AccentColor),
                    )
                    Text(
                        text = shelf.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(shelf.items, key = { "${shelf.title}_${it.id}_${it.title}" }) { item ->
                        if (shelfIdx % 2 == 0) {
                            // Editorial overlay card
                            Box(
                                modifier = Modifier
                                    .width(176.dp)
                                    .height(184.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, Hairline, RoundedCornerShape(16.dp))
                                    .clickable { onPlay(item) },
                            ) {
                                TrackThumbnail(
                                    url = highResThumbUrl(item.thumbUrl),
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.Black.copy(alpha = 0.35f),
                                                    BgObsidian.copy(alpha = 0.94f),
                                                ),
                                            ),
                                        ),
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (item.artist.isNotEmpty()) {
                                        Text(
                                            text = item.artist,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextDim,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        } else {
                            // Framed glass card
                            Column(
                                modifier = Modifier
                                    .width(152.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SurfaceGlass)
                                    .border(1.dp, Hairline, RoundedCornerShape(16.dp))
                                    .clickable { onPlay(item) }
                                    .padding(8.dp),
                            ) {
                                TrackThumbnail(
                                    url = item.thumbUrl,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(11.dp)),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.artist.isNotEmpty()) {
                                    Text(
                                        text = item.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextDim,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isLoadingMore) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = AccentColor,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchSpotifyView(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onBack: () -> Unit,
    showResults: Boolean,
    filter: SearchFilter,
    onFilterChange: (SearchFilter) -> Unit,
    history: List<String>,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    suggestTerms: List<String>,
    suggestHits: List<TrackItem>,
    tracks: List<TrackItem>,
    videos: List<TrackItem>,
    albums: List<TrackItem>,
    artists: List<TrackItem>,
    playlists: List<TrackItem>,
    onPlay: (TrackItem) -> Unit,
    onAddToPlaylist: (TrackItem) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val dismissKeyboard: () -> Unit = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }
    val resultsListState = rememberLazyListState()
    LaunchedEffect(resultsListState.isScrollInProgress) {
        if (resultsListState.isScrollInProgress) {
            dismissKeyboard()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = dismissKeyboard,
            ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("What do you want to listen to?", color = TextDim) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextDim) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextDim)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(21.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    dismissKeyboard()
                    onSearch()
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceGlass,
                    focusedBorderColor = Color.White.copy(alpha = 0.25f),
                    unfocusedBorderColor = Hairline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
            )
        }

        if (!showResults) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (query.isBlank() && history.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SectionHeader("Recent searches")
                            TextButton(onClick = onClearHistory) {
                                Text("Clear", color = TextDim)
                            }
                        }
                    }
                    items(history, key = { "hist_$it" }) { term ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    dismissKeyboard()
                                    onQueryChange(term)
                                    onSearch()
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = TextDim, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(term, color = TextPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            IconButton(onClick = { onRemoveHistory(term) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = TextDim, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                } else {
                    if (suggestHits.isNotEmpty()) {
                        item { SectionHeader("Top matches") }
                        items(suggestHits, key = { "hit_${it.id}_${it.title}" }) { hit ->
                            TrackRow(
                                track = hit,
                                onClick = {
                                    dismissKeyboard()
                                    onPlay(hit)
                                },
                                onAddToPlaylist = if (hit.playable) ({ onAddToPlaylist(hit) }) else null,
                            )
                        }
                    }
                    if (suggestTerms.isNotEmpty()) {
                        item { SectionHeader("Suggestions") }
                        items(suggestTerms, key = { "sug_$it" }) { term ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        dismissKeyboard()
                                        onQueryChange(term)
                                        onSearch()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = TextDim, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(term, color = TextPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Icon(Icons.Rounded.NorthWest, contentDescription = null, tint = TextDim, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SearchFilter.entries) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = {
                            dismissKeyboard()
                            onFilterChange(f)
                        },
                        label = { Text(f.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TextPrimary,
                            selectedLabelColor = BgObsidian,
                            containerColor = SurfaceCard,
                            labelColor = TextPrimary,
                        ),
                    )
                }
            }

            LazyColumn(
                state = resultsListState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if ((filter == SearchFilter.All || filter == SearchFilter.Songs) && tracks.isNotEmpty()) {
                    item { SectionHeader("Songs") }
                    items(tracks, key = { "song_${it.id}" }) { track ->
                        TrackRow(
                            track = track,
                            onClick = {
                                dismissKeyboard()
                                onPlay(track)
                            },
                            onAddToPlaylist = { onAddToPlaylist(track) },
                        )
                    }
                }
                if ((filter == SearchFilter.All || filter == SearchFilter.Videos) && videos.isNotEmpty()) {
                    item { SectionHeader("Videos") }
                    items(videos, key = { "vid_${it.id}" }) { track ->
                        TrackRow(
                            track = track,
                            onClick = {
                                dismissKeyboard()
                                onPlay(track)
                            },
                            onAddToPlaylist = { onAddToPlaylist(track) },
                        )
                    }
                }
                if ((filter == SearchFilter.All || filter == SearchFilter.Albums) && albums.isNotEmpty()) {
                    item { SectionHeader("Albums") }
                    items(albums, key = { "alb_${it.id}_${it.title}" }) { alb ->
                        TrackRow(
                            track = alb,
                            onClick = {
                                dismissKeyboard()
                                onPlay(alb)
                            },
                        )
                    }
                }
                if ((filter == SearchFilter.All || filter == SearchFilter.Artists) && artists.isNotEmpty()) {
                    item { SectionHeader("Artists") }
                    items(artists, key = { "art_${it.id}_${it.title}" }) { art ->
                        TrackRow(
                            track = art,
                            onClick = {
                                dismissKeyboard()
                                onPlay(art)
                            },
                        )
                    }
                }
                if ((filter == SearchFilter.All || filter == SearchFilter.Playlists) && playlists.isNotEmpty()) {
                    item { SectionHeader("Playlists") }
                    items(playlists, key = { "pl_${it.id}_${it.title}" }) { pl ->
                        TrackRow(
                            track = pl,
                            onClick = {
                                dismissKeyboard()
                                onPlay(pl)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreView(
    newAlbums: List<TrackItem>,
    charts: List<TrackItem>,
    topSongs: List<TrackItem>,
    moodGroups: List<MoodGroupUi>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onMoodClick: (MoodUi) -> Unit,
    onPlay: (TrackItem) -> Unit,
    onAddToPlaylist: (TrackItem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Explore",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Row {
                    IconButton(onClick = onOpenSearch) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = TextPrimary)
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = TextDim)
                    }
                }
            }
        }

        if (isLoading && newAlbums.isEmpty() && charts.isEmpty() && topSongs.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentColor)
                }
            }
        }

        if (newAlbums.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "Popular new releases",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(newAlbums, key = { "new_${it.id}_${it.title}" }) { item ->
                            Column(
                                modifier = Modifier
                                    .width(148.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onPlay(item) },
                            ) {
                                TrackThumbnail(
                                    url = item.thumbUrl,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(item.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (item.artist.isNotEmpty()) {
                                    Text(item.artist, style = MaterialTheme.typography.bodySmall, color = TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (charts.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "Charts",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(charts, key = { "chart_${it.id}_${it.title}" }) { item ->
                            Column(
                                modifier = Modifier
                                    .width(148.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onPlay(item) },
                            ) {
                                TrackThumbnail(
                                    url = item.thumbUrl,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(item.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (item.artist.isNotEmpty()) {
                                    Text(item.artist, style = MaterialTheme.typography.bodySmall, color = TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (topSongs.isNotEmpty()) {
            item {
                Text(
                    text = "Trending songs",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            items(topSongs.take(15), key = { "top_${it.id}" }) { song ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TrackRow(track = song, onClick = { onPlay(song) }, onAddToPlaylist = { onAddToPlaylist(song) })
                }
            }
        }

        moodGroups.forEach { group ->
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    group.moods.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { mood ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SurfaceCard)
                                        .clickable { onMoodClick(mood) },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .height(48.dp)
                                            .background(Color(mood.color.toInt() or 0xFF000000.toInt())),
                                    )
                                    Text(
                                        text = mood.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryView(
    playlists: List<UserPlaylist>,
    selectedPlaylistId: String?,
    onSelectPlaylist: (String?) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveFromPlaylist: (String, String) -> Unit,
    recentTracks: List<TrackItem>,
    authUser: AuthUserUi?,
    onOpenSettings: () -> Unit,
    onPlay: (TrackItem) -> Unit,
    onAddToPlaylist: (TrackItem) -> Unit,
) {
    val activePlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }
    if (activePlaylist != null) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = { onSelectPlaylist(null) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text(
                        text = activePlaylist.name,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { onDeletePlaylist(activePlaylist.id) }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete playlist", tint = TextDim)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (activePlaylist.tracks.isEmpty()) {
                Text("No songs in this playlist yet. Tap + on any song to add it.", color = TextDim)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(activePlaylist.tracks, key = { "pl_${activePlaylist.id}_${it.id}" }) { track ->
                        TrackRow(
                            track = track,
                            onClick = { onPlay(track) },
                            onRemove = { onRemoveFromPlaylist(activePlaylist.id, track.id) },
                        )
                    }
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Your Library",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            Row {
                IconButton(onClick = onCreatePlaylistClick) {
                    Icon(Icons.Rounded.Add, contentDescription = "New playlist", tint = TextPrimary)
                }
                IconButton(onClick = onOpenSettings) {
                    ProfileOrSettingsIcon(authUser = authUser)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SectionHeader("Playlists")
                    TextButton(onClick = onCreatePlaylistClick) {
                        Text("+ New Playlist", color = AccentColor)
                    }
                }
            }
            if (playlists.isEmpty()) {
                item {
                    Text(
                        text = "Tap + New Playlist to create your first playlist.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDim,
                    )
                }
            } else {
                items(playlists, key = { it.id }) { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceCard.copy(alpha = 0.8f))
                            .clickable { onSelectPlaylist(pl.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(6.dp)).background(SurfaceGlass),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = AccentColor)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                            Text("${pl.tracks.size} songs", style = MaterialTheme.typography.bodySmall, color = TextDim)
                        }
                    }
                }
            }
            item { SectionHeader("Recently Played") }
            if (recentTracks.isEmpty()) {
                item {
                    Text(
                        text = "Songs you play will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDim,
                    )
                }
            } else {
                items(recentTracks, key = { "rec_${it.id}" }) { track ->
                    TrackRow(track = track, onClick = { onPlay(track) }, onAddToPlaylist = { onAddToPlaylist(track) })
                }
            }
        }
    }
}

private enum class SettingsGroup(val title: String) {
    Listening("Listening"),
    Look("Look"),
    Accounts("Accounts"),
    App("App"),
}

private enum class SettingsCategory(
    val group: SettingsGroup,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Playback(SettingsGroup.Listening, "Playback", Icons.Rounded.PlayArrow),
    Sound(SettingsGroup.Listening, "Sound", Icons.AutoMirrored.Rounded.VolumeUp),
    Equalizer(SettingsGroup.Listening, "Equalizer", Icons.Rounded.Equalizer),
    Lyrics(SettingsGroup.Listening, "Lyrics", Icons.Rounded.Lyrics),
    MusicVideos(SettingsGroup.Listening, "Music videos", Icons.Rounded.Videocam),
    ContentRatings(SettingsGroup.Listening, "Content & ratings", Icons.Rounded.Shield),
    Themes(SettingsGroup.Look, "Themes", Icons.Rounded.Palette),
    Appearance(SettingsGroup.Look, "Appearance", Icons.Rounded.Brush),
    MiniPlayer(SettingsGroup.Look, "Mini player", Icons.Rounded.PictureInPictureAlt),
    AppIcon(SettingsGroup.Look, "App icon", Icons.Rounded.Apps),
    Account(SettingsGroup.Accounts, "Account", Icons.Rounded.AccountCircle),
    Connections(SettingsGroup.Accounts, "Connections", Icons.Rounded.Link),
    Discord(SettingsGroup.Accounts, "Discord", Icons.Rounded.SportsEsports),
    General(SettingsGroup.App, "General", Icons.Rounded.Settings),
    Downloads(SettingsGroup.App, "Downloads", Icons.Rounded.Download),
    KeyboardShortcuts(SettingsGroup.App, "Keyboard shortcuts", Icons.Rounded.Keyboard),
    Advanced(SettingsGroup.App, "Advanced", Icons.Rounded.Tune),
    About(SettingsGroup.App, "About", Icons.Rounded.Info),
}

@Composable
private fun ProfileOrSettingsIcon(authUser: AuthUserUi?) {
    if (authUser != null) {
        val initial = authUser.name.trim().firstOrNull()?.uppercaseChar()
            ?: authUser.email.trim().firstOrNull()?.uppercaseChar()
            ?: 'U'
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color(0xFF3EA6FF)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.Black,
            )
        }
    } else {
        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextPrimary)
    }
}

@Composable
private fun ProfileDrawerOverlay(
    user: AuthUserUi,
    songsPlayedCount: Int,
    recentCount: Int,
    jamCode: String?,
    onClose: () -> Unit,
    onSwitchAccount: () -> Unit,
    onOpenRecent: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    onOpenListenTogether: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val appVersion = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
                ?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: "1.2.3"
    }
    val initial = user.name.trim().firstOrNull()?.uppercaseChar()
        ?: user.email.trim().firstOrNull()?.uppercaseChar()
        ?: 'U'

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 52.dp)
                .background(Color(0xFF121212))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            // Profile card (matching Spotify drawer)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1E1E1E))
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3EA6FF)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name.ifEmpty { "Pengguna ndhvplay" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Hairline)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSignOut)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(AccentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = AccentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Sign out",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = AccentColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ProfileDrawerMenuRow(
                icon = Icons.Rounded.ShowChart,
                title = "Statistik mendengarkan",
                subtitle = "$songsPlayedCount lagu diputar",
                onClick = onOpenStats,
            )
            ProfileDrawerMenuRow(
                icon = Icons.Rounded.History,
                title = "Baru Diputar",
                subtitle = "$recentCount lagu terakhir",
                onClick = onOpenRecent,
            )
            ProfileDrawerMenuRow(
                icon = Icons.Rounded.Campaign,
                title = "Info Terkini",
                subtitle = "ndhvplay $appVersion • Cek pembaruan",
                onClick = onOpenWhatsNew,
            )
            ProfileDrawerMenuRow(
                icon = Icons.Rounded.Group,
                title = "Listen together",
                subtitle = if (jamCode != null) "Aktif: $jamCode" else "Dengarkan musik bareng teman",
                onClick = onOpenListenTogether,
            )
            ProfileDrawerMenuRow(
                icon = Icons.Rounded.Settings,
                title = "Pengaturan dan privasi",
                subtitle = null,
                onClick = onOpenSettings,
            )

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(id = R.mipmap.ic_launcher),
                    contentDescription = "ndhvplay logo",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ndhvplay",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://nadhivadam.my.id/")))
                        }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Dibuat oleh Nadhiv Adam",
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
                        color = AccentColor,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = AccentColor,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDrawerMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String?,
    tint: Color = TextPrimary,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = tint)
            if (!subtitle.isNullOrEmpty()) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextDim)
            }
        }
    }
}

@Composable
private fun ListeningStatsScreen(
    stats: ListeningStatsUi,
    onPlay: (TrackItem) -> Unit,
    onBack: () -> Unit,
) {
    val totalMin = (stats.totalSeconds / 60L).coerceAtLeast(0L)
    val hours = totalMin / 60L
    val mins = totalMin % 60L
    val timeLabel = if (hours > 0) "${hours}j ${mins}m" else "${mins} menit"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "Statistik mendengarkan",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCard,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Hairline, RoundedCornerShape(14.dp)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Total Lagu", style = MaterialTheme.typography.labelMedium, color = TextDim)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${stats.totalPlays}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentColor,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCard,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Hairline, RoundedCornerShape(14.dp)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Estimasi Waktu", style = MaterialTheme.typography.labelMedium, color = TextDim)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }

            if (stats.topArtists.isNotEmpty()) {
                item { SectionHeader("Artis Teratas") }
                items(stats.topArtists.size) { idx ->
                    val (artist, count) = stats.topArtists[idx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceCard.copy(alpha = 0.7f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AccentColor,
                            modifier = Modifier.width(34.dp),
                        )
                        Text(
                            text = artist,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "$count× diputar",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextDim,
                        )
                    }
                }
            }

            if (stats.topTracks.isNotEmpty()) {
                item { SectionHeader("Lagu Paling Sering Diputar") }
                items(stats.topTracks, key = { "stat_${it.first.id}" }) { (track, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceGlass.copy(alpha = 0.65f))
                            .clickable { onPlay(track) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TrackThumbnail(
                            url = track.thumbUrl,
                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(6.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (track.artist.isNotEmpty()) {
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextDim,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Text(
                            text = "$count×",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = AccentColor,
                        )
                    }
                }
            } else {
                item {
                    Text(
                        text = "Putar beberapa lagu untuk melihat statistik mendengarkan Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDim,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WhatsNewScreen(
    currentVersion: String,
    statusText: String,
    isChecking: Boolean,
    updateInfo: AppUpdateInfo?,
    downloadProgress: Float?,
    errorMsg: String?,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (AppUpdateInfo) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "Info Terkini & Pembaruan",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
        }

        SettingsCardGroup(title = "Status Aplikasi") {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ndhvplay v$currentVersion", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Text(statusText, style = MaterialTheme.typography.bodySmall, color = if (updateInfo != null) AccentColor else TextDim)

                if (downloadProgress != null) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        color = AccentColor,
                        trackColor = SurfaceGlass,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    )
                    Text("Mengunduh pembaruan... ${(downloadProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextDim)
                }

                errorMsg?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = AccentColor)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onCheckUpdate, enabled = !isChecking && downloadProgress == null) {
                        if (isChecking) {
                            CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = TextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text("Cek Pembaruan", color = TextPrimary)
                    }
                    if (updateInfo != null) {
                        Button(
                            onClick = { onInstallUpdate(updateInfo) },
                            enabled = downloadProgress == null,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Update v${updateInfo.version}")
                        }
                    }
                }
            }
        }

        SettingsCardGroup(title = if (updateInfo != null) "Catatan Rilis v${updateInfo.version}" else "Apa yang baru di v$currentVersion") {
            Text(
                text = updateInfo?.notes?.ifBlank { "Pembaruan aplikasi tersedia." }
                    ?: "• Karaoke lirik berjalan per kata\n• Listen together (Jam) sinkronisasi real-time\n• Pemutar video tersinkronisasi di Now Playing\n• Statistik mendengarkan & sistem pembaruan dalam aplikasi",
                style = MaterialTheme.typography.bodySmall,
                color = TextDim,
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}

@Composable
private fun MandatoryUpdateDialog(
    info: AppUpdateInfo,
    downloadProgress: Float?,
    errorMsg: String?,
    onUpdateClick: () -> Unit,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF14131A),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .border(1.dp, Hairline, RoundedCornerShape(24.dp)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AccentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = AccentColor,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Pembaruan Wajib Tersedia",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Versi terbaru ndhvplay v${info.version} telah dirilis. Anda harus memperbarui aplikasi sebelum dapat melanjutkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDim,
                    textAlign = TextAlign.Center,
                )
                if (info.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = info.notes.take(260),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDim,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceGlass)
                            .padding(10.dp),
                    )
                }
                if (downloadProgress != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        color = AccentColor,
                        trackColor = SurfaceGlass,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Mengunduh APK... ${(downloadProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDim,
                    )
                }
                errorMsg?.let { err ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(err, style = MaterialTheme.typography.bodySmall, color = AccentColor, textAlign = TextAlign.Center)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onUpdateClick,
                    enabled = downloadProgress == null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentColor,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Text(
                        text = if (downloadProgress != null) "Mengunduh..." else "Update Sekarang",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun ListenTogetherScreen(
    defaultName: String,
    jamCode: String?,
    isHost: Boolean,
    members: List<Pair<String, String>>,
    allowControl: Boolean,
    allowQueue: Boolean,
    statusMsg: String?,
    onStartJam: (String) -> Unit,
    onJoinJam: (String, String) -> Unit,
    onToggleControl: (Boolean, Boolean) -> Unit,
    onLeaveJam: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var nameInput by remember(defaultName) { mutableStateOf(defaultName) }
    var codeInput by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "Listen together",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Mulai jam dan teman Anda mendengarkan apa yang Anda putar di waktu yang sama.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextDim,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (jamCode == null) {
            SettingsCardGroup(title = "Start a jam") {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Host a jam", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            Text("Dapatkan kode room untuk dibagikan", style = MaterialTheme.typography.bodySmall, color = TextDim)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { onStartJam(nameInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            SettingsCardGroup(title = "Join a jam") {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Masukkan kode 6 karakter dari host",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDim,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it.uppercase() },
                            placeholder = { Text("ABC234", color = TextDim) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = { onJoinJam(codeInput, nameInput) },
                            enabled = codeInput.trim().length >= 6,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        ) {
                            Text("Join", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            SettingsCardGroup(title = if (isHost) "Active Jam (Host)" else "Active Jam (Guest)") {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Room Code", style = MaterialTheme.typography.labelMedium, color = TextDim)
                            Text(
                                text = jamCode,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(jamCode))
                                copied = true
                            },
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (copied) "Copied" else "Copy", color = TextPrimary)
                        }
                    }

                    HorizontalDivider(color = Hairline)

                    Text("Members (${members.size})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    if (members.isEmpty()) {
                        Text("Menghubungkan ke room...", style = MaterialTheme.typography.bodySmall, color = TextDim)
                    } else {
                        members.forEach { (_, memberName) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = AccentColor, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(memberName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }

                    if (isHost) {
                        HorizontalDivider(color = Hairline)
                        SettingsToggleRow(
                            title = "Izinkan tamu kontrol pemutaran",
                            subtitle = "Tamu dapat play/pause dan skip",
                            checked = allowControl,
                            onCheckedChange = { onToggleControl(it, allowQueue) },
                        )
                    }

                    HorizontalDivider(color = Hairline)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { onLeaveJam(false) }) {
                            Text("Leave", color = TextPrimary)
                        }
                        if (isHost) {
                            Button(
                                onClick = { onLeaveJam(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                            ) {
                                Text("End Jam", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        statusMsg?.let { msg ->
            Spacer(modifier = Modifier.height(14.dp))
            Text(msg, style = MaterialTheme.typography.bodySmall, color = AccentColor)
        }
    }
}

@Composable
private fun SettingsScreen(
    volume: Float,
    language: String,
    lastError: String?,
    authUser: AuthUserUi?,
    songsPlayedCount: Int,
    npThemeId: String,
    onSelectNpTheme: (String) -> Unit,
    lyricStyleId: String,
    onSelectLyricStyle: (String) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onApplySettings: (String) -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit,
    onReloadHome: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val appVersion = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
                ?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: "1.2.3"
    }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val prefs = remember { context.getSharedPreferences("ndhvplay_prefs", Context.MODE_PRIVATE) }

    var selectedCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    var autoUpdates by remember { mutableStateOf(prefs.getBoolean("set_auto_updates", true)) }
    var updateChannel by remember { mutableStateOf(prefs.getString("set_update_channel", "Stable") ?: "Stable") }
    var updateStatusMsg by remember { mutableStateOf("You're on the latest version ($appVersion).") }
    var whatsNewExpanded by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf(false) }

    var gapless by remember { mutableStateOf(prefs.getBoolean("set_gapless", true)) }
    var skipSilence by remember { mutableStateOf(prefs.getBoolean("set_skip_silence", false)) }
    var crossfadeSecs by remember { mutableIntStateOf(prefs.getInt("set_crossfade_secs", 0)) }
    var autoPlayNext by remember { mutableStateOf(prefs.getBoolean("set_auto_play", true)) }
    var normalizeLevel by remember { mutableStateOf(prefs.getString("set_normalize_level", "Normal") ?: "Normal") }
    var logVolume by remember { mutableStateOf(prefs.getBoolean("set_log_volume", true)) }
    var pauseFade by remember { mutableStateOf(prefs.getBoolean("set_pause_fade", true)) }
    var eqEnabled by remember { mutableStateOf(prefs.getBoolean("set_eq_enabled", false)) }
    var eqPreset by remember { mutableStateOf(prefs.getString("set_eq_preset", "Flat") ?: "Flat") }
    var lyricAutoScroll by remember { mutableStateOf(prefs.getBoolean("set_lyric_scroll", true)) }
    var audioOnlyMode by remember { mutableStateOf(prefs.getBoolean("set_audio_only", true)) }
    var explicitFilter by remember { mutableStateOf(prefs.getBoolean("set_explicit_filter", false)) }
    var showMiniPlayer by remember { mutableStateOf(prefs.getBoolean("set_mini_player", true)) }

    val pushCoreSettings: () -> Unit = {
        val json = JSONObject().apply {
            put("gapless", gapless)
            put("skip_silence", skipSilence)
            put("crossfade_secs", crossfadeSecs)
            put("normalize", normalizeLevel)
            put("log_volume", logVolume)
            put("pause_fade", pauseFade)
            put("eq_enabled", eqEnabled)
            put("eq_preset", eqPreset)
        }.toString()
        onApplySettings(json)
    }

    LaunchedEffect(copiedNotice) {
        if (copiedNotice) {
            delay(2000)
            copiedNotice = false
        }
    }

    BackHandler(enabled = selectedCategory != null) {
        selectedCategory = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    if (selectedCategory != null) selectedCategory = null else onBack()
                },
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            if (selectedCategory == null) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDim,
                        modifier = Modifier.clickable { selectedCategory = null },
                    )
                    Text(
                        text = "  >  ",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDim,
                    )
                    Text(
                        text = selectedCategory!!.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                    )
                }
            }
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.Close, contentDescription = "Close Settings", tint = TextDim)
            }
        }

        if (selectedCategory == null) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search settings", color = TextDim) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextDim) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextDim)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentColor,
                    unfocusedBorderColor = Hairline,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val q = searchQuery.trim().lowercase()
                SettingsGroup.entries.forEach { group ->
                    val itemsInGroup = SettingsCategory.entries.filter {
                        it.group == group && (q.isEmpty() || it.title.lowercase().contains(q) || group.title.lowercase().contains(q))
                    }
                    if (itemsInGroup.isNotEmpty()) {
                        item(key = "header_${group.name}") {
                            Text(
                                text = group.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = TextDim,
                                modifier = Modifier.padding(top = 12.dp, bottom = 6.dp, start = 4.dp),
                            )
                        }
                        items(itemsInGroup, key = { it.name }) { cat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceCard.copy(alpha = 0.6f))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = TextDim,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (selectedCategory!!) {
                    SettingsCategory.Playback -> {
                        SettingsCardGroup(title = "Playback") {
                            SettingsToggleRow(
                                title = "Gapless playback",
                                subtitle = "Chain consecutive songs without a silent gap",
                                checked = gapless,
                                onCheckedChange = {
                                    gapless = it
                                    prefs.edit().putBoolean("set_gapless", it).apply()
                                    pushCoreSettings()
                                },
                            )
                            HorizontalDivider(color = Hairline)
                            SettingsToggleRow(
                                title = "Skip trailing silence",
                                subtitle = "End a track as soon as it goes silent",
                                checked = skipSilence,
                                onCheckedChange = {
                                    skipSilence = it
                                    prefs.edit().putBoolean("set_skip_silence", it).apply()
                                    pushCoreSettings()
                                },
                            )
                            HorizontalDivider(color = Hairline)
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (crossfadeSecs == 0) "Crossfade (Off)" else "Crossfade (${crossfadeSecs}s)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Blend the end of one song into the start of the next",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextDim,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Slider(
                                    value = crossfadeSecs.toFloat(),
                                    onValueChange = {
                                        crossfadeSecs = it.toInt().coerceIn(0, 12)
                                        prefs.edit().putInt("set_crossfade_secs", crossfadeSecs).apply()
                                        pushCoreSettings()
                                    },
                                    valueRange = 0f..12f,
                                    steps = 11,
                                    colors = SliderDefaults.colors(
                                        thumbColor = AccentColor,
                                        activeTrackColor = AccentColor,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.16f),
                                    ),
                                )
                            }
                            HorizontalDivider(color = Hairline)
                            SettingsToggleRow(
                                title = "Auto-play next track",
                                subtitle = "Automatically play the next song when current track ends",
                                checked = autoPlayNext,
                                onCheckedChange = {
                                    autoPlayNext = it
                                    prefs.edit().putBoolean("set_auto_play", it).apply()
                                },
                            )
                        }
                    }
                    SettingsCategory.Sound -> {
                        SettingsCardGroup(title = "Audio Output") {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Playback Volume (${(volume * 100).toInt()}%)", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                PlayerSlider(
                                    value = volume,
                                    onValueChange = onVolumeChange,
                                    activeColor = AccentColor,
                                    inactiveColor = Color.White.copy(alpha = 0.16f),
                                    thumbColor = AccentColor,
                                )
                            }
                            HorizontalDivider(color = Hairline)
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Volume normalization", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Text("Match loudness across tracks (Desktop LUFS presets)", style = MaterialTheme.typography.bodySmall, color = TextDim)
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf("Off", "Quiet", "Normal", "Loud")) { lvl ->
                                        FilterChip(
                                            selected = normalizeLevel == lvl,
                                            onClick = {
                                                normalizeLevel = lvl
                                                prefs.edit().putString("set_normalize_level", lvl).apply()
                                                pushCoreSettings()
                                            },
                                            label = { Text(lvl) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AccentColor,
                                                selectedLabelColor = Color.White,
                                                containerColor = SurfaceGlass,
                                                labelColor = TextDim,
                                            ),
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = Hairline)
                            SettingsToggleRow(
                                title = "Logarithmic volume curve",
                                subtitle = "Follow human loudness perception instead of linear gain",
                                checked = logVolume,
                                onCheckedChange = {
                                    logVolume = it
                                    prefs.edit().putBoolean("set_log_volume", it).apply()
                                    pushCoreSettings()
                                },
                            )
                            HorizontalDivider(color = Hairline)
                            SettingsToggleRow(
                                title = "Fade on pause / resume",
                                subtitle = "Smoothly fade audio in and out instead of cutting abruptly",
                                checked = pauseFade,
                                onCheckedChange = {
                                    pauseFade = it
                                    prefs.edit().putBoolean("set_pause_fade", it).apply()
                                    pushCoreSettings()
                                },
                            )
                        }
                    }
                    SettingsCategory.Equalizer -> {
                        SettingsCardGroup(title = "10-Band Graphic Equalizer") {
                            SettingsToggleRow(
                                title = "Enable Equalizer",
                                subtitle = "Apply desktop 10-band biquad EQ curves in real time",
                                checked = eqEnabled,
                                onCheckedChange = {
                                    eqEnabled = it
                                    prefs.edit().putBoolean("set_eq_enabled", it).apply()
                                    pushCoreSettings()
                                },
                            )
                            HorizontalDivider(color = Hairline)
                            val presets = listOf(
                                "Flat", "Bass boost", "Treble boost", "Vocal", "Rock",
                                "Pop", "Electronic", "Acoustic", "Classical", "Late night",
                            )
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Preset", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(presets) { preset ->
                                        FilterChip(
                                            selected = eqPreset == preset,
                                            onClick = {
                                                eqPreset = preset
                                                if (!eqEnabled && preset != "Flat") {
                                                    eqEnabled = true
                                                    prefs.edit().putBoolean("set_eq_enabled", true).apply()
                                                }
                                                prefs.edit().putString("set_eq_preset", preset).apply()
                                                pushCoreSettings()
                                            },
                                            label = { Text(preset) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AccentColor,
                                                selectedLabelColor = Color.White,
                                                containerColor = SurfaceGlass,
                                                labelColor = TextDim,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    SettingsCategory.Lyrics -> {
                        SettingsCardGroup(title = "Gaya Lirik (Lyrics Style)") {
                            LyricStylePreset.entries.forEachIndexed { idx, style ->
                                if (idx > 0) HorizontalDivider(color = Hairline)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectLyricStyle(style.id) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = style.author,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextDim,
                                        )
                                    }
                                    if (lyricStyleId == style.id) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Aktif",
                                            tint = AccentColor,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                        SettingsCardGroup(title = "Lyrics") {
                            SettingsToggleRow(
                                title = "Auto-scroll lyrics",
                                subtitle = "Keep the active lyric line centered during playback",
                                checked = lyricAutoScroll,
                                onCheckedChange = {
                                    lyricAutoScroll = it
                                    prefs.edit().putBoolean("set_lyric_scroll", it).apply()
                                },
                            )
                            HorizontalDivider(color = Hairline)
                            SettingsInfoRow(
                                title = "Providers",
                                subtitle = "Better Lyrics API: LRCLIB, Unison, NetEase & YouTube Music",
                            )
                        }
                    }
                    SettingsCategory.MusicVideos -> {
                        SettingsCardGroup(title = "Music Videos") {
                            SettingsToggleRow(
                                title = "Audio-only mode",
                                subtitle = "Stream audio only to save mobile data and battery",
                                checked = audioOnlyMode,
                                onCheckedChange = {
                                    audioOnlyMode = it
                                    prefs.edit().putBoolean("set_audio_only", it).apply()
                                },
                            )
                        }
                    }
                    SettingsCategory.ContentRatings -> {
                        SettingsCardGroup(title = "Content & Ratings") {
                            SettingsToggleRow(
                                title = "Filter explicit content",
                                subtitle = "Hide tracks marked as explicit when browsing",
                                checked = explicitFilter,
                                onCheckedChange = {
                                    explicitFilter = it
                                    prefs.edit().putBoolean("set_explicit_filter", it).apply()
                                },
                            )
                        }
                    }
                    SettingsCategory.Themes -> {
                        SettingsCardGroup(title = "Tema Now Playing & Lirik") {
                            NowPlayingTheme.entries.forEachIndexed { idx, theme ->
                                if (idx > 0) HorizontalDivider(color = Hairline)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectNpTheme(theme.id) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        Text(
                                            text = theme.label,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = theme.desc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextDim,
                                        )
                                    }
                                    if (npThemeId == theme.id) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Aktif",
                                            tint = AccentColor,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    SettingsCategory.Appearance -> {
                        SettingsCardGroup(title = "Appearance") {
                            SettingsInfoRow(
                                title = "Accent color",
                                subtitle = "Crimson Accent (#FF2E54)",
                            )
                        }
                    }
                    SettingsCategory.MiniPlayer -> {
                        SettingsCardGroup(title = "Mini Player") {
                            SettingsToggleRow(
                                title = "Show floating mini player",
                                subtitle = "Display compact playback controls above navigation bar",
                                checked = showMiniPlayer,
                                onCheckedChange = {
                                    showMiniPlayer = it
                                    prefs.edit().putBoolean("set_mini_player", it).apply()
                                },
                            )
                        }
                    }
                    SettingsCategory.AppIcon -> {
                        SettingsCardGroup(title = "App Icon") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Image(
                                    painter = painterResource(id = R.mipmap.ic_launcher),
                                    contentDescription = "ndhvplay icon",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text("ndhvplay Default", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text("Active icon", style = MaterialTheme.typography.bodySmall, color = TextDim)
                                }
                            }
                        }
                    }
                    SettingsCategory.Account -> {
                        SettingsCardGroup(title = "Akun ndhvplay") {
                            if (authUser != null) {
                                SettingsInfoRow(
                                    title = authUser.name.ifEmpty { "Pengguna" },
                                    subtitle = authUser.email,
                                )
                                HorizontalDivider(color = Hairline)
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(onClick = onSignOut) {
                                        Text("Keluar Akun", color = AccentColor)
                                    }
                                    Button(onClick = onReloadHome) {
                                        Text("Reload Home Feed")
                                    }
                                }
                            } else {
                                SettingsInfoRow(
                                    title = "Mode Tamu ($songsPlayedCount / 10 lagu gratis)",
                                    subtitle = "Masuk atau daftar akun agar terhubung ke sistem admin dan tanpa batas pemutaran.",
                                )
                                HorizontalDivider(color = Hairline)
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(onClick = onOpenAuth) {
                                        Text("Masuk / Daftar")
                                    }
                                    OutlinedButton(onClick = onReloadHome) {
                                        Text("Reload Feed", color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                    SettingsCategory.Connections, SettingsCategory.Discord -> {
                        SettingsCardGroup(title = selectedCategory!!.title) {
                            SettingsInfoRow(
                                title = "Desktop integration",
                                subtitle = "Discord Rich Presence and external connections are available on the desktop client.",
                            )
                        }
                    }
                    SettingsCategory.General -> {
                        SettingsCardGroup(title = "General") {
                            SettingsInfoRow(title = "Language", subtitle = language)
                            HorizontalDivider(color = Hairline)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Search history", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text("Clear saved search queries", style = MaterialTheme.typography.bodySmall, color = TextDim)
                                }
                                OutlinedButton(
                                    onClick = {
                                        prefs.edit().remove("search_history").apply()
                                    },
                                ) {
                                    Text("Clear")
                                }
                            }
                        }
                    }
                    SettingsCategory.Downloads -> {
                        SettingsCardGroup(title = "Downloads") {
                            SettingsInfoRow(
                                title = "Streaming cache",
                                subtitle = "Audio is streamed directly with native range buffering.",
                            )
                        }
                    }
                    SettingsCategory.KeyboardShortcuts -> {
                        SettingsCardGroup(title = "Keyboard Shortcuts") {
                            SettingsInfoRow(
                                title = "Mobile touch controls",
                                subtitle = "Use swipe down on Now Playing or system media controls in the notification shade.",
                            )
                        }
                    }
                    SettingsCategory.Advanced -> {
                        SettingsCardGroup(title = "Advanced") {
                            SettingsInfoRow(
                                title = "Native Core",
                                subtitle = "libndhvplay.so (Rust arm64-v8a headless engine)",
                            )
                            lastError?.let { err ->
                                HorizontalDivider(color = Hairline)
                                SettingsInfoRow(
                                    title = "Last Error",
                                    subtitle = err,
                                )
                            }
                        }
                    }
                    SettingsCategory.About -> {
                        // Updates Card (matches Image 1)
                        SettingsCardGroup(title = "Updates") {
                            SettingsToggleRow(
                                title = "Automatic updates",
                                subtitle = "Download new versions in the background and install them when available.",
                                checked = autoUpdates,
                                onCheckedChange = {
                                    autoUpdates = it
                                    prefs.edit().putBoolean("set_auto_updates", it).apply()
                                },
                            )
                            HorizontalDivider(color = Hairline)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Update channel", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text(
                                        "Stable releases are ready for everyday listening. Nightly builds are experimental.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextDim,
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        updateChannel = if (updateChannel == "Stable") "Nightly" else "Stable"
                                        prefs.edit().putString("set_update_channel", updateChannel).apply()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(updateChannel, color = TextPrimary)
                                }
                            }
                            HorizontalDivider(color = Hairline)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Status", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text(updateStatusMsg, style = MaterialTheme.typography.bodySmall, color = TextDim)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(
                                    onClick = { updateStatusMsg = "You're on the latest version ($appVersion)." },
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text("Check now", color = TextPrimary)
                                }
                            }
                            HorizontalDivider(color = Hairline)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { whatsNewExpanded = !whatsNewExpanded }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (whatsNewExpanded) Icons.Rounded.KeyboardArrowUp else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "What's new in $appVersion",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = TextPrimary,
                                )
                            }
                            if (whatsNewExpanded) {
                                Text(
                                    text = "• Per-word karaoke lyrics animation\n• Explore tab with trending & new releases\n• Background playback notification with ndhvplay icon\n• Categorized desktop-style Settings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextDim,
                                    modifier = Modifier.padding(start = 40.dp, end = 14.dp, bottom = 14.dp),
                                )
                            }
                        }

                        // App Credits & Info Card (matches Image 1 & 2)
                        SettingsCardGroup(title = null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ndhvplay $appVersion", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                                    Text("A fast, native YouTube Music client.", style = MaterialTheme.typography.bodySmall, color = TextDim)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString("ndhvplay $appVersion (Android arm64-v8a)"))
                                        copiedNotice = true
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp), tint = TextPrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (copiedNotice) "Copied" else "Copy", color = TextPrimary)
                                }
                            }
                            HorizontalDivider(color = Hairline)
                            SettingsInfoRow(
                                title = "Lyrics",
                                subtitle = "Better Lyrics API: LRCLIB, QQ, KuGou and Better Lyrics TTML",
                            )
                            HorizontalDivider(color = Hairline)
                            SettingsInfoRow(
                                title = "Themes",
                                subtitle = "Obsidian Dark adaptive mobile UI",
                            )
                            HorizontalDivider(color = Hairline)
                            SettingsInfoRow(
                                title = "Background",
                                subtitle = "Android MediaSession Foreground Service • Native Rust Core",
                            )
                            HorizontalDivider(color = Hairline)
                            SettingsInfoRow(
                                title = "Fonts and icons",
                                subtitle = "Material 3 • Material Symbols Rounded",
                            )
                        }

                        // Bottom ndhvplay logo & creator credit (matches Image 2 + user request)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painter = painterResource(id = R.mipmap.ic_launcher),
                                contentDescription = "ndhvplay logo",
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ndhvplay",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://nadhivadam.my.id/"))
                                        context.startActivity(intent)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Dibuat oleh Nadhiv Adam",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textDecoration = TextDecoration.Underline,
                                    ),
                                    color = AccentColor,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = "Open link",
                                    tint = AccentColor,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCardGroup(
    title: String?,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceCard)
                .border(1.dp, Hairline, RoundedCornerShape(12.dp)),
            content = content,
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextDim)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentColor,
                uncheckedThumbColor = TextDim,
                uncheckedTrackColor = SurfaceGlass,
            ),
        )
    }
}

@Composable
private fun AuthGateDialog(
    mandatory: Boolean,
    songsPlayedCount: Int,
    onSignIn: suspend (String, String) -> String?,
    onSignUp: suspend (String, String, String) -> String?,
    onOAuth: suspend (String) -> Unit,
    onAuthenticated: (AuthUserUi) -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var isRegister by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val submit: () -> Unit = {
        if (!busy) {
            errorMsg = null
            busy = true
            scope.launch {
                val raw = if (isRegister) {
                    onSignUp(name.trim(), email.trim(), password)
                } else {
                    onSignIn(email.trim(), password)
                }
                busy = false
                if (raw.isNullOrEmpty()) {
                    errorMsg = "Gagal menghubungi server autentikasi."
                } else {
                    runCatching {
                        val obj = JSONObject(raw)
                        if (obj.optBoolean("ok", false)) {
                            val u = obj.getJSONObject("user")
                            onAuthenticated(
                                AuthUserUi(
                                    id = u.optString("id"),
                                    name = u.optString("name"),
                                    email = u.optString("email"),
                                ),
                            )
                        } else {
                            errorMsg = obj.optString("error", "Autentikasi gagal.")
                        }
                    }.onFailure {
                        errorMsg = "Respons server tidak valid."
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!mandatory && !busy) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !mandatory && !busy,
            dismissOnClickOutside = !mandatory && !busy,
        ),
    ) {
        val scrollState = rememberScrollState()
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF14131A),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .border(1.dp, Hairline, RoundedCornerShape(24.dp))
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Brand logo
                Image(
                    painter = painterResource(id = R.mipmap.ic_launcher),
                    contentDescription = "ndhvplay logo",
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isRegister) "Buat Akun ndhvplay" else "Masuk ke ndhvplay",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (mandatory) {
                        "Anda telah memutar $songsPlayedCount lagu gratis. Daftar atau masuk untuk melanjutkan pemutaran."
                    } else {
                        "Masuk atau buat akun agar sesi Anda tersinkronisasi dengan sistem Admin."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDim,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Segmented pill switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, Hairline, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                ) {
                    listOf(true to "Daftar", false to "Masuk").forEach { (regTab, label) ->
                        val selected = isRegister == regTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) AccentColor else Color.Transparent)
                                .clickable(enabled = !busy) {
                                    isRegister = regTab
                                    errorMsg = null
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) Color.White else TextDim,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentColor,
                    unfocusedBorderColor = Hairline,
                    focusedContainerColor = SurfaceGlass,
                    unfocusedContainerColor = SurfaceGlass,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = AccentColor,
                    unfocusedLabelColor = TextDim,
                    cursorColor = AccentColor,
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isRegister) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nama Lengkap") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = TextDim) },
                            singleLine = true,
                            enabled = !busy,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = TextDim) },
                        singleLine = true,
                        enabled = !busy,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (isRegister) "Kata Sandi (min. 8 karakter)" else "Kata Sandi") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextDim) },
                        singleLine = true,
                        enabled = !busy,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextDim,
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                errorMsg?.let { err ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentColor.copy(alpha = 0.14f))
                            .border(1.dp, AccentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = AccentColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(err, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = submit,
                    enabled = !busy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentColor,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = if (isRegister) "Buat Akun" else "Masuk",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Hairline)
                    Text(
                        text = "  atau masuk dengan  ",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDim,
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Hairline)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { scope.launch { onOAuth("google") } },
                        enabled = !busy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(44.dp),
                    ) {
                        Text("Google", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { scope.launch { onOAuth("facebook") } },
                        enabled = !busy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(44.dp),
                    ) {
                        Text("Facebook", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (!mandatory) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = onDismiss, enabled = !busy) {
                        Text("Nanti saja", color = TextDim)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsInfoRow(
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}

@Composable
private fun TrackRow(
    track: TrackItem,
    onClick: () -> Unit,
    onAddToPlaylist: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceGlass.copy(alpha = 0.65f))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrackThumbnail(
            url = track.thumbUrl,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(5.dp)),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (track.artist.isNotEmpty()) {
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        track.durationSec?.let { sec ->
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatMs(sec * 1000L),
                style = MaterialTheme.typography.labelMedium,
                color = TextDim,
            )
        }
        onAddToPlaylist?.let { add ->
            IconButton(onClick = add, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Add to playlist", tint = TextDim)
            }
        }
        onRemove?.let { rem ->
            IconButton(onClick = rem, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = TextDim)
            }
        }
    }
}

@Composable
private fun FloatingPlayerBar(
    track: TrackItem,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long?,
    statusText: String,
    onClick: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceGlass.copy(alpha = 0.97f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .border(1.dp, Hairline, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TrackThumbnail(
                    url = track.thumbUrl,
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)),
                )
                Spacer(modifier = Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = statusText.ifEmpty { track.artist.ifEmpty { "ndhvplay" } },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AccentColor)
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = TextDim,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            val progress = durationMs?.takeIf { it > 0 }?.let { (positionMs.toFloat() / it).coerceIn(0f, 1f) } ?: 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = AccentColor,
                trackColor = Color.White.copy(alpha = 0.08f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    activeColor: Color = TextPrimary,
    inactiveColor: Color = Color.White.copy(alpha = 0.22f),
    thumbColor: Color = TextPrimary,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colors = SliderDefaults.colors(
        thumbColor = thumbColor,
        activeTrackColor = activeColor,
        inactiveTrackColor = inactiveColor,
    )
    Slider(
        value = value.coerceIn(0f, 1f),
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        interactionSource = interactionSource,
        modifier = modifier.height(28.dp),
        colors = colors,
        thumb = {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(thumbColor, CircleShape),
            )
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = colors,
                enabled = true,
                drawStopIndicator = {},
                thumbTrackGapSize = 0.dp,
                trackInsideCornerSize = 0.dp,
                modifier = Modifier.height(4.dp),
            )
        },
    )
}

@Composable
private fun MutedVideoPlayer(
    url: String,
    userAgent: String,
    thumbUrl: String?,
    isPlaying: Boolean,
    positionMs: Long,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var prepared by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var videoRendering by remember { mutableStateOf(false) }
    var lastSeekWallMs by remember { mutableLongStateOf(0L) }
    var prevAudioPosMs by remember { mutableLongStateOf(-1L) }
    val latestPosMs by rememberUpdatedState(positionMs)
    val latestIsPlaying by rememberUpdatedState(isPlaying)

    DisposableEffect(url) {
        prepared = false
        isBuffering = true
        videoRendering = false
        lastSeekWallMs = 0L
        prevAudioPosMs = -1L
        val mp = MediaPlayer()
        mediaPlayer = mp
        onDispose {
            prepared = false
            videoRendering = false
            mediaPlayer = null
            runCatching { mp.release() }
        }
    }

    LaunchedEffect(prepared, isPlaying) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (!prepared) return@LaunchedEffect
        runCatching {
            if (isPlaying && !mp.isPlaying) mp.start()
            if (!isPlaying && mp.isPlaying) mp.pause()
        }
    }

    LaunchedEffect(prepared, isBuffering, positionMs) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (!prepared) return@LaunchedEffect
        val userJumped = prevAudioPosMs >= 0L && kotlin.math.abs(positionMs - prevAudioPosMs) > 2500L
        prevAudioPosMs = positionMs
        if (isBuffering && !userJumped) return@LaunchedEffect
        val now = System.currentTimeMillis()
        runCatching {
            val diff = kotlin.math.abs(mp.currentPosition.toLong() - positionMs)
            if (userJumped || (diff > 6000L && now - lastSeekWallMs > 12000L)) {
                lastSeekWallMs = now
                val target = positionMs
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    mp.seekTo(target, MediaPlayer.SEEK_PREVIOUS_SYNC)
                } else {
                    mp.seekTo(target.toInt())
                }
            }
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                TextureView(ctx).apply {
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                            val mp = mediaPlayer ?: return
                            runCatching {
                                mp.reset()
                                val headers = if (userAgent.isNotEmpty()) mapOf("User-Agent" to userAgent) else emptyMap()
                                mp.setDataSource(context, Uri.parse(url), headers)
                                mp.setSurface(Surface(st))
                                mp.setVolume(0f, 0f)
                                mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                                mp.setOnInfoListener { _, what, _ ->
                                    when (what) {
                                        MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> {
                                            videoRendering = true
                                            isBuffering = false
                                        }
                                        MediaPlayer.MEDIA_INFO_BUFFERING_START -> isBuffering = true
                                        MediaPlayer.MEDIA_INFO_BUFFERING_END -> isBuffering = false
                                    }
                                    false
                                }
                                mp.setOnPreparedListener { readyMp ->
                                    prepared = true
                                    isBuffering = false
                                    readyMp.setVolume(0f, 0f)
                                    val target = latestPosMs
                                    if (target > 2000L) {
                                        lastSeekWallMs = System.currentTimeMillis()
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            readyMp.seekTo(target, MediaPlayer.SEEK_PREVIOUS_SYNC)
                                        } else {
                                            readyMp.seekTo(target.toInt())
                                        }
                                    }
                                    if (latestIsPlaying) readyMp.start()
                                }
                                mp.prepareAsync()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {}
                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean = true
                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) {
                            if (!videoRendering) {
                                videoRendering = true
                                isBuffering = false
                            }
                        }
                    }
                }
            },
        )
        if (!videoRendering && thumbUrl != null) {
            TrackThumbnail(
                url = thumbUrl,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun NowPlayingScreen(
    track: TrackItem,
    npThemeId: String,
    onSelectNpTheme: (String) -> Unit,
    lyricStyleId: String,
    onSelectLyricStyle: (String) -> Unit,
    lyricSources: List<LyricSourceUi>,
    selectedLyricIdx: Int,
    onSelectLyricSource: (Int) -> Unit,
    translatedLyrics: List<String?>,
    translateTarget: String?,
    isTranslating: Boolean,
    onToggleTranslate: (String?) -> Unit,
    videoStream: VideoStreamUi?,
    isVideoLoading: Boolean,
    onRequestVideo: () -> Unit,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long?,
    volume: Float,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    statusText: String,
    onCollapse: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    onSeek: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    var showLyrics by remember { mutableStateOf(false) }
    var showVideo by remember(track.id) { mutableStateOf(false) }
    var showThemeStrip by remember { mutableStateOf(false) }
    val activeNpTheme = remember(npThemeId) {
        NowPlayingTheme.entries.firstOrNull { it.id == npThemeId } ?: NowPlayingTheme.Default
    }
    val activeLyricStyle = remember(lyricStyleId) {
        LyricStylePreset.entries.firstOrNull { it.id == lyricStyleId } ?: LyricStylePreset.Classic
    }
    var isSeeking by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableFloatStateOf(0f) }

    val context = LocalContext.current
    var targetThemeColor by remember { mutableStateOf(Color(0xFF281A24)) }
    var targetVibrantColor by remember { mutableStateOf(AccentColor) }
    LaunchedEffect(track.thumbUrl) {
        val url = track.thumbUrl
        if (url.isNullOrEmpty()) {
            targetThemeColor = Color(0xFF281A24)
            targetVibrantColor = AccentColor
        } else {
            val extractedPair = withContext(Dispatchers.IO) {
                runCatching {
                    val req = ImageRequest.Builder(context)
                        .data(url)
                        .allowHardware(false)
                        .size(48)
                        .build()
                    val res = ImageLoader(context).execute(req)
                    val bmp = ((res as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap ?: return@runCatching null
                    var rSum = 0L
                    var gSum = 0L
                    var bSum = 0L
                    var count = 0L
                    val step = 2
                    for (y in 0 until bmp.height step step) {
                        for (x in 0 until bmp.width step step) {
                            val px = bmp.getPixel(x, y)
                            val r = android.graphics.Color.red(px)
                            val g = android.graphics.Color.green(px)
                            val b = android.graphics.Color.blue(px)
                            // Skip near-black and near-white pixels when possible
                            val maxC = maxOf(r, g, b)
                            val minC = minOf(r, g, b)
                            if (maxC > 25 && minC < 235) {
                                rSum += r
                                gSum += g
                                bSum += b
                                count++
                            }
                        }
                    }
                    if (count == 0L) return@runCatching null
                    val avgColor = android.graphics.Color.rgb(
                        (rSum / count).toInt(),
                        (gSum / count).toInt(),
                        (bSum / count).toInt(),
                    )
                    val hsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(avgColor, hsv)
                    val bgHsv = hsv.copyOf()
                    bgHsv[1] = bgHsv[1].coerceIn(0.25f, 0.70f)
                    bgHsv[2] = bgHsv[2].coerceIn(0.16f, 0.28f)
                    val vibHsv = hsv.copyOf()
                    vibHsv[1] = vibHsv[1].coerceIn(0.55f, 0.92f)
                    vibHsv[2] = vibHsv[2].coerceIn(0.75f, 0.95f)
                    Color(android.graphics.Color.HSVToColor(bgHsv)) to Color(android.graphics.Color.HSVToColor(vibHsv))
                }.getOrNull()
            }
            targetThemeColor = extractedPair?.first ?: Color(0xFF281A24)
            targetVibrantColor = extractedPair?.second ?: AccentColor
        }
    }
    val themeTopColor by animateColorAsState(
        targetValue = targetThemeColor,
        animationSpec = tween(durationMillis = 500),
        label = "nowPlayingThemeColor",
    )
    val dynamicVibrant by animateColorAsState(
        targetValue = targetVibrantColor,
        animationSpec = tween(durationMillis = 500),
        label = "nowPlayingVibrantColor",
    )

    val themeBgBrush = when (activeNpTheme) {
        NowPlayingTheme.Burn -> Brush.verticalGradient(
            colors = listOf(Color(0xFF3E1409), Color(0xFF1A0A07), BgObsidian),
        )
        NowPlayingTheme.Spotlight -> Brush.verticalGradient(
            colors = listOf(Color(0xFF0A0A10), Color(0xFF07070B)),
        )
        NowPlayingTheme.AppleMusic, NowPlayingTheme.AppleMusicRefine -> Brush.verticalGradient(
            colors = listOf(themeTopColor, themeTopColor.copy(alpha = 0.65f), Color(0xFF100E14)),
        )
        NowPlayingTheme.Material3 -> Brush.verticalGradient(
            colors = listOf(themeTopColor.copy(alpha = 0.92f), dynamicVibrant.copy(alpha = 0.14f), BgObsidian),
        )
        else -> Brush.verticalGradient(
            colors = listOf(themeTopColor, BgObsidian),
        )
    }
    val themeAccentColor = when (activeNpTheme) {
        NowPlayingTheme.Burn -> Color(0xFFFF6B2B)
        NowPlayingTheme.ColorfulVocals, NowPlayingTheme.Material3 -> dynamicVibrant
        NowPlayingTheme.AppleMusic, NowPlayingTheme.AppleMusicRefine -> Color.White
        else -> AccentColor
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .background(themeBgBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        if (activeNpTheme == NowPlayingTheme.ReCover) {
            TrackThumbnail(
                url = highResThumbUrl(track.thumbUrl),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(42.dp),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f)),
            )
        } else if (activeNpTheme == NowPlayingTheme.Spotlight) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                dynamicVibrant.copy(alpha = 0.24f),
                                themeTopColor.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                            radius = 750f,
                        ),
                    ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse", tint = TextPrimary)
                }
                Text(
                    text = statusText.ifEmpty { "Now Playing" },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            showVideo = !showVideo
                            if (showVideo && videoStream == null && !isVideoLoading) {
                                onRequestVideo()
                            }
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = "Video",
                            tint = if (showVideo) AccentColor else TextDim,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onAddToPlaylist,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Rounded.PlaylistAdd,
                            contentDescription = "Add to playlist",
                            tint = TextDim,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = { showLyrics = !showLyrics },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = "Lyrics",
                            tint = if (showLyrics) AccentColor else TextDim,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = { showThemeStrip = !showThemeStrip },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Palette,
                            contentDescription = "Tema",
                            tint = if (showThemeStrip || activeNpTheme != NowPlayingTheme.Default) themeAccentColor else TextDim,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = when (translateTarget) {
                                null -> {
                                    val currentLines = lyricSources.getOrNull(selectedLyricIdx)?.lines ?: emptyList()
                                    val sample = currentLines.take(24).joinToString(" ") { it.text.lowercase() }
                                    val idRegex = Regex("\\b(yang|aku|kamu|kau|dan|tidak|tak|ini|itu|ku|mu|nya|kita|kami|dia|untuk|dengan|dalam|dari|hati|cinta|rasa|bisa|jadi|akan|sudah|selalu|pernah|jangan|bukan|hanya|karena|karna|kalau|jika|saat|waktu|malam|hari|rindu|luka|semua|pergi|kembali|berdua|sendiri|menunggu|hilang|jatuh)\\b")
                                    val enRegex = Regex("\\b(the|you|and|i|to|in|is|it|my|me|of|for|that|this|with|on|your|we|are|was|be|not|but|have|all|when|just|like|know|love|time|never|don't|can't|i'm|you're)\\b")
                                    val idHits = idRegex.findAll(sample).count()
                                    val enHits = enRegex.findAll(sample).count()
                                    if (idHits > enHits) "en" else "id"
                                }
                                else -> null
                            }
                            if (next != null) showLyrics = true
                            onToggleTranslate(next)
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Translate,
                            contentDescription = "Terjemahkan lirik",
                            tint = if (translateTarget != null || isTranslating) Color(0xFF3EA6FF) else TextDim,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showThemeStrip) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp)) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(NowPlayingTheme.entries.size) { idx ->
                            val theme = NowPlayingTheme.entries[idx]
                            val isSelected = theme == activeNpTheme
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectNpTheme(theme.id) },
                                label = { Text(theme.label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (themeAccentColor == Color.White) Color.White else themeAccentColor,
                                    selectedLabelColor = if (themeAccentColor == Color.White) Color.Black else Color.White,
                                    containerColor = SurfaceCard.copy(alpha = 0.78f),
                                    labelColor = TextDim,
                                ),
                            )
                        }
                    }
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(LyricStylePreset.entries.size) { idx ->
                            val style = LyricStylePreset.entries[idx]
                            val isSelected = style == activeLyricStyle
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectLyricStyle(style.id) },
                                label = { Text("Lirik: ${style.label}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentColor,
                                    selectedLabelColor = Color.White,
                                    containerColor = SurfaceGlass.copy(alpha = 0.85f),
                                    labelColor = TextDim,
                                ),
                            )
                        }
                    }
                }
            }

            if (showVideo) {
                Box(
                    modifier = if (showLyrics) {
                        Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                            .padding(top = 6.dp, bottom = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    if (videoStream != null) {
                        val ratio = if (videoStream.width > 0 && videoStream.height > 0) {
                            (videoStream.width.toFloat() / videoStream.height.toFloat()).coerceIn(0.6f, 2.2f)
                        } else {
                            16f / 9f
                        }
                        MutedVideoPlayer(
                            url = videoStream.url,
                            userAgent = videoStream.userAgent,
                            thumbUrl = highResThumbUrl(track.thumbUrl),
                            isPlaying = isPlaying,
                            positionMs = positionMs,
                            modifier = if (showLyrics) {
                                Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.Black)
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(ratio)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black)
                            },
                        )
                    } else {
                        Box(
                            modifier = if (showLyrics) Modifier.fillMaxSize() else Modifier,
                            contentAlignment = Alignment.Center,
                        ) {
                            TrackThumbnail(
                                url = highResThumbUrl(track.thumbUrl),
                                contentScale = if (track.thumbUrl?.contains("ytimg.com") == true) ContentScale.Fit else ContentScale.Crop,
                                modifier = if (showLyrics) {
                                    Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(14.dp))
                                } else {
                                    Modifier
                                        .sizeIn(maxWidth = 360.dp, maxHeight = 360.dp)
                                        .fillMaxWidth(0.92f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                },
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                if (isVideoLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AccentColor, strokeWidth = 2.5.dp)
                                } else {
                                    Text("Video tidak tersedia untuk lagu ini", color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            if (showLyrics) {
                var smoothPosMs by remember { mutableLongStateOf(positionMs) }
                LaunchedEffect(positionMs, isPlaying, showLyrics) {
                    smoothPosMs = positionMs
                    if (isPlaying && showLyrics) {
                        val anchorPos = positionMs
                        val anchorWall = android.os.SystemClock.elapsedRealtime()
                        while (true) {
                            delay(16L)
                            smoothPosMs = anchorPos + (android.os.SystemClock.elapsedRealtime() - anchorWall)
                        }
                    }
                }
                val lyricPosMs = (smoothPosMs - 120L).coerceAtLeast(0L)
                val activeSource = lyricSources.getOrNull(selectedLyricIdx)
                val lines = activeSource?.lines ?: emptyList()
                val synced = activeSource?.synced == true
                val activeIdx = if (synced) lines.indexOfLast { it.startMs <= lyricPosMs } else -1
                val listState = rememberLazyListState()
                LaunchedEffect(activeIdx, selectedLyricIdx) {
                    if (activeIdx >= 0) {
                        listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
                    }
                }
                if (lyricSources.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(lyricSources.size) { idx ->
                            val src = lyricSources[idx]
                            val sameKindCount = lyricSources.count {
                                it.wordSynced == src.wordSynced && it.synced == src.synced
                            }
                            val kindIndex = lyricSources.take(idx + 1).count {
                                it.wordSynced == src.wordSynced && it.synced == src.synced
                            }
                            val baseLabel = when {
                                src.wordSynced -> "Karaoke Per Kata"
                                src.synced -> "Per Baris"
                                else -> "Teks Polos"
                            }
                            val label = if (sameKindCount > 1) "$baseLabel #$kindIndex" else baseLabel
                            FilterChip(
                                selected = idx == selectedLyricIdx,
                                onClick = { onSelectLyricSource(idx) },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentColor,
                                    selectedLabelColor = Color.White,
                                    containerColor = SurfaceCard,
                                    labelColor = TextDim,
                                ),
                            )
                        }
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (lines.isEmpty()) {
                        item {
                            Text("No lyrics available for this track.", color = TextDim)
                        }
                    } else {
                        items(lines.size) { idx ->
                            val line = lines[idx]
                            val isActive = synced && idx == activeIdx
                            val targetAlpha = when {
                                !synced -> 0.9f
                                isActive -> 1.0f
                                activeNpTheme == NowPlayingTheme.AppleMusic || activeNpTheme == NowPlayingTheme.AppleMusicRefine -> 0.34f
                                else -> 0.42f
                            }
                            val targetScale = when {
                                isActive && activeNpTheme == NowPlayingTheme.Expressive -> 1.09f
                                isActive -> 1.04f
                                else -> 0.96f
                            }
                            val animAlpha by animateFloatAsState(
                                targetValue = targetAlpha,
                                animationSpec = tween(durationMillis = 195),
                                label = "lyricAlpha",
                            )
                            val animScale by animateFloatAsState(
                                targetValue = targetScale,
                                animationSpec = tween(durationMillis = 220),
                                label = "lyricScale",
                            )
                            val effectiveAlpha = when {
                                !synced -> 0.9f
                                isActive -> 1.0f
                                activeLyricStyle == LyricStylePreset.OpacityKaraoke -> 0.20f
                                activeLyricStyle == LyricStylePreset.AppleMusic -> 0.26f
                                else -> animAlpha
                            }
                            val animColor by animateColorAsState(
                                targetValue = when {
                                    isActive && activeLyricStyle == LyricStylePreset.Burn -> Color(0xFFFF7A3D)
                                    isActive && activeLyricStyle == LyricStylePreset.AppleMusic -> Color.White
                                    isActive || !synced -> TextPrimary
                                    else -> TextDim
                                },
                                animationSpec = tween(durationMillis = 195),
                                label = "lyricColor",
                            )
                            val singingColor = when (activeLyricStyle) {
                                LyricStylePreset.Burn -> Color(0xFFFF6B2B)
                                LyricStylePreset.AppleMusic, LyricStylePreset.OpacityKaraoke -> Color.White
                                else -> themeAccentColor
                            }
                            val activeShadow = when (activeLyricStyle) {
                                LyricStylePreset.LyricGlow -> Shadow(
                                    color = themeAccentColor.copy(alpha = 0.95f),
                                    blurRadius = 26f,
                                )
                                LyricStylePreset.Burn -> Shadow(
                                    color = Color(0xFFFF4500).copy(alpha = 0.95f),
                                    blurRadius = 22f,
                                )
                                LyricStylePreset.Spotlight -> Shadow(
                                    color = Color.White.copy(alpha = 0.65f),
                                    blurRadius = 16f,
                                )
                                else -> null
                            }
                            val rendered = if (isActive && line.parts.isNotEmpty()) {
                                buildAnnotatedString {
                                    line.parts.forEachIndexed { pIdx, part ->
                                        val nextStart = line.parts.getOrNull(pIdx + 1)?.startMs
                                            ?: lines.getOrNull(idx + 1)?.startMs
                                            ?: (part.startMs + 600L)
                                        val partEndMs = if (part.durMs > 0L) part.startMs + part.durMs else nextStart
                                        val sung = lyricPosMs >= part.startMs
                                        val singingNow = lyricPosMs >= part.startMs && lyricPosMs < partEndMs
                                        val wordColor = when (activeLyricStyle) {
                                            LyricStylePreset.OpacityKaraoke -> when {
                                                singingNow || sung -> Color.White
                                                else -> Color.White.copy(alpha = 0.28f)
                                            }
                                            else -> when {
                                                singingNow -> singingColor
                                                sung -> TextPrimary
                                                else -> TextDim.copy(alpha = 0.55f)
                                            }
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = wordColor,
                                                fontWeight = if (sung) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                shadow = if (singingNow) activeShadow else null,
                                            ),
                                        ) {
                                            append(part.text)
                                        }
                                    }
                                }
                            } else {
                                buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = animColor.copy(alpha = effectiveAlpha),
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                            shadow = if (isActive) activeShadow else null,
                                        ),
                                    ) {
                                        append(line.text)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = animScale
                                        scaleY = animScale
                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                    }
                                    .clip(RoundedCornerShape(8.dp))
                                    .then(
                                        if (isActive && activeLyricStyle == LyricStylePreset.Spotlight) {
                                            Modifier
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            themeAccentColor.copy(alpha = 0.24f),
                                                            themeAccentColor.copy(alpha = 0.05f),
                                                        ),
                                                    ),
                                                )
                                                .border(1.dp, themeAccentColor.copy(alpha = 0.40f), RoundedCornerShape(8.dp))
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable(enabled = synced) { onSeek(line.startMs) }
                                    .padding(horizontal = if (isActive && activeLyricStyle == LyricStylePreset.Spotlight) 10.dp else 0.dp, vertical = if (isActive && activeLyricStyle == LyricStylePreset.Spotlight) 4.dp else 2.dp),
                            ) {
                                Text(
                                    text = rendered,
                                    fontSize = when {
                                        activeNpTheme == NowPlayingTheme.Expressive -> 23.sp
                                        activeLyricStyle == LyricStylePreset.AppleMusic -> 23.sp
                                        activeNpTheme == NowPlayingTheme.AppleMusicRefine -> 22.sp
                                        else -> 21.sp
                                    },
                                    lineHeight = 29.sp,
                                )
                                val trans = translatedLyrics.getOrNull(idx)
                                if (translateTarget != null && !trans.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = trans,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        color = if (isActive) TextPrimary.copy(alpha = 0.85f) else TextDim.copy(alpha = 0.65f),
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (!showVideo) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (activeNpTheme == NowPlayingTheme.SpinningRecord) {
                        val spinTransition = rememberInfiniteTransition(label = "vinylSpin")
                        val spinAngle by spinTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 12000, easing = LinearEasing),
                                repeatMode = AnimRepeatMode.Restart,
                            ),
                            label = "vinylAngle",
                        )
                        Box(
                            modifier = Modifier
                                .sizeIn(maxWidth = 310.dp, maxHeight = 310.dp)
                                .fillMaxWidth(0.84f)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    rotationZ = if (isPlaying) spinAngle else 0f
                                }
                                .clip(CircleShape)
                                .background(Color(0xFF111115))
                                .border(6.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            TrackThumbnail(
                                url = highResThumbUrl(track.thumbUrl),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize(0.76f)
                                    .clip(CircleShape),
                            )
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(BgObsidian)
                                    .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            )
                        }
                    } else {
                        TrackThumbnail(
                            url = highResThumbUrl(track.thumbUrl),
                            contentScale = if (track.thumbUrl?.contains("ytimg.com") == true) ContentScale.Fit else ContentScale.Crop,
                            modifier = Modifier
                                .sizeIn(maxWidth = 360.dp, maxHeight = 360.dp)
                                .fillMaxWidth(0.92f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(if (activeNpTheme == NowPlayingTheme.Material3) 28.dp else 16.dp)),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = track.title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (track.artist.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = track.artist,
                    fontSize = 15.sp,
                    color = TextDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val total = (durationMs ?: (track.durationSec?.times(1000L) ?: 1L)).coerceAtLeast(1L)
            val currentFrac = if (isSeeking) seekFraction else (positionMs.toFloat() / total).coerceIn(0f, 1f)
            val displayPosMs = if (isSeeking) (seekFraction * total).toLong() else positionMs

            PlayerSlider(
                value = currentFrac,
                onValueChange = { frac ->
                    isSeeking = true
                    seekFraction = frac
                },
                onValueChangeFinished = {
                    onSeek((seekFraction * total).toLong())
                    isSeeking = false
                },
                activeColor = TextPrimary,
                inactiveColor = Color.White.copy(alpha = 0.22f),
                thumbColor = TextPrimary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatMs(displayPosMs), style = MaterialTheme.typography.labelSmall, color = TextDim)
                Text(formatMs(total), style = MaterialTheme.typography.labelSmall, color = TextDim)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (isShuffle) AccentColor else TextDim,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(if (isShuffle) AccentColor else Color.Transparent, CircleShape),
                    )
                }

                IconButton(onClick = onPrev) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = TextPrimary, modifier = Modifier.size(36.dp))
                }

                Surface(
                    shape = CircleShape,
                    color = TextPrimary,
                    modifier = Modifier.size(64.dp).clip(CircleShape).clickable(onClick = onTogglePlay),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = BgObsidian,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }

                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = TextPrimary, modifier = Modifier.size(36.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = if (repeatMode == RepeatMode.One) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = when (repeatMode) {
                                RepeatMode.Off -> "Repeat off"
                                RepeatMode.All -> "Repeat all"
                                RepeatMode.One -> "Repeat one"
                            },
                            tint = if (repeatMode != RepeatMode.Off) AccentColor else TextDim,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(if (repeatMode != RepeatMode.Off) AccentColor else Color.Transparent, CircleShape),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = TextDim, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                PlayerSlider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f),
                    activeColor = TextDim,
                    inactiveColor = Color.White.copy(alpha = 0.16f),
                    thumbColor = TextDim,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = { Text("New Playlist", color = TextPrimary) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Playlist name", color = TextDim) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name) }) {
                Text("Create", color = AccentColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextDim)
            }
        },
    )
}

@Composable
private fun AddToPlaylistDialog(
    track: TrackItem,
    playlists: List<UserPlaylist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (String) -> Unit,
    onCreateNew: (String) -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = { Text("Add \"${track.title}\" to playlist", color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                playlists.forEach { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceGlass)
                            .clickable { onSelectPlaylist(pl.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = AccentColor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("${pl.name} (${pl.tracks.size})", color = TextPrimary)
                    }
                }
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Or new playlist name...", color = TextDim) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (newName.isNotBlank()) onCreateNew(newName) }) {
                Text("Create & Add", color = AccentColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextDim)
            }
        },
    )
}

private fun translateLinesFallback(lines: List<String>, targetLang: String): List<String?> {
    if (lines.isEmpty()) return emptyList()
    val result = MutableList<String?>(lines.size) { null }
    val chunkIndices = lines.indices.filter { lines[it].isNotBlank() }.chunked(12)
    for (chunk in chunkIndices) {
        runCatching {
            val joined = chunk.joinToString("\n") { lines[it].replace("\n", " ") }
            val encoded = java.net.URLEncoder.encode(joined, "UTF-8")
            val apiUrl = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encoded"
            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val root = JSONArray(body)
                val segments = root.optJSONArray(0) ?: JSONArray()
                val combined = StringBuilder()
                for (i in 0 until segments.length()) {
                    val seg = segments.optJSONArray(i) ?: continue
                    combined.append(seg.optString(0))
                }
                val translatedParts = combined.toString().split("\n")
                if (translatedParts.size == chunk.size) {
                    chunk.forEachIndexed { pos, lineIdx ->
                        result[lineIdx] = translatedParts[pos].trim().takeIf { it.isNotEmpty() }
                    }
                } else {
                    chunk.forEachIndexed { pos, lineIdx ->
                        result[lineIdx] = translatedParts.getOrNull(pos)?.trim()?.takeIf { it.isNotEmpty() }
                    }
                }
            }
        }
    }
    return result
}

@Composable
private fun TrackThumbnail(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier.background(SurfaceCard),
        )
    } else {
        Box(
            modifier = modifier.background(SurfaceCard),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = TextDim)
        }
    }
}
