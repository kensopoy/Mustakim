package com.haydinamaza.app.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import kotlin.math.abs
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.data.QuranCatalog
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.viewmodel.QuranDownloadState
import com.haydinamaza.app.model.QuranBookmark
import com.haydinamaza.app.model.QuranMushafType
import com.haydinamaza.app.model.QuranReadingTheme
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.ui.theme.QuranArabicFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private enum class QuranMainCategory {
    HUB,
    READ,
    MEAL_TEFSIR
}

private enum class QuranHubTab(val label: String) {
    SURAHS("Sûreler (114)"),
    JUZ("Cüzler (30)"),
    BOOKMARKS("Yer İmleri")
}

private fun normalizeQuranSearch(input: String): String {
    return input.lowercase(Locale("tr", "TR"))
        .replace('ü', 'u').replace('ö', 'o').replace('ş', 's')
        .replace('ğ', 'g').replace('ç', 'c').replace('ı', 'i')
        .replace('î', 'i').replace('â', 'a').replace('û', 'u')
}

private fun isMushafAvailable(context: android.content.Context, fileName: String): Boolean {
    val localFile = File(context.filesDir, fileName)
    if (localFile.exists() && localFile.length() > 1024L) return true
    if (runCatching { context.assets.open(fileName).use { true } }.getOrDefault(false)) return true
    val part1 = fileName.replace(".pdf", "_1.pdf")
    return runCatching { context.assets.open(part1).use { true } }.getOrDefault(false)
}

private fun getSavedMushafUrl(context: android.content.Context, mushaf: QuranMushafType): String {
    val sp = context.getSharedPreferences("quran_mushaf_urls", android.content.Context.MODE_PRIVATE)
    return sp.getString(mushaf.key, mushaf.defaultDownloadUrl) ?: mushaf.defaultDownloadUrl
}

private fun saveMushafUrl(context: android.content.Context, mushaf: QuranMushafType, url: String) {
    context.getSharedPreferences("quran_mushaf_urls", android.content.Context.MODE_PRIVATE)
        .edit()
        .putString(mushaf.key, url.trim())
        .apply()
}

private suspend fun ensurePdfFileOnDisk(context: android.content.Context, assetName: String): File? = withContext(Dispatchers.IO) {
    runCatching {
        val outFile = File(context.filesDir, assetName)
        if (!outFile.exists() || outFile.length() == 0L) {
            context.assets.open(assetName).use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        outFile
    }.getOrNull()
}

private suspend fun downloadMushafPdf(
    urlStr: String,
    destFile: File,
    onProgress: (Float, Long, Long) -> Unit
): Result<File> = withContext(Dispatchers.IO) {
    runCatching {
        val tmpFile = File(destFile.parentFile, destFile.name + ".tmp")
        var currentUrl = urlStr
        var conn: HttpURLConnection
        var redirects = 0
        while (true) {
            conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20000
                readTimeout = 45000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "Mustakim-Android")
            }
            val code = conn.responseCode
            if (code in 300..399 && redirects < 5) {
                val loc = conn.getHeaderField("Location") ?: break
                conn.disconnect()
                currentUrl = URL(URL(currentUrl), loc).toString()
                redirects++
            } else {
                break
            }
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            error("Sunucu hatası (HTTP $code)")
        }
        val totalBytes = conn.contentLengthLong
        conn.inputStream.use { input ->
            tmpFile.outputStream().use { output ->
                val buf = ByteArray(64 * 1024)
                var downloaded = 0L
                var read: Int
                var lastUiUpdate = 0L
                while (input.read(buf).also { read = it } != -1) {
                    output.write(buf, 0, read)
                    downloaded += read
                    val now = System.currentTimeMillis()
                    if (now - lastUiUpdate >= 120L) {
                        lastUiUpdate = now
                        val frac = if (totalBytes > 0) (downloaded.toFloat() / totalBytes).coerceIn(0f, 1f) else -1f
                        withContext(Dispatchers.Main) {
                            onProgress(frac, downloaded, totalBytes)
                        }
                    }
                }
                val frac = if (totalBytes > 0) 1f else -1f
                withContext(Dispatchers.Main) {
                    onProgress(frac, downloaded, totalBytes)
                }
            }
        }
        conn.disconnect()
        if (destFile.exists()) destFile.delete()
        if (!tmpFile.renameTo(destFile)) {
            tmpFile.copyTo(destFile, overwrite = true)
            tmpFile.delete()
        }
        destFile
    }
}

@Composable
fun QuranScreen(
    prefs: AppPreferences,
    downloadState: QuranDownloadState = QuranDownloadState(),
    initialOpenMushaf: QuranMushafType? = null,
    onConsumedInitialOpen: () -> Unit = {},
    onStartBackgroundDownload: (QuranMushafType, String) -> Unit = { _, _ -> },
    onOpenQuranAudio: () -> Unit = {},
    onBack: () -> Unit,
    onSaveProgress: (String, Int) -> Unit,
    onMarkReadToday: () -> Unit,
    onAddBookmark: (QuranBookmark) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onSetReadingTheme: (String) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onToggleReminder: (Boolean) -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    var mainCategory by remember {
        mutableStateOf(if (initialOpenMushaf != null) QuranMainCategory.READ else QuranMainCategory.HUB)
    }
    var selectedMushaf by remember { mutableStateOf<QuranMushafType?>(initialOpenMushaf) }
    var activePdfPageIndex by remember {
        mutableIntStateOf(
            if (initialOpenMushaf != null) {
                val total = if (initialOpenMushaf == QuranMushafType.KELIME_MEALI) 605 else 604
                val p = if (prefs.quranLastMushafType == initialOpenMushaf.key) prefs.quranLastPage else 1
                QuranCatalog.mushafPageToPdfIndex(p, total)
            } else 0
        )
    }
    LaunchedEffect(initialOpenMushaf) {
        if (initialOpenMushaf != null) {
            val total = if (initialOpenMushaf == QuranMushafType.KELIME_MEALI) 605 else 604
            val p = if (prefs.quranLastMushafType == initialOpenMushaf.key) prefs.quranLastPage else 1
            activePdfPageIndex = QuranCatalog.mushafPageToPdfIndex(p, total)
            mainCategory = QuranMainCategory.READ
            selectedMushaf = initialOpenMushaf
            onConsumedInitialOpen()
        }
    }
    var hubTab by remember { mutableStateOf(QuranHubTab.SURAHS) }
    var searchQuery by remember { mutableStateOf("") }
    var refreshTick by remember { mutableIntStateOf(0) }

    BackHandler(enabled = selectedMushaf != null || mainCategory != QuranMainCategory.HUB) {
        if (selectedMushaf != null) {
            selectedMushaf = null
            refreshTick++
        } else {
            mainCategory = QuranMainCategory.HUB
        }
    }

    fun openMushafAtMushafPage(type: QuranMushafType, mushafPage: Int) {
        val totalPages = if (type == QuranMushafType.KELIME_MEALI) 605 else 604
        activePdfPageIndex = QuranCatalog.mushafPageToPdfIndex(mushafPage, totalPages)
        selectedMushaf = type
    }

    if (selectedMushaf != null) {
        QuranReaderView(
            mushaf = selectedMushaf!!,
            initialPdfPageIndex = activePdfPageIndex,
            prefs = prefs,
            downloadState = downloadState,
            onStartBackgroundDownload = onStartBackgroundDownload,
            onBack = {
                selectedMushaf = null
                refreshTick++
            },
            onSwitchMushaf = { nextType, mushafPage ->
                val totalPages = if (nextType == QuranMushafType.KELIME_MEALI) 605 else 604
                activePdfPageIndex = QuranCatalog.mushafPageToPdfIndex(mushafPage, totalPages)
                selectedMushaf = nextType
            },
            onSaveProgress = onSaveProgress,
            onMarkReadToday = onMarkReadToday,
            onAddBookmark = onAddBookmark,
            onRemoveBookmark = onRemoveBookmark,
            onSetReadingTheme = onSetReadingTheme,
            onSetKeepScreenOn = onSetKeepScreenOn
        )
        return
    }

    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val todayStr = remember { fmt.format(Date()) }
    val daysSinceLastRead = remember(prefs.quranLastReadDate, todayStr) {
        if (prefs.quranLastReadDate.isBlank()) -1
        else if (prefs.quranLastReadDate == todayStr) 0
        else {
            val d1 = runCatching { fmt.parse(prefs.quranLastReadDate) }.getOrNull()
            val d2 = runCatching { fmt.parse(todayStr) }.getOrNull()
            if (d1 != null && d2 != null) TimeUnit.MILLISECONDS.toDays(d2.time - d1.time).toInt() else -1
        }
    }

    val resumeMushaf = remember(prefs.quranLastMushafType) {
        QuranMushafType.entries.firstOrNull { it.key == prefs.quranLastMushafType } ?: QuranMushafType.KELIME_MEALI
    }
    val resumeSurah = remember(prefs.quranLastPage) { QuranCatalog.surahForPage(prefs.quranLastPage) }

    if (mainCategory == QuranMainCategory.HUB) {
        ScreenBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                BrandTitleHeader(
                    title = "Kur'ân-ı Kerîm",
                    showBack = true,
                    onBack = onBack
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { mainCategory = QuranMainCategory.READ }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(c.gold.copy(alpha = 0.16f))
                                        .border(1.dp, c.goldBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Kur'ân Oku", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text("Mushaf seçenekleri, Sûreler, Cüzler ve Yer İmleri", color = c.textSecondary, fontSize = 12.5.sp)
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenQuranAudio) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(c.gold.copy(alpha = 0.16f))
                                        .border(1.dp, c.goldBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Headphones, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Kur'ân Dinle", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text("244+ kârî ve 114 sûre sesli Kur'ân tilaveti", color = c.textSecondary, fontSize = 12.5.sp)
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { mainCategory = QuranMainCategory.MEAL_TEFSIR }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(c.gold.copy(alpha = 0.16f))
                                        .border(1.dp, c.goldBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Translate, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Meal & Tefsîr", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text("Türkçe Mushaf, Kelime Meali ve açıklamalı okuma", color = c.textSecondary, fontSize = 12.5.sp)
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val activeMealOnly = mainCategory == QuranMainCategory.MEAL_TEFSIR

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = if (activeMealOnly) "Meal & Tefsîr" else "Kur'ân Oku",
                showBack = true,
                onBack = { mainCategory = QuranMainCategory.HUB }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // 2. Kaldığım Yerden Devam Et Kartı
                item {
                    GoldCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { openMushafAtMushafPage(resumeMushaf, prefs.quranLastPage) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(c.gold.copy(alpha = 0.18f))
                                    .border(1.dp, c.goldBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Kaldığım Yerden Devam Et", color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
                                Text(
                                    text = "${resumeMushaf.title} • ${resumeSurah.nameTr} Sûresi • Sayfa ${prefs.quranLastPage}",
                                    color = c.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
                        }
                    }
                }

                // 3. 5 Ana Mushaf & Meal Seçeneği (Pastel Renk Tonlarıyla)
                item {
                    Text(
                        text = "Mushaf & Meal Seçenekleri",
                        color = c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                    )
                }

                val mushafCards = listOf(
                    Triple(QuranMushafType.MEDINE_MUSHAFI, Color(0xFF2B4C7E), Icons.Filled.MenuBook),
                    Triple(QuranMushafType.HAFIZ_OSMAN, Color(0xFF34568B), Icons.Filled.HistoryEdu),
                    Triple(QuranMushafType.TECVIDLI_MEDINE, Color(0xFF23406E), Icons.Filled.Palette),
                    Triple(QuranMushafType.TURKCE_MUSHAF, Color(0xFF3D5E94), Icons.Filled.AutoStories),
                    Triple(QuranMushafType.KELIME_MEALI, Color(0xFF1E3A5F), Icons.Filled.Translate)
                )

                items(mushafCards) { (type, pastelAccent, icon) ->
                    val hasAsset = remember(type, refreshTick) { isMushafAvailable(context, type.assetFileName) }
                    val shape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(pastelAccent.copy(alpha = if (c.isDark) 0.15f else 0.12f))
                            .border(1.2.dp, pastelAccent.copy(alpha = 0.55f), shape)
                            .clickable {
                                val startPage = if (prefs.quranLastMushafType == type.key) prefs.quranLastPage else 1
                                openMushafAtMushafPage(type, startPage)
                            }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(pastelAccent.copy(alpha = 0.22f))
                                .border(1.dp, pastelAccent.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = pastelAccent, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(type.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f, fill = false))
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (hasAsset) Color(0xFF16A34A) else pastelAccent.copy(alpha = 0.26f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (hasAsset) "Hazır ✓" else "İndir (${type.approxSizeLabel})",
                                        color = if (hasAsset) Color.White else c.textPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(type.subtitle, color = c.textSecondary, fontSize = 12.sp)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = pastelAccent)
                    }
                }

                // 4. Modern Fihrist & Yer İmleri Sekmeleri
                item {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.cardBg)
                            .border(1.dp, c.goldBorder, RoundedCornerShape(14.dp))
                            .padding(4.dp)
                    ) {
                        QuranHubTab.entries.forEach { tab ->
                            val active = hubTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) c.gold else Color.Transparent)
                                    .clickable { hubTab = tab }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (tab == QuranHubTab.BOOKMARKS && prefs.quranBookmarks.isNotEmpty())
                                        "Yer İmleri (${prefs.quranBookmarks.size})"
                                    else tab.label,
                                    color = if (active) c.onGold else c.textPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (hubTab == QuranHubTab.SURAHS) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Sûre adı veya numarası ara (örn: Yâsîn, Kehf, 36)...", color = c.textSecondary, fontSize = 12.5.sp) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Temizle", tint = c.textSecondary)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = c.gold,
                                unfocusedBorderColor = c.goldBorder,
                                focusedTextColor = c.textPrimary,
                                unfocusedTextColor = c.textPrimary,
                                focusedContainerColor = c.cardBg,
                                unfocusedContainerColor = c.cardBg
                            )
                        )
                    }

                    val normQ = normalizeQuranSearch(searchQuery.trim())
                    val filteredSurahs = if (normQ.isEmpty()) QuranCatalog.surahs else {
                        QuranCatalog.surahs.filter {
                            normalizeQuranSearch(it.nameTr).contains(normQ) ||
                                it.number.toString() == normQ
                        }
                    }

                    items(filteredSurahs, key = { it.number }) { surah ->
                        val shape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(c.cardBg)
                                .border(1.dp, c.goldBorder.copy(alpha = 0.45f), shape)
                                .clickable { openMushafAtMushafPage(resumeMushaf, surah.startPage) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c.gold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${surah.number}", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(surah.nameTr, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                Text(
                                    text = "${surah.revelationPlace} • ${surah.ayahCount} Ayet • Sayfa ${surah.startPage}",
                                    color = c.textSecondary,
                                    fontSize = 11.5.sp
                                )
                            }
                            Text(
                                text = surah.nameAr,
                                color = c.gold,
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (hubTab == QuranHubTab.JUZ) {
                    items(QuranCatalog.juzList, key = { it.number }) { juz ->
                        val shape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(c.cardBg)
                                .border(1.dp, c.goldBorder.copy(alpha = 0.45f), shape)
                                .clickable { openMushafAtMushafPage(resumeMushaf, juz.startPage) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c.gold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${juz.number}", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(juz.nameTr, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Başlangıç: Sayfa ${juz.startPage}", color = c.textSecondary, fontSize = 11.5.sp)
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                        }
                    }
                } else {
                    if (prefs.quranBookmarks.isEmpty()) {
                        item {
                            GoldCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Henüz Yer İmi Eklenmedi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Kur'an okurken üst çubuktaki yer imi ikonuna dokunarak kaldığınız sayfaları kaydedebilirsiniz.",
                                    color = c.textSecondary,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    } else {
                        items(prefs.quranBookmarks, key = { it.id }) { bm ->
                            val bmType = QuranMushafType.entries.firstOrNull { it.key == bm.mushafType } ?: QuranMushafType.KELIME_MEALI
                            val shape = RoundedCornerShape(14.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(c.cardBg)
                                    .border(1.dp, c.goldBorder, shape)
                                    .clickable { openMushafAtMushafPage(bmType, bm.page) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${bm.surahName} Sûresi • Sayfa ${bm.page}", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = "${bmType.title}${if (bm.note.isNotBlank()) " • ${bm.note}" else ""}",
                                        color = c.textSecondary,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Sil", tint = Color(0xFFEF4444))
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
private fun QuranReaderView(
    mushaf: QuranMushafType,
    initialPdfPageIndex: Int,
    prefs: AppPreferences,
    downloadState: QuranDownloadState,
    onStartBackgroundDownload: (QuranMushafType, String) -> Unit,
    onBack: () -> Unit,
    onSwitchMushaf: (QuranMushafType, Int) -> Unit,
    onSaveProgress: (String, Int) -> Unit,
    onMarkReadToday: () -> Unit,
    onAddBookmark: (QuranBookmark) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onSetReadingTheme: (String) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val hasPdf = remember(mushaf) { isMushafAvailable(context, mushaf.assetFileName) }

    DisposableEffect(prefs.quranKeepScreenOn) {
        val window = (context as? Activity)?.window
        if (prefs.quranKeepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var localReady by remember(mushaf, downloadState.completedMushaf) {
        mutableStateOf(hasPdf || isMushafAvailable(context, mushaf.assetFileName))
    }
    val isDownloading = downloadState.isDownloading && downloadState.activeMushaf == mushaf
    val downloadProgress = downloadState.progress
    val downloadedBytes = downloadState.downloadedBytes
    val totalBytes = downloadState.totalBytes
    val downloadError = if (downloadState.activeMushaf == mushaf) downloadState.error else null
    var downloadUrl by remember(mushaf) { mutableStateOf(getSavedMushafUrl(context, mushaf)) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var urlInput by remember(downloadUrl) { mutableStateOf(downloadUrl) }
    val scope = rememberCoroutineScope()

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val dest = File(context.filesDir, mushaf.assetFileName)
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { output -> input.copyTo(output) }
                        }
                        dest.exists() && dest.length() > 1024L
                    }.getOrDefault(false)
                }
                if (ok) {
                    localReady = true
                    Toast.makeText(context, "${mushaf.title} cihaza kaydedildi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "PDF dosyası okunamadı.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (showUrlDialog) {
        AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            containerColor = c.cardBg,
            title = { Text("İndirme Adresini Düzenle", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${mushaf.title} PDF dosyasının web adresini (URL) girin:", color = c.textPrimary, fontSize = 12.5.sp)
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("PDF URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (urlInput.trim().startsWith("http")) {
                            downloadUrl = urlInput.trim()
                            saveMushafUrl(context, mushaf, downloadUrl)
                            showUrlDialog = false
                            Toast.makeText(context, "İndirme adresi güncellendi", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Geçerli bir https:// adresi girin", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showUrlDialog = false }) { Text("İptal", color = c.textSecondary) }
            }
        )
    }

    if (!localReady) {
        ScreenBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                BrandTitleHeader(title = mushaf.title, showBack = true, onBack = onBack)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = c.gold, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("${mushaf.title} İndir (${mushaf.approxSizeLabel})", color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.5.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${mushaf.subtitle}. Bu dosya bir defaya mahsus cihazınıza indirilir ve sonrasında tamamen çevrimdışı (internetsiz) olarak okunur.",
                            color = c.textPrimary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Not: Uygulama ticari amaç gütmez; dosya yalnızca kişisel ibadet ve eğitim amacıyla kendi talebinizle indirilir.",
                            color = c.textSecondary,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp
                        )
                        Spacer(Modifier.height(14.dp))

                        if (isDownloading) {
                            if (downloadProgress >= 0f) {
                                LinearProgressIndicator(
                                    progress = { downloadProgress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = c.gold,
                                    trackColor = c.goldBorder.copy(alpha = 0.25f)
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = c.gold,
                                    trackColor = c.goldBorder.copy(alpha = 0.25f)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            val mbDown = downloadedBytes / (1024f * 1024f)
                            val mbTotal = if (totalBytes > 0) totalBytes / (1024f * 1024f) else 0f
                            Text(
                                text = if (totalBytes > 0) String.format("İndiriliyor: %.1f / %.1f MB (%%%d)", mbDown, mbTotal, (downloadProgress * 100).toInt())
                                else String.format("İndiriliyor: %.1f MB...", mbDown),
                                color = c.gold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Button(
                                onClick = {
                                    onStartBackgroundDownload(mushaf, downloadUrl)
                                    Toast.makeText(context, "İndirme arka planda başladı; diğer bölümlerde dolaşabilirsiniz.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("İndir ve Aç (Çevrimdışı Kullan)", fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, c.goldBorder)
                            ) {
                                Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Cihazdan PDF Seç", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            TextButton(
                                onClick = {
                                    urlInput = downloadUrl
                                    showUrlDialog = true
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(Icons.Filled.Link, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("İndirme Adresini Düzenle", color = c.textSecondary, fontSize = 12.sp)
                            }
                        }

                        if (downloadError != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Hata: $downloadError\nİnternet bağlantınızı kontrol edin veya 'Cihazdan PDF Seç' kullanın.",
                                color = Color(0xFFEF4444),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
        return
    }

    var renderer1 by remember(mushaf) { mutableStateOf<PdfRenderer?>(null) }
    var renderer2 by remember(mushaf) { mutableStateOf<PdfRenderer?>(null) }
    var pfd1 by remember(mushaf) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var pfd2 by remember(mushaf) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var part1Pages by remember(mushaf) { mutableIntStateOf(0) }
    var totalPages by remember(mushaf) { mutableIntStateOf(0) }
    var currentPageIdx by remember(mushaf, initialPdfPageIndex) { mutableIntStateOf(initialPdfPageIndex) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }

    var showJumpDialog by remember { mutableStateOf(false) }
    var showSurahPicker by remember { mutableStateOf(false) }
    var showJuzPicker by remember { mutableStateOf(false) }
    var showBookmarkDialog by remember { mutableStateOf(false) }
    var showStreakDialog by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var surahFilter by remember { mutableStateOf("") }
    var bookmarkNote by remember { mutableStateOf("") }
    var jumpInput by remember { mutableStateOf("") }

    val renderMutex = remember { Mutex() }

    DisposableEffect(mushaf) {
        onDispose {
            runCatching { renderer1?.close() }
            runCatching { renderer2?.close() }
            runCatching { pfd1?.close() }
            runCatching { pfd2?.close() }
        }
    }

    LaunchedEffect(mushaf, localReady) {
        isRendering = true
        val part1Name = mushaf.assetFileName.replace(".pdf", "_1.pdf")
        val part2Name = mushaf.assetFileName.replace(".pdf", "_2.pdf")
        val f1 = ensurePdfFileOnDisk(context, mushaf.assetFileName)
            ?: ensurePdfFileOnDisk(context, part1Name)
        val f2 = ensurePdfFileOnDisk(context, part2Name)

        withContext(Dispatchers.IO) {
            var count1 = 0
            var count2 = 0
            if (f1 != null) {
                runCatching {
                    val fd = ParcelFileDescriptor.open(f1, ParcelFileDescriptor.MODE_READ_ONLY)
                    val r = PdfRenderer(fd)
                    pfd1 = fd
                    renderer1 = r
                    count1 = r.pageCount
                }
            }
            if (f2 != null) {
                runCatching {
                    val fd = ParcelFileDescriptor.open(f2, ParcelFileDescriptor.MODE_READ_ONLY)
                    val r = PdfRenderer(fd)
                    pfd2 = fd
                    renderer2 = r
                    count2 = r.pageCount
                }
            }
            part1Pages = count1
            totalPages = count1 + count2
            currentPageIdx = currentPageIdx.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
        }
    }

    val currentMushafPage = remember(currentPageIdx, totalPages) {
        QuranCatalog.pdfIndexToMushafPage(currentPageIdx, totalPages.coerceAtLeast(1))
    }
    val currentSurah = remember(currentMushafPage) { QuranCatalog.surahForPage(currentMushafPage) }
    val currentJuz = remember(currentMushafPage) { QuranCatalog.juzForPage(currentMushafPage) }

    LaunchedEffect(renderer1, renderer2, currentPageIdx, totalPages) {
        val r1 = renderer1 ?: return@LaunchedEffect
        if (totalPages <= 0) return@LaunchedEffect
        isRendering = true
        val bmp = withContext(Dispatchers.IO) {
            renderMutex.withLock {
                runCatching {
                    val usePart2 = currentPageIdx >= part1Pages && renderer2 != null
                    val targetRenderer = if (usePart2) renderer2!! else r1
                    val localIdx = if (usePart2) (currentPageIdx - part1Pages) else currentPageIdx
                    targetRenderer.openPage(localIdx.coerceIn(0, targetRenderer.pageCount - 1)).use { page ->
                        val targetW = 1440
                        val targetH = (targetW.toFloat() * page.height / page.width.coerceAtLeast(1)).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bitmap)
                        canvas.drawColor(android.graphics.Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }.getOrNull()
            }
        }
        renderedBitmap = bmp
        isRendering = false
        onSaveProgress(mushaf.key, currentMushafPage)
        onMarkReadToday()
    }

    val existingBookmark = remember(prefs.quranBookmarks, mushaf, currentMushafPage) {
        prefs.quranBookmarks.firstOrNull { it.mushafType == mushaf.key && it.page == currentMushafPage }
    }

    val readingTheme = remember(prefs.quranReadingTheme) {
        QuranReadingTheme.entries.firstOrNull { it.key == prefs.quranReadingTheme } ?: QuranReadingTheme.LIGHT
    }

    val pageColorFilter = remember(readingTheme) {
        when (readingTheme) {
            QuranReadingTheme.LIGHT -> null
            QuranReadingTheme.SEPIA -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.95f, 0f, 0f, 0f, 8f,
                        0f, 0.90f, 0f, 0f, 4f,
                        0f, 0f, 0.78f, 0f, -6f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            QuranReadingTheme.DARK -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.92f, 0f, 0f, 0f, 240f,
                        0f, -0.92f, 0f, 0f, 236f,
                        0f, 0f, -0.90f, 0f, 228f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
    }

    // Sûre Seçim Penceresi
    if (showSurahPicker) {
        AlertDialog(
            onDismissRequest = { showSurahPicker = false },
            containerColor = c.cardBg,
            title = { Text("Sûre Seç (114)", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                    OutlinedTextField(
                        value = surahFilter,
                        onValueChange = { surahFilter = it },
                        placeholder = { Text("Sûre ara...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    val q = normalizeQuranSearch(surahFilter.trim())
                    val list = if (q.isEmpty()) QuranCatalog.surahs else QuranCatalog.surahs.filter {
                        normalizeQuranSearch(it.nameTr).contains(q) || it.number.toString() == q
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(list, key = { it.number }) { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (s.number == currentSurah.number) c.gold.copy(alpha = 0.18f) else c.cardElevated)
                                    .clickable {
                                        currentPageIdx = QuranCatalog.mushafPageToPdfIndex(s.startPage, totalPages.coerceAtLeast(1))
                                        showSurahPicker = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${s.number}. ${s.nameTr}", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                                Text("S.${s.startPage}", color = c.gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSurahPicker = false }) { Text("Kapat", color = c.gold) }
            }
        )
    }

    // Cüz Seçim Penceresi
    if (showJuzPicker) {
        AlertDialog(
            onDismissRequest = { showJuzPicker = false },
            containerColor = c.cardBg,
            title = { Text("Cüz Seç (30)", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(QuranCatalog.juzList, key = { it.number }) { j ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (j.number == currentJuz.number) c.gold.copy(alpha = 0.18f) else c.cardElevated)
                                .clickable {
                                    currentPageIdx = QuranCatalog.mushafPageToPdfIndex(j.startPage, totalPages.coerceAtLeast(1))
                                    showJuzPicker = false
                                }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(j.nameTr, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text("S.${j.startPage}", color = c.gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showJuzPicker = false }) { Text("Kapat", color = c.gold) }
            }
        )
    }

    // Okuma Takibi & Depolama Penceresi
    if (showStreakDialog) {
        AlertDialog(
            onDismissRequest = { showStreakDialog = false },
            containerColor = c.cardBg,
            title = { Text("Okuma Takibi & Seçenekler", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aktif Mushaf: ${mushaf.title}", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                    Text("Okuma Serisi: ${prefs.quranStreakDays} gün", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Ekranı Açık Tut", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        Switch(
                            checked = prefs.quranKeepScreenOn,
                            onCheckedChange = onSetKeepScreenOn,
                            colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching { File(context.filesDir, mushaf.assetFileName).delete() }
                            showStreakDialog = false
                            localReady = false
                            Toast.makeText(context, "${mushaf.title} cihazdan silindi.", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("İndirilen Dosyayı Cihazdan Sil", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStreakDialog = false }) { Text("Kapat", color = c.gold) }
            }
        )
    }

    if (showBookmarkDialog) {
        AlertDialog(
            onDismissRequest = { showBookmarkDialog = false },
            containerColor = c.cardBg,
            title = { Text("Yer İmi Ekle", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${mushaf.title} • ${currentSurah.nameTr} Sûresi • Sayfa $currentMushafPage", color = c.textPrimary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = bookmarkNote,
                        onValueChange = { bookmarkNote = it },
                        label = { Text("Not (isteğe bağlı)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val today = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).format(Date())
                        onAddBookmark(
                            QuranBookmark(
                                id = "${mushaf.key}_$currentMushafPage",
                                mushafType = mushaf.key,
                                page = currentMushafPage,
                                surahName = currentSurah.nameTr,
                                note = bookmarkNote.trim(),
                                createdAt = today
                            )
                        )
                        bookmarkNote = ""
                        showBookmarkDialog = false
                        Toast.makeText(context, "Yer imi kaydedildi", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showBookmarkDialog = false }) { Text("İptal", color = c.textSecondary) }
            }
        )
    }

    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            containerColor = c.cardBg,
            title = { Text("Sayfaya Git", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1 ile 604 arasında bir Mushaf sayfa numarası girin:", color = c.textPrimary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = jumpInput,
                        onValueChange = { jumpInput = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Sayfa No (1-604)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = jumpInput.toIntOrNull()
                        if (target != null && target in 1..604) {
                            currentPageIdx = QuranCatalog.mushafPageToPdfIndex(target, totalPages.coerceAtLeast(1))
                            showJumpDialog = false
                            jumpInput = ""
                        } else {
                            Toast.makeText(context, "1 - 604 arası geçerli bir sayfa girin", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Git") }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text("İptal", color = c.textSecondary) }
            }
        )
    }

    var scale by remember(currentPageIdx) { mutableFloatStateOf(1f) }
    var offset by remember(currentPageIdx) { mutableStateOf(Offset.Zero) }
    val isMealMode = mushaf == QuranMushafType.KELIME_MEALI || mushaf == QuranMushafType.TURKCE_MUSHAF

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Görseldeki (image_9c9061.png) Modern Navigasyon Çubuğu (Bilgisayar/Hüsrev/Hafız Osman olmadan)
            if (!isFullscreen) {
                Surface(
                    color = c.cardBg,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Satır 1: Geri + SURE + CÜZ + SAYFA
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.ArrowBack, contentDescription = "Geri", tint = c.gold, modifier = Modifier.size(20.dp))
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.cardElevated)
                                    .border(1.dp, c.goldBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        surahFilter = ""
                                        showSurahPicker = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("SURE: ${currentSurah.number}. ${currentSurah.nameTr}", color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(16.dp))
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.cardElevated)
                                    .border(1.dp, c.goldBorder, RoundedCornerShape(10.dp))
                                    .clickable { showJuzPicker = true }
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Cüz ${currentJuz.number}", color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(15.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.cardElevated)
                                    .border(1.dp, c.goldBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        jumpInput = currentMushafPage.toString()
                                        showJumpDialog = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("S.$currentMushafPage", color = c.gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }

                        // Satır 2: Mushaf | Metin + Meal + 4 Sağ Aksiyon İkonu (Tamamı Ekranda Görünür)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(c.cardElevated)
                                    .border(1.dp, c.goldBorder.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                                    .padding(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(if (!isMealMode) c.gold else Color.Transparent)
                                        .clickable {
                                            if (isMealMode) onSwitchMushaf(QuranMushafType.MEDINE_MUSHAFI, currentMushafPage)
                                        }
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = if (!isMealMode) c.onGold else c.textSecondary, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mushaf", color = if (!isMealMode) c.onGold else c.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(if (isMealMode) c.gold else Color.Transparent)
                                        .clickable {
                                            if (!isMealMode) onSwitchMushaf(QuranMushafType.KELIME_MEALI, currentMushafPage)
                                        }
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Subject, contentDescription = null, tint = if (isMealMode) c.onGold else c.textSecondary, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Metin + Meal", color = if (isMealMode) c.onGold else c.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val nextTheme = when (readingTheme) {
                                            QuranReadingTheme.LIGHT -> QuranReadingTheme.SEPIA
                                            QuranReadingTheme.SEPIA -> QuranReadingTheme.DARK
                                            QuranReadingTheme.DARK -> QuranReadingTheme.LIGHT
                                        }
                                        onSetReadingTheme(nextTheme.key)
                                        Toast.makeText(context, "Okuma Modu: ${nextTheme.label}", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = when (readingTheme) {
                                            QuranReadingTheme.LIGHT -> Icons.Filled.LightMode
                                            QuranReadingTheme.SEPIA -> Icons.Filled.FilterVintage
                                            QuranReadingTheme.DARK -> Icons.Filled.DarkMode
                                        },
                                        contentDescription = "Okuma Modu",
                                        tint = c.gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (existingBookmark != null) {
                                            onRemoveBookmark(existingBookmark.id)
                                            Toast.makeText(context, "Yer imi kaldırıldı", Toast.LENGTH_SHORT).show()
                                        } else {
                                            showBookmarkDialog = true
                                        }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (existingBookmark != null) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Yer İmi",
                                        tint = c.gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { showStreakDialog = true }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Filled.DateRange, contentDescription = "Okuma Takibi", tint = c.gold, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { isFullscreen = true }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Filled.Fullscreen, contentDescription = "Tam Ekran", tint = c.gold, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }

            // PDF Sayfa Alanı (Pinch-to-Zoom + Çift Tıkla Yakınlaş)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        when (readingTheme) {
                            QuranReadingTheme.LIGHT -> Color(0xFFF8FAFC)
                            QuranReadingTheme.SEPIA -> Color(0xFFF3EAD8)
                            QuranReadingTheme.DARK -> Color(0xFF121212)
                        }
                    )
                    .clipToBounds()
                    .pointerInput(currentPageIdx, totalPages) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            var dragX = 0f
                            var isMultiTouch = false
                            do {
                                val event = awaitPointerEvent()
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount >= 2) {
                                    isMultiTouch = true
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()
                                    val newScale = (scale * zoomChange).coerceIn(1f, 4f)
                                    scale = newScale
                                    offset = if (newScale > 1.02f) offset + panChange else Offset.Zero
                                    event.changes.forEach { it.consume() }
                                } else if (pressedCount == 1 && !isMultiTouch) {
                                    val ch = event.changes.first()
                                    val dx = ch.position.x - ch.previousPosition.x
                                    val dy = ch.position.y - ch.previousPosition.y
                                    if (scale > 1.05f) {
                                        offset += Offset(dx, dy)
                                        ch.consume()
                                    } else if (abs(dx) > abs(dy) && abs(dx) > 1f) {
                                        dragX += dx
                                        ch.consume()
                                    }
                                }
                            } while (event.changes.any { it.pressed })

                            if (!isMultiTouch && scale <= 1.05f) {
                                if (dragX < -65f && totalPages > 0 && currentPageIdx < totalPages - 1) {
                                    currentPageIdx++
                                } else if (dragX > 65f && currentPageIdx > 0) {
                                    currentPageIdx--
                                }
                            }
                        }
                    }
                    .pointerInput(currentPageIdx) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.2f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                val bmp = renderedBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Kur'an Sayfası $currentMushafPage",
                        contentScale = ContentScale.Fit,
                        colorFilter = pageColorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }
                if (isRendering) {
                    CircularProgressIndicator(color = c.gold, modifier = Modifier.size(36.dp))
                }
                if (isFullscreen) {
                    SmallFloatingActionButton(
                        onClick = { isFullscreen = false },
                        containerColor = c.cardBg.copy(alpha = 0.85f),
                        contentColor = c.gold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Filled.FullscreenExit, contentDescription = "Tam Ekrandan Çık")
                    }
                }
            }

            // Alt Sayfa Geçiş Çubuğu
            if (!isFullscreen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.cardBg)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (currentPageIdx > 0) currentPageIdx-- },
                        enabled = currentPageIdx > 0,
                        border = BorderStroke(1.dp, c.goldBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = c.gold, modifier = Modifier.size(17.dp))
                        Text("Önceki", color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }

                    Text(
                        text = "${mushaf.title} • $currentMushafPage/604",
                        color = c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedButton(
                        onClick = { if (currentPageIdx < totalPages - 1) currentPageIdx++ },
                        enabled = totalPages > 0 && currentPageIdx < totalPages - 1,
                        border = BorderStroke(1.dp, c.goldBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Sonraki", color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}
