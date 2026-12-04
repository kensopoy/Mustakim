package com.haydinamaza.app.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL

data class LectureVideoItem(
    val videoId: String,
    val title: String,
    val published: String,
    val thumbnailUrl: String
)

data class LecturePlaylistItem(
    val playlistId: String,
    val title: String
)

private enum class LectureTab {
    VIDEOS,
    SHORTS,
    PLAYLISTS
}

object TevhidLectureFeedStore {
    private const val CHANNEL_HANDLE_URL = "https://www.youtube.com/@tevhidsunnet"
    private const val CHANNEL_SHORTS_URL = "https://www.youtube.com/@tevhidsunnet/shorts"
    private const val PLAYLISTS_URL = "https://www.youtube.com/@tevhidsunnet/playlists"
    private const val PREFS_NAME = "tevhid_lectures_cache"
    private const val KEY_VIDEOS_JSON = "videos_json"

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 15000
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            )
            setRequestProperty("Accept-Language", "tr-TR,tr;q=0.9,en-US;q=0.8")
        }
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else ""
        } finally {
            conn.disconnect()
        }
    }

    suspend fun fetchChannelAndPlaylists(
        context: Context,
        playlistId: String? = null
    ): Pair<List<LectureVideoItem>, List<LecturePlaylistItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            var channelId = sp.getString("channel_id", "") ?: ""
            if (channelId.isBlank()) {
                val html = httpGet(CHANNEL_HANDLE_URL)
                val match = Regex(""""channelId"\s*:\s*"(UC[a-zA-Z0-9_-]+)"""").find(html)
                    ?: Regex("""youtube\.com/channel/(UC[a-zA-Z0-9_-]+)""").find(html)
                channelId = match?.groupValues?.getOrNull(1).orEmpty()
                if (channelId.isNotBlank()) sp.edit().putString("channel_id", channelId).apply()
            }

            val playlists = mutableListOf<LecturePlaylistItem>()
            runCatching {
                val pHtml = httpGet(PLAYLISTS_URL)
                val pRegex = Regex(""""playlistId"\s*:\s*"(PL[a-zA-Z0-9_-]+)"[^}]*"title"\s*:\s*\{\s*"simpleText"\s*:\s*"([^"]+)"""")
                pRegex.findAll(pHtml).take(20).forEach { m ->
                    val pid = m.groupValues[1]
                    val ptitle = decodeUnicodeEscapes(m.groupValues[2])
                    if (playlists.none { it.playlistId == pid }) {
                        playlists.add(LecturePlaylistItem(pid, ptitle))
                    }
                }
            }

            val feedUrl = when {
                !playlistId.isNullOrBlank() -> "https://www.youtube.com/feeds/videos.xml?playlist_id=$playlistId"
                channelId.isNotBlank() -> "https://www.youtube.com/feeds/videos.xml?channel_id=$channelId"
                else -> ""
            }
            val videos = if (feedUrl.isNotBlank()) parseAtomFeed(httpGet(feedUrl)) else emptyList()
            if (videos.isNotEmpty() && playlistId.isNullOrBlank()) {
                val arr = JSONArray()
                videos.forEach { v ->
                    arr.put(JSONObject().apply {
                        put("id", v.videoId)
                        put("title", v.title)
                        put("published", v.published)
                        put("thumb", v.thumbnailUrl)
                    })
                }
                sp.edit().putString(KEY_VIDEOS_JSON, arr.toString()).apply()
            }
            videos to playlists.toList()
        }.getOrElse {
            getCachedVideos(context) to emptyList()
        }
    }

    suspend fun fetchShorts(): List<LectureVideoItem> = withContext(Dispatchers.IO) {
        runCatching {
            val html = httpGet(CHANNEL_SHORTS_URL)
            val result = mutableListOf<LectureVideoItem>()
            val seen = HashSet<String>()

            // Pattern 1: overlayMetadata / headline text near videoId in shortsLockupViewModel
            val shortsRegex = Regex(""""videoId"\s*:\s*"([a-zA-Z0-9_-]{11})"[^}]{0,500}?"(?:accessibilityText|simpleText|content)"\s*:\s*"([^"]{3,160})"""")
            shortsRegex.findAll(html).forEach { m ->
                val vid = m.groupValues[1]
                val rawTitle = decodeUnicodeEscapes(m.groupValues[2])
                if (seen.add(vid)) {
                    result.add(
                        LectureVideoItem(
                            videoId = vid,
                            title = rawTitle.ifBlank { "Tevhid ve Sünnet Short" },
                            published = "Shorts",
                            thumbnailUrl = "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                        )
                    )
                }
            }

            // Fallback pattern: /shorts/<id>
            if (result.isEmpty()) {
                Regex("""/shorts/([a-zA-Z0-9_-]{11})""").findAll(html).forEach { m ->
                    val vid = m.groupValues[1]
                    if (seen.add(vid)) {
                        result.add(
                            LectureVideoItem(
                                videoId = vid,
                                title = "Tevhid ve Sünnet Short",
                                published = "Shorts",
                                thumbnailUrl = "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                            )
                        )
                    }
                }
            }
            result.take(20)
        }.getOrDefault(emptyList())
    }

    private fun decodeUnicodeEscapes(input: String): String {
        return input
            .replace("\\u0026", "&")
            .replace("\\\"", "\"")
            .replace("\\n", " ")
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
                        thumbnailUrl = o.optString("thumb")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun parseAtomFeed(xml: String): List<LectureVideoItem> {
        if (xml.isBlank()) return emptyList()
        val list = mutableListOf<LectureVideoItem>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(StringReader(xml))
        var inEntry = false
        var curId = ""
        var curTitle = ""
        var curDate = ""
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            val tag = parser.name
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (tag == "entry") {
                        inEntry = true; curId = ""; curTitle = ""; curDate = ""
                    } else if (inEntry) {
                        when (tag) {
                            "yt:videoId", "videoId" -> curId = parser.nextText().trim()
                            "title" -> curTitle = parser.nextText().trim()
                            "published" -> curDate = parser.nextText().trim().take(10)
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (tag == "entry" && inEntry) {
                        if (curId.isNotBlank() && curTitle.isNotBlank()) {
                            list.add(
                                LectureVideoItem(
                                    videoId = curId,
                                    title = curTitle,
                                    published = curDate,
                                    thumbnailUrl = "https://i.ytimg.com/vi/$curId/hqdefault.jpg"
                                )
                            )
                        }
                        inEntry = false
                    }
                }
            }
            event = parser.next()
        }
        return list
    }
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

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LecturesScreen(
    initialVideoId: String? = null,
    onBack: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(LectureTab.VIDEOS) }
    var videos by remember { mutableStateOf(TevhidLectureFeedStore.getCachedVideos(context)) }
    var shorts by remember { mutableStateOf<List<LectureVideoItem>>(emptyList()) }
    var playlists by remember { mutableStateOf<List<LecturePlaylistItem>>(emptyList()) }
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(videos.isEmpty()) }
    var query by remember { mutableStateOf("") }
    var activeVideo by remember { mutableStateOf<LectureVideoItem?>(null) }
    var customFullscreenView by remember { mutableStateOf<View?>(null) }

    fun loadTab(tab: LectureTab, playlistId: String? = selectedPlaylistId) {
        scope.launch {
            isLoading = true
            when (tab) {
                LectureTab.VIDEOS -> {
                    val (vids, pls) = TevhidLectureFeedStore.fetchChannelAndPlaylists(context, null)
                    if (vids.isNotEmpty()) videos = vids
                    if (pls.isNotEmpty()) playlists = pls
                }
                LectureTab.SHORTS -> {
                    val sh = TevhidLectureFeedStore.fetchShorts()
                    if (sh.isNotEmpty()) shorts = sh
                }
                LectureTab.PLAYLISTS -> {
                    val (vids, pls) = TevhidLectureFeedStore.fetchChannelAndPlaylists(context, playlistId)
                    if (pls.isNotEmpty()) playlists = pls
                    if (playlistId != null && vids.isNotEmpty()) videos = vids
                }
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        isLoading = true
        val (vids, pls) = TevhidLectureFeedStore.fetchChannelAndPlaylists(context, null)
        if (vids.isNotEmpty()) videos = vids
        if (pls.isNotEmpty()) playlists = pls
        if (!initialVideoId.isNullOrBlank() && activeVideo == null) {
            activeVideo = vids.firstOrNull { it.videoId == initialVideoId }
                ?: LectureVideoItem(initialVideoId, "Günün Sohbeti", "", "https://i.ytimg.com/vi/$initialVideoId/hqdefault.jpg")
        }
        isLoading = false
    }

    BackHandler(enabled = customFullscreenView != null || activeVideo != null) {
        if (customFullscreenView != null) customFullscreenView = null
        else activeVideo = null
    }

    if (customFullscreenView != null) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(factory = { customFullscreenView!! }, modifier = Modifier.fillMaxSize())
        }
        return
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = if (activeVideo != null) "Ders İzle" else "Sohbetler ve İlmî Dersler",
                showBack = true,
                onBack = {
                    if (activeVideo != null) activeVideo = null else onBack()
                }
            )

            if (activeVideo != null) {
                val v = activeVideo!!
                val embedUrl = "https://www.youtube.com/embed/${v.videoId}?autoplay=1&rel=0&modestbranding=1&playsinline=1&fs=1"

                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    CookieManager.getInstance().setAcceptCookie(true)
                                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                    settings.userAgentString =
                                        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                                    webViewClient = WebViewClient()
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                            customFullscreenView = view
                                        }
                                        override fun onHideCustomView() {
                                            customFullscreenView = null
                                        }
                                    }
                                    tag = v.videoId
                                    loadUrl(embedUrl, mapOf("Referer" to "https://www.youtube.com/"))
                                }
                            },
                            update = { wv ->
                                if (wv.tag != v.videoId) {
                                    wv.tag = v.videoId
                                    wv.loadUrl(embedUrl, mapOf("Referer" to "https://www.youtube.com/"))
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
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
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                        Text("Paylaş", color = c.gold, fontSize = 12.5.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${v.videoId}")))
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("YouTube'da Aç", color = c.textPrimary, fontSize = 12.5.sp)
                                    }
                                }
                            }
                        }
                        item {
                            Text("Sıradaki Dersler", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                        items(videos.filter { it.videoId != v.videoId }.take(10), key = { it.videoId }) { item ->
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
                    // 4 Anlık Buton: VİDEOLAR | SHORTS | OYNATMA LİSTESİ | RASGELE VİDEO GÖSTER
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
                            LectureActionPill(
                                label = "VİDEOLAR",
                                active = activeTab == LectureTab.VIDEOS,
                                modifier = Modifier.weight(1f)
                            ) {
                                activeTab = LectureTab.VIDEOS
                                selectedPlaylistId = null
                                loadTab(LectureTab.VIDEOS, null)
                            }
                            LectureActionPill(
                                label = "SHORTS",
                                active = activeTab == LectureTab.SHORTS,
                                modifier = Modifier.weight(1f)
                            ) {
                                activeTab = LectureTab.SHORTS
                                loadTab(LectureTab.SHORTS)
                            }
                            LectureActionPill(
                                label = "OYNATMA LİSTESİ",
                                active = activeTab == LectureTab.PLAYLISTS,
                                modifier = Modifier.weight(1.25f)
                            ) {
                                activeTab = LectureTab.PLAYLISTS
                                loadTab(LectureTab.PLAYLISTS, selectedPlaylistId)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.gold.copy(alpha = 0.16f))
                                .border(1.1.dp, c.gold, RoundedCornerShape(12.dp))
                                .clickable {
                                    scope.launch {
                                        isLoading = true
                                        val (vids, _) = TevhidLectureFeedStore.fetchChannelAndPlaylists(context, null)
                                        val pool = if (vids.isNotEmpty()) vids else videos
                                        isLoading = false
                                        if (pool.isNotEmpty()) {
                                            videos = pool
                                            activeVideo = pool.random()
                                        } else {
                                            Toast.makeText(context, "Kanal videoları yüklenemedi.", Toast.LENGTH_SHORT).show()
                                        }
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
                                IconButton(onClick = { loadTab(activeTab, selectedPlaylistId) }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Yenile", tint = c.gold)
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                        if (activeTab == LectureTab.PLAYLISTS && playlists.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                playlists.forEach { pl ->
                                    val act = selectedPlaylistId == pl.playlistId
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (act) c.gold else c.cardBg)
                                            .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
                                            .clickable {
                                                selectedPlaylistId = pl.playlistId
                                                loadTab(LectureTab.PLAYLISTS, pl.playlistId)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(pl.title, color = if (act) c.onGold else c.textPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    if (isLoading && (if (activeTab == LectureTab.SHORTS) shorts.isEmpty() else videos.isEmpty())) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = c.gold)
                        }
                    } else {
                        val sourceList = when (activeTab) {
                            LectureTab.VIDEOS -> videos.take(10)
                            LectureTab.SHORTS -> shorts
                            LectureTab.PLAYLISTS -> videos
                        }
                        val filtered = remember(sourceList, query) {
                            val q = query.trim().lowercase(java.util.Locale("tr", "TR"))
                            if (q.isEmpty()) sourceList else sourceList.filter { it.title.lowercase(java.util.Locale("tr", "TR")).contains(q) }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (activeTab == LectureTab.PLAYLISTS && selectedPlaylistId == null && playlists.isNotEmpty()) {
                                items(playlists, key = { it.playlistId }) { pl ->
                                    GoldCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            selectedPlaylistId = pl.playlistId
                                            loadTab(LectureTab.PLAYLISTS, pl.playlistId)
                                        }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.PlaylistPlay, contentDescription = null, tint = c.gold, modifier = Modifier.size(26.dp))
                                            Spacer(Modifier.width(10.dp))
                                            Text(pl.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                                        }
                                    }
                                }
                            } else {
                                items(filtered, key = { "${activeTab.name}_${it.videoId}" }) { item ->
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
                        }
                    }
                }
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
