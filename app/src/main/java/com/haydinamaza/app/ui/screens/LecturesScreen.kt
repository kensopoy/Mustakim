package com.haydinamaza.app.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.haydinamaza.app.BuildConfig
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LectureVideoItem(
    val videoId: String,
    val title: String,
    val published: String,
    val thumbnailUrl: String,
    val durationSeconds: Int = 0,
    val isShort: Boolean = false
)

data class LecturePlaylistItem(
    val playlistId: String,
    val title: String,
    val itemCount: Int = 0
)

private enum class LectureTab {
    VIDEOS,
    SHORTS,
    PLAYLISTS
}

object TevhidLectureFeedStore {
    private const val CHANNEL_HANDLE = "tevhidsunnet"
    private const val PREFS_NAME = "tevhid_lectures_v3_cache"
    private const val KEY_VIDEOS_JSON = "videos_json"
    private const val KEY_PLAYLISTS_JSON = "playlists_json"
    private const val KEY_CHANNEL_ID = "channel_id"
    private const val KEY_UPLOADS_ID = "uploads_playlist_id"
    private const val KEY_NEXT_TOKEN = "next_page_token"
    private const val KEY_CACHE_TIME = "cache_time_ms"
    private const val CACHE_TTL_MS = 6 * 60 * 60 * 1000L

    private fun apiKey(): String = BuildConfig.YOUTUBE_API_KEY.trim()

    private var cachedCertSha1: String? = null

    @Suppress("DEPRECATION")
    private fun getAppSha1Hex(context: Context): String {
        cachedCertSha1?.let { return it }
        val sha1 = runCatching {
            val pm = context.packageManager
            val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                    .signingInfo?.apkContentsSigners
            } else {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
            }
            val bytes = sigs?.firstOrNull()?.toByteArray() ?: return@runCatching ""
            MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02X".format(it) }
        }.getOrDefault("")
        cachedCertSha1 = sha1
        return sha1
    }

    private fun httpGet(urlStr: String, context: Context? = null): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 15000
            if (context != null) {
                setRequestProperty("X-Android-Package", context.packageName)
                val sha1 = getAppSha1Hex(context)
                if (sha1.isNotBlank()) setRequestProperty("X-Android-Cert", sha1)
            }
        }
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else ""
        } finally {
            conn.disconnect()
        }
    }

    private fun parseIsoDurationSeconds(iso: String): Int {
        if (iso.isBlank()) return 0
        val regex = Regex("""PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?""")
        val m = regex.find(iso) ?: return 0
        val h = m.groupValues[1].toIntOrNull() ?: 0
        val min = m.groupValues[2].toIntOrNull() ?: 0
        val s = m.groupValues[3].toIntOrNull() ?: 0
        return h * 3600 + min * 60 + s
    }

    private suspend fun ensureChannelAndUploadsId(context: Context): Pair<String, String> {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var chId = sp.getString(KEY_CHANNEL_ID, "") ?: ""
        var upId = sp.getString(KEY_UPLOADS_ID, "") ?: ""
        if (chId.isNotBlank() && upId.isNotBlank()) return chId to upId

        val key = apiKey()
        if (key.isBlank()) return "" to ""

        val url = "https://www.googleapis.com/youtube/v3/channels?part=contentDetails&forHandle=${URLEncoder.encode(CHANNEL_HANDLE, "UTF-8")}&key=$key"
        val raw = httpGet(url, context)
        if (raw.isNotBlank()) {
            val obj = JSONObject(raw)
            val items = obj.optJSONArray("items")
            if (items != null && items.length() > 0) {
                val first = items.getJSONObject(0)
                chId = first.optString("id")
                upId = first.optJSONObject("contentDetails")
                    ?.optJSONObject("relatedPlaylists")
                    ?.optString("uploads")
                    ?: if (chId.startsWith("UC")) "UU" + chId.substring(2) else ""
                if (chId.isNotBlank()) {
                    sp.edit()
                        .putString(KEY_CHANNEL_ID, chId)
                        .putString(KEY_UPLOADS_ID, upId)
                        .apply()
                }
            }
        }
        return chId to upId
    }

    data class UploadsPageResult(
        val items: List<LectureVideoItem>,
        val nextPageToken: String?
    )

    suspend fun fetchUploadsPage(
        context: Context,
        pageToken: String? = null,
        forceRefresh: Boolean = false
    ): UploadsPageResult = withContext(Dispatchers.IO) {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cached = getCachedVideos(context)
        val cachedToken = sp.getString(KEY_NEXT_TOKEN, null)?.takeIf { it.isNotBlank() }
        val cacheAge = System.currentTimeMillis() - sp.getLong(KEY_CACHE_TIME, 0L)

        if (!forceRefresh && pageToken == null && cached.isNotEmpty() && cacheAge < CACHE_TTL_MS) {
            return@withContext UploadsPageResult(cached, cachedToken)
        }

        val key = apiKey()
        if (key.isBlank()) {
            return@withContext UploadsPageResult(cached, null)
        }

        runCatching {
            val (_, uploadsId) = ensureChannelAndUploadsId(context)
            if (uploadsId.isBlank()) return@withContext UploadsPageResult(cached, null)

            val tokenParam = if (!pageToken.isNullOrBlank()) "&pageToken=${URLEncoder.encode(pageToken, "UTF-8")}" else ""
            val plUrl = "https://www.googleapis.com/youtube/v3/playlistItems?part=snippet,contentDetails&playlistId=$uploadsId&maxResults=50$tokenParam&key=$key"
            val plRaw = httpGet(plUrl, context)
            if (plRaw.isBlank()) return@withContext UploadsPageResult(cached, cachedToken)

            val plJson = JSONObject(plRaw)
            val nextTok = plJson.optString("nextPageToken").takeIf { it.isNotBlank() }
            val plItems = plJson.optJSONArray("items") ?: JSONArray()

            val baseList = mutableListOf<LectureVideoItem>()
            val videoIds = mutableListOf<String>()
            for (i in 0 until plItems.length()) {
                val it = plItems.getJSONObject(i)
                val snip = it.optJSONObject("snippet") ?: continue
                val vid = snip.optJSONObject("resourceId")?.optString("videoId").orEmpty()
                val title = snip.optString("title")
                if (vid.isBlank() || title == "Deleted video" || title == "Private video") continue
                val pub = snip.optString("publishedAt").take(10)
                val thumbs = snip.optJSONObject("thumbnails")
                val thumbUrl = thumbs?.optJSONObject("high")?.optString("url")
                    ?: thumbs?.optJSONObject("medium")?.optString("url")
                    ?: "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                videoIds.add(vid)
                baseList.add(LectureVideoItem(vid, title, pub, thumbUrl))
            }

            // Fetch durations via videos.list to separate Shorts (<= 60s) from regular Videos
            val durationMap = mutableMapOf<String, Int>()
            if (videoIds.isNotEmpty()) {
                val vUrl = "https://www.googleapis.com/youtube/v3/videos?part=contentDetails&id=${videoIds.joinToString(",")}&key=$key"
                val vRaw = httpGet(vUrl, context)
                if (vRaw.isNotBlank()) {
                    val vArr = JSONObject(vRaw).optJSONArray("items") ?: JSONArray()
                    for (i in 0 until vArr.length()) {
                        val vo = vArr.getJSONObject(i)
                        val id = vo.optString("id")
                        val iso = vo.optJSONObject("contentDetails")?.optString("duration").orEmpty()
                        durationMap[id] = parseIsoDurationSeconds(iso)
                    }
                }
            }

            val enriched = baseList.map { v ->
                val dur = durationMap[v.videoId] ?: 0
                v.copy(durationSeconds = dur, isShort = dur in 1..60)
            }

            val merged = if (pageToken == null) enriched else (cached + enriched).distinctBy { it.videoId }
            saveVideosCache(sp, merged, nextTok)
            UploadsPageResult(merged, nextTok)
        }.getOrElse {
            UploadsPageResult(cached, cachedToken)
        }
    }

    suspend fun fetchShortsPlaylist(context: Context): List<LectureVideoItem> = withContext(Dispatchers.IO) {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cachedRaw = sp.getString("shorts_json", "[]") ?: "[]"
        val cached = runCatching {
            val arr = JSONArray(cachedRaw)
            buildList<LectureVideoItem> {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(LectureVideoItem(o.optString("id"), o.optString("title"), o.optString("published"), o.optString("thumb"), isShort = true))
                }
            }
        }.getOrDefault(emptyList())

        val key = apiKey()
        if (key.isBlank()) return@withContext cached
        runCatching {
            val (chId, _) = ensureChannelAndUploadsId(context)
            if (!chId.startsWith("UC")) return@withContext cached
            val shortsPlId = "UUSH" + chId.substring(2)
            val url = "https://www.googleapis.com/youtube/v3/playlistItems?part=snippet&playlistId=$shortsPlId&maxResults=50&key=$key"
            val raw = httpGet(url, context)
            if (raw.isBlank()) return@withContext cached
            val arr = JSONObject(raw).optJSONArray("items") ?: JSONArray()
            val list = buildList<LectureVideoItem> {
                for (i in 0 until arr.length()) {
                    val snip = arr.getJSONObject(i).optJSONObject("snippet") ?: continue
                    val vid = snip.optJSONObject("resourceId")?.optString("videoId").orEmpty()
                    val title = snip.optString("title")
                    if (vid.isBlank() || title == "Deleted video" || title == "Private video") continue
                    val pub = snip.optString("publishedAt").take(10)
                    val thumb = snip.optJSONObject("thumbnails")?.optJSONObject("high")?.optString("url")
                        ?: "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                    add(LectureVideoItem(vid, title, pub, thumb, durationSeconds = 45, isShort = true))
                }
            }
            if (list.isNotEmpty()) {
                val jArr = JSONArray()
                list.forEach { v ->
                    jArr.put(JSONObject().apply {
                        put("id", v.videoId); put("title", v.title); put("published", v.published); put("thumb", v.thumbnailUrl)
                    })
                }
                sp.edit().putString("shorts_json", jArr.toString()).apply()
            }
            if (list.isNotEmpty()) list else cached
        }.getOrDefault(cached)
    }

    suspend fun fetchPlaylists(context: Context, forceRefresh: Boolean = false): List<LecturePlaylistItem> = withContext(Dispatchers.IO) {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cached = getCachedPlaylists(context)
        val cacheAge = System.currentTimeMillis() - sp.getLong(KEY_CACHE_TIME, 0L)
        if (!forceRefresh && cached.isNotEmpty() && cacheAge < CACHE_TTL_MS) {
            return@withContext cached
        }
        val key = apiKey()
        if (key.isBlank()) return@withContext cached

        runCatching {
            val (chId, _) = ensureChannelAndUploadsId(context)
            if (chId.isBlank()) return@withContext cached
            val url = "https://www.googleapis.com/youtube/v3/playlists?part=snippet,contentDetails&channelId=$chId&maxResults=50&key=$key"
            val raw = httpGet(url, context)
            if (raw.isBlank()) return@withContext cached
            val arr = JSONObject(raw).optJSONArray("items") ?: JSONArray()
            val list = buildList<LecturePlaylistItem> {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val pid = o.optString("id")
                    val title = o.optJSONObject("snippet")?.optString("title").orEmpty()
                    val count = o.optJSONObject("contentDetails")?.optInt("itemCount") ?: 0
                    if (pid.isNotBlank() && title.isNotBlank()) {
                        add(LecturePlaylistItem(pid, title, count))
                    }
                }
            }
            val jArr = JSONArray()
            list.forEach { p ->
                jArr.put(JSONObject().apply {
                    put("id", p.playlistId)
                    put("title", p.title)
                    put("count", p.itemCount)
                })
            }
            sp.edit().putString(KEY_PLAYLISTS_JSON, jArr.toString()).apply()
            list
        }.getOrElse { cached }
    }

    suspend fun fetchPlaylistVideos(context: Context, playlistId: String): List<LectureVideoItem> = withContext(Dispatchers.IO) {
        val key = apiKey()
        if (key.isBlank()) return@withContext emptyList()
        runCatching {
            val url = "https://www.googleapis.com/youtube/v3/playlistItems?part=snippet&playlistId=$playlistId&maxResults=50&key=$key"
            val raw = httpGet(url, context)
            if (raw.isBlank()) return@withContext emptyList()
            val arr = JSONObject(raw).optJSONArray("items") ?: JSONArray()
            buildList<LectureVideoItem> {
                for (i in 0 until arr.length()) {
                    val snip = arr.getJSONObject(i).optJSONObject("snippet") ?: continue
                    val vid = snip.optJSONObject("resourceId")?.optString("videoId").orEmpty()
                    val title = snip.optString("title")
                    if (vid.isBlank() || title == "Deleted video" || title == "Private video") continue
                    val pub = snip.optString("publishedAt").take(10)
                    val thumb = snip.optJSONObject("thumbnails")?.optJSONObject("high")?.optString("url")
                        ?: "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                    add(LectureVideoItem(vid, title, pub, thumb))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveVideosCache(sp: android.content.SharedPreferences, list: List<LectureVideoItem>, nextToken: String?) {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(JSONObject().apply {
                put("id", v.videoId)
                put("title", v.title)
                put("published", v.published)
                put("thumb", v.thumbnailUrl)
                put("dur", v.durationSeconds)
                put("short", v.isShort)
            })
        }
        sp.edit()
            .putString(KEY_VIDEOS_JSON, arr.toString())
            .putString(KEY_NEXT_TOKEN, nextToken ?: "")
            .putLong(KEY_CACHE_TIME, System.currentTimeMillis())
            .apply()
    }

    fun getCachedVideos(context: Context): List<LectureVideoItem> = runCatching {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_VIDEOS_JSON, "[]") ?: "[]"
        val arr = JSONArray(raw)
        buildList<LectureVideoItem> {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    LectureVideoItem(
                        videoId = o.optString("id"),
                        title = o.optString("title"),
                        published = o.optString("published"),
                        thumbnailUrl = o.optString("thumb"),
                        durationSeconds = o.optInt("dur", 0),
                        isShort = o.optBoolean("short", false)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun getCachedPlaylists(context: Context): List<LecturePlaylistItem> = runCatching {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_PLAYLISTS_JSON, "[]") ?: "[]"
        val arr = JSONArray(raw)
        buildList<LecturePlaylistItem> {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(LecturePlaylistItem(o.optString("id"), o.optString("title"), o.optInt("count", 0)))
            }
        }
    }.getOrDefault(emptyList())
}

@Composable
private fun RemoteThumbImage(url: String, modifier: Modifier = Modifier) {
    var bmp by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                URL(url).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    if (bmp != null) {
        Image(bitmap = bmp!!, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        Box(modifier = modifier.background(Color(0xFF0F1E36)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFFE9B83F), modifier = Modifier.size(30.dp))
        }
    }
}

@Composable
fun LecturesScreen(
    initialVideoId: String? = null,
    onBack: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(LectureTab.VIDEOS) }
    var allVideos by remember { mutableStateOf(TevhidLectureFeedStore.getCachedVideos(context)) }
    var nextPageToken by remember { mutableStateOf<String?>(null) }
    var dedicatedShorts by remember { mutableStateOf<List<LectureVideoItem>>(emptyList()) }
    var playlists by remember { mutableStateOf(TevhidLectureFeedStore.getCachedPlaylists(context)) }
    var selectedPlaylist by remember { mutableStateOf<LecturePlaylistItem?>(null) }
    var playlistVideos by remember { mutableStateOf<List<LectureVideoItem>>(emptyList()) }

    var isLoading by remember { mutableStateOf(allVideos.isEmpty()) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var activeVideo by remember { mutableStateOf<LectureVideoItem?>(null) }
    var fullscreenView by remember { mutableStateOf<View?>(null) }
    var exitFullscreenCallback by remember { mutableStateOf<(() -> Unit)?>(null) }

    val listState = rememberLazyListState()

    fun refreshAll(force: Boolean) {
        scope.launch {
            isLoading = true
            val res = TevhidLectureFeedStore.fetchUploadsPage(context, pageToken = null, forceRefresh = force)
            allVideos = res.items
            nextPageToken = res.nextPageToken
            dedicatedShorts = TevhidLectureFeedStore.fetchShortsPlaylist(context)
            playlists = TevhidLectureFeedStore.fetchPlaylists(context, forceRefresh = force)
            isLoading = false
        }
    }

    fun loadMore() {
        val token = nextPageToken ?: return
        if (isLoadingMore) return
        scope.launch {
            isLoadingMore = true
            val res = TevhidLectureFeedStore.fetchUploadsPage(context, pageToken = token, forceRefresh = true)
            allVideos = res.items
            nextPageToken = res.nextPageToken
            isLoadingMore = false
        }
    }

    LaunchedEffect(Unit) {
        val res = TevhidLectureFeedStore.fetchUploadsPage(context, pageToken = null, forceRefresh = allVideos.isEmpty())
        allVideos = res.items
        nextPageToken = res.nextPageToken
        dedicatedShorts = TevhidLectureFeedStore.fetchShortsPlaylist(context)
        playlists = TevhidLectureFeedStore.fetchPlaylists(context, forceRefresh = playlists.isEmpty())
        if (!initialVideoId.isNullOrBlank() && activeVideo == null) {
            activeVideo = allVideos.firstOrNull { it.videoId == initialVideoId }
                ?: LectureVideoItem(initialVideoId, "Günün Sohbeti", "", "https://i.ytimg.com/vi/$initialVideoId/hqdefault.jpg")
        }
        isLoading = false
    }

    // Sonsuz kaydırma (listenin sonuna yaklaşınca sonraki 50 video)
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }
    }
    LaunchedEffect(shouldLoadMore, nextPageToken, activeTab, selectedPlaylist) {
        if (shouldLoadMore && nextPageToken != null && activeTab != LectureTab.PLAYLISTS) {
            loadMore()
        }
    }

    val isShortActive = activeVideo?.isShort == true || activeTab == LectureTab.SHORTS
    DisposableEffect(fullscreenView, isShortActive) {
        val act = context as? Activity
        if (fullscreenView != null && !isShortActive) {
            act?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            act?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        onDispose {
            act?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    BackHandler(enabled = fullscreenView != null || activeVideo != null || selectedPlaylist != null) {
        when {
            fullscreenView != null -> exitFullscreenCallback?.invoke() ?: run { fullscreenView = null }
            activeVideo != null -> activeVideo = null
            selectedPlaylist != null -> {
                selectedPlaylist = null
                playlistVideos = emptyList()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = when {
                    activeVideo != null -> "Ders İzle"
                    selectedPlaylist != null -> selectedPlaylist!!.title
                    else -> "Sohbetler ve İlmî Dersler"
                },
                showBack = true,
                onBack = {
                    when {
                        activeVideo != null -> activeVideo = null
                        selectedPlaylist != null -> {
                            selectedPlaylist = null
                            playlistVideos = emptyList()
                        }
                        else -> onBack()
                    }
                }
            )

            if (activeVideo != null) {
                val v = activeVideo!!
                var playerRef by remember(v.videoId) { mutableStateOf<YouTubePlayer?>(null) }
                var isPlayerReady by remember(v.videoId) { mutableStateOf(false) }
                var playerTimedOut by remember(v.videoId) { mutableStateOf(false) }
                var playerErrorMsg by remember(v.videoId) { mutableStateOf<String?>(null) }

                LaunchedEffect(v.videoId, isPlayerReady) {
                    if (!isPlayerReady) {
                        kotlinx.coroutines.delay(6500)
                        if (!isPlayerReady) playerTimedOut = true
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        key(v.videoId) {
                            AndroidView(
                                factory = { ctx ->
                                    YouTubePlayerView(ctx).apply {
                                        layoutParams = FrameLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        enableAutomaticInitialization = false
                                        lifecycleOwner.lifecycle.addObserver(this)
                                        val opts = IFramePlayerOptions.Builder(ctx)
                                            .controls(1)
                                            .fullscreen(1)
                                            .rel(0)
                                            .build()
                                        addFullscreenListener(object : FullscreenListener {
                                            override fun onEnterFullscreen(view: View, exitFullscreen: () -> Unit) {
                                                fullscreenView = view
                                                exitFullscreenCallback = exitFullscreen
                                            }
                                            override fun onExitFullscreen() {
                                                fullscreenView = null
                                                exitFullscreenCallback = null
                                            }
                                        })
                                        initialize(object : AbstractYouTubePlayerListener() {
                                            override fun onReady(youTubePlayer: YouTubePlayer) {
                                                Log.d("DersIzle", "onReady, videoId=${v.videoId}")
                                                isPlayerReady = true
                                                playerErrorMsg = null
                                                playerRef = youTubePlayer
                                                youTubePlayer.loadVideo(v.videoId, 0f)
                                            }

                                            override fun onStateChange(
                                                youTubePlayer: YouTubePlayer,
                                                state: PlayerConstants.PlayerState
                                            ) {
                                                Log.d("DersIzle", "state=$state")
                                            }

                                            override fun onError(
                                                youTubePlayer: YouTubePlayer,
                                                error: PlayerConstants.PlayerError
                                            ) {
                                                Log.e("DersIzle", "error=$error")
                                                playerErrorMsg = "Oynatıcı hatası: $error"
                                                Toast.makeText(context, "Oynatıcı hatası: $error", Toast.LENGTH_SHORT).show()
                                                runCatching {
                                                    context.startActivity(
                                                        Intent(
                                                            Intent.ACTION_VIEW,
                                                            Uri.parse("https://www.youtube.com/watch?v=${v.videoId}")
                                                        )
                                                    )
                                                }
                                            }
                                        }, opts)
                                    }
                                },
                                onRelease = { view ->
                                    lifecycleOwner.lifecycle.removeObserver(view)
                                    view.release()
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        if (!isPlayerReady) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                if (playerErrorMsg == null && !playerTimedOut) {
                                    CircularProgressIndicator(color = c.gold, modifier = Modifier.size(32.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("Video yükleniyor...", color = Color.White, fontSize = 12.5.sp)
                                } else {
                                    Text(
                                        playerErrorMsg ?: "Video uygulama içinde açılamadı.",
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse("https://www.youtube.com/watch?v=${v.videoId}")
                                                    )
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("YouTube'da İzle", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            GoldCard(modifier = Modifier.fillMaxWidth()) {
                                Text(v.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("Tevhid ve Sünnet • ${v.published}", color = c.gold, fontSize = 12.sp)
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${v.title}\nhttps://www.youtube.com/watch?v=${v.videoId}")
                                            }
                                            context.startActivity(Intent.createChooser(share, "Dersi Paylaş"))
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Dersi Paylaş", color = c.gold, fontSize = 12.5.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse("https://www.youtube.com/watch?v=${v.videoId}")
                                                    )
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("YouTube'da Aç", color = c.gold, fontSize = 12.5.sp)
                                    }
                                }
                            }
                        }
                        item {
                            Text("Sıradaki Dersler", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                        items(allVideos.filter { it.videoId != v.videoId }.take(20), key = { it.videoId }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.cardBg)
                                    .border(1.dp, c.goldBorder.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .clickable { activeVideo = item }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RemoteThumbImage(
                                    url = item.thumbnailUrl,
                                    modifier = Modifier.width(104.dp).height(60.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(item.published, color = c.textSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 4 Buton: VİDEOLAR | SHORTS | OYNATMA LİSTESİ | RASGELE VİDEO GÖSTER
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LectureActionPill("VİDEOLAR", activeTab == LectureTab.VIDEOS, Modifier.weight(1f)) {
                                activeTab = LectureTab.VIDEOS
                                selectedPlaylist = null
                            }
                            LectureActionPill("SHORTS", activeTab == LectureTab.SHORTS, Modifier.weight(1f)) {
                                activeTab = LectureTab.SHORTS
                                selectedPlaylist = null
                            }
                            LectureActionPill("OYNATMA LİSTESİ", activeTab == LectureTab.PLAYLISTS, Modifier.weight(1.25f)) {
                                activeTab = LectureTab.PLAYLISTS
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.gold.copy(alpha = 0.16f))
                                .border(1.1.dp, c.gold, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (allVideos.isNotEmpty()) {
                                        activeVideo = allVideos.random()
                                    } else {
                                        Toast.makeText(context, "Videolar henüz yüklenmedi.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Shuffle, contentDescription = null, tint = c.gold, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("RASGELE VİDEO GÖSTER", color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Ders veya konu ara...", color = c.textSecondary, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                            trailingIcon = {
                                IconButton(onClick = { refreshAll(force = true) }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Yenile", tint = c.gold)
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    if (isLoading && allVideos.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = c.gold)
                        }
                    } else {
                        val regularVideos = remember(allVideos) { allVideos.filter { !it.isShort } }
                        val shortsList = remember(allVideos, dedicatedShorts) { (dedicatedShorts + allVideos.filter { it.isShort }).distinctBy { it.videoId } }
                        val q = query.trim().lowercase(java.util.Locale("tr", "TR"))

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (activeTab == LectureTab.PLAYLISTS) {
                                if (selectedPlaylist == null) {
                                    val filteredPls = if (q.isEmpty()) playlists else playlists.filter { it.title.lowercase(java.util.Locale("tr", "TR")).contains(q) }
                                    items(filteredPls, key = { it.playlistId }) { pl ->
                                        GoldCard(
                                            modifier = Modifier.fillMaxWidth(),
                                            onClick = {
                                                selectedPlaylist = pl
                                                scope.launch {
                                                    isLoading = true
                                                    playlistVideos = TevhidLectureFeedStore.fetchPlaylistVideos(context, pl.playlistId)
                                                    isLoading = false
                                                }
                                            }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.PlaylistPlay, contentDescription = null, tint = c.gold, modifier = Modifier.size(28.dp))
                                                Spacer(Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(pl.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    if (pl.itemCount > 0) {
                                                        Text("${pl.itemCount} ders", color = c.textSecondary, fontSize = 11.5.sp)
                                                    }
                                                }
                                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                                            }
                                        }
                                    }
                                } else {
                                    val filteredPlVids = if (q.isEmpty()) playlistVideos else playlistVideos.filter { it.title.lowercase(java.util.Locale("tr", "TR")).contains(q) }
                                    items(filteredPlVids, key = { "pl_${it.videoId}" }) { item ->
                                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { activeVideo = item }) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                RemoteThumbImage(
                                                    url = item.thumbnailUrl,
                                                    modifier = Modifier.width(126.dp).height(72.dp).clip(RoundedCornerShape(10.dp))
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(item.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                    Spacer(Modifier.height(4.dp))
                                                    Text("Tevhid ve Sünnet • ${item.published}", color = c.gold, fontSize = 11.5.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                val base = if (activeTab == LectureTab.SHORTS) shortsList else regularVideos
                                val filtered = if (q.isEmpty()) base else base.filter { it.title.lowercase(java.util.Locale("tr", "TR")).contains(q) }
                                items(filtered, key = { "${activeTab.name}_${it.videoId}" }) { item ->
                                    GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { activeVideo = item }) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            RemoteThumbImage(
                                                url = item.thumbnailUrl,
                                                modifier = Modifier
                                                    .width(if (activeTab == LectureTab.SHORTS) 76.dp else 126.dp)
                                                    .height(if (activeTab == LectureTab.SHORTS) 108.dp else 72.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                Spacer(Modifier.height(4.dp))
                                                val tag = if (item.isShort) "Shorts" else item.published
                                                Text("Tevhid ve Sünnet • $tag", color = c.gold, fontSize = 11.5.sp)
                                            }
                                        }
                                    }
                                }
                                if (isLoadingMore) {
                                    item {
                                        Box(modifier = Modifier.fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(color = c.gold, modifier = Modifier.size(28.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (fullscreenView != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(factory = { fullscreenView!! }, modifier = Modifier.fillMaxSize())
        }
    }
    }
}
@Composable
private fun LectureActionPill(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalHaydiColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) c.gold else c.cardBg)
            .border(1.dp, if (active) c.gold else c.goldBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) c.onGold else c.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}