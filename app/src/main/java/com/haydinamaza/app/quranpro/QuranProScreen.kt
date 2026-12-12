package com.haydinamaza.app.quranpro

import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.haydinamaza.app.ui.theme.QuranArabicFontFamily
import kotlin.math.roundToInt

private data class ProPalette(
    val bg: Color,
    val card: Color,
    val accent: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val activeAyahBg: Color
)

private fun paletteFor(theme: QuranReadingTheme): ProPalette = when (theme) {
    QuranReadingTheme.LIGHT -> ProPalette(
        bg = Color(0xFFFBF8F1),
        card = Color(0xFFFFFFFF),
        accent = Color(0xFF102040),
        onAccent = Color(0xFFD4AF37),
        textPrimary = Color(0xFF102040),
        textSecondary = Color(0xFF4B5563),
        border = Color(0xFFD4AF37).copy(alpha = 0.45f),
        activeAyahBg = Color(0xFFFEF3C7)
    )
    QuranReadingTheme.SEPIA -> ProPalette(
        bg = Color(0xFFF4ECD8),
        card = Color(0xFFFAF3E3),
        accent = Color(0xFF9A6B16),
        onAccent = Color.White,
        textPrimary = Color(0xFF2D241E),
        textSecondary = Color(0xFF6B5B4F),
        border = Color(0xFFD4AF37).copy(alpha = 0.50f),
        activeAyahBg = Color(0xFFEDE0C8)
    )
    QuranReadingTheme.NIGHT -> ProPalette(
        bg = Color(0xFF0A1429),
        card = Color(0xFF101D38),
        accent = Color(0xFFD4AF37),
        onAccent = Color(0xFF0A1429),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8),
        border = Color(0xFFD4AF37).copy(alpha = 0.45f),
        activeAyahBg = Color(0xFF172B52)
    )
}

private enum class ProTab(val label: String) {
    HOME("Ana Sayfa"),
    SURAHS("Sureler"),
    BOOKMARKS("Yer İmleri"),
    SETTINGS("Ayarlar")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranProScreen(
    onBackToApp: () -> Unit,
    vm: QuranProViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val pal = paletteFor(state.settings.theme)
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(ProTab.HOME) }
    var isMushafMode by remember { mutableStateOf(false) }
    var showReaderSettings by remember { mutableStateOf(false) }

    // Keep Screen On & Mushaf Landscape Orientation support
    val activity = context as? Activity
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isFullscreenMushaf = isMushafMode && isLandscape && state.activeSurah != null
    DisposableEffect(isMushafMode, state.activeSurah) {
        if (isMushafMode && state.activeSurah != null) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    DisposableEffect(isFullscreenMushaf) {
        val window = activity?.window
        if (window != null && isFullscreenMushaf) {
            val ctrl = WindowCompat.getInsetsController(window, window.decorView)
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (window != null) {
                val ctrl = WindowCompat.getInsetsController(window, window.decorView)
                ctrl.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    DisposableEffect(state.activeSurah, state.settings.keepScreenOn) {
        if (state.activeSurah != null && state.settings.keepScreenOn) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(state.activeSurah) {
        if (state.activeSurah == null) showReaderSettings = false
    }

    BackHandler(enabled = showReaderSettings) {
        showReaderSettings = false
    }

    BackHandler(enabled = !showReaderSettings && state.activeSurah != null) {
        vm.closeSurah()
    }

    Scaffold(
        containerColor = pal.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (state.activeSurah == null && !isFullscreenMushaf) {
                Surface(
                    color = pal.card,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val tint = if (selected) pal.accent else pal.textSecondary
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) pal.accent.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable { activeTab = tab },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = when (tab) {
                                        ProTab.HOME -> Icons.Filled.Home
                                        ProTab.SURAHS -> Icons.Filled.MenuBook
                                        ProTab.BOOKMARKS -> Icons.Filled.Bookmark
                                        ProTab.SETTINGS -> Icons.Filled.Settings
                                    },
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.height(1.dp))
                                Text(
                                    text = tab.label,
                                    color = tint,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            val activeSurah = state.activeSurah
            if (activeSurah != null) {
                if (showReaderSettings) {
                    QuranProSettingsTab(
                        settings = state.settings,
                        pal = pal,
                        onUpdate = { fn -> vm.updateSettings(fn) },
                        onBack = { showReaderSettings = false }
                    )
                } else {
                    QuranProReaderView(
                        bundle = activeSurah,
                        state = state,
                        pal = pal,
                        isMushafMode = isMushafMode,
                        onToggleMode = { isMushafMode = !isMushafMode },
                        onBack = { vm.closeSurah() },
                        onOpenSettings = {
                            showReaderSettings = true
                        },
                        vm = vm
                    )
                }
            } else {
                when (activeTab) {
                    ProTab.HOME -> QuranProHomeTab(
                        state = state,
                        pal = pal,
                        onBackToApp = onBackToApp,
                        onContinueReading = { vm.openSurah(state.lastRead.surahNumber, state.lastRead.ayahNumber) },
                        onOpenSurah = { num -> vm.openSurah(num, 1) },
                        vm = vm
                    )
                    ProTab.SURAHS -> QuranProSurahsTab(
                        state = state,
                        pal = pal,
                        onBackToApp = onBackToApp,
                        onOpenSurah = { num, ayah -> vm.openSurah(num, ayah) },
                        onSearch = { q -> vm.search(q) }
                    )
                    ProTab.BOOKMARKS -> QuranProBookmarksTab(
                        state = state,
                        pal = pal,
                        onOpenBookmark = { bm -> vm.openSurah(bm.surahNumber, bm.ayahNumber) },
                        onDeleteBookmark = { id -> vm.removeBookmark(id) }
                    )
                    ProTab.SETTINGS -> QuranProSettingsTab(
                        settings = state.settings,
                        pal = pal,
                        onUpdate = { fn -> vm.updateSettings(fn) }
                    )
                }
            }

            if (state.isLoadingSurah) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = pal.accent)
                }
            }
        }
    }
}

@Composable
private fun QuranProHomeTab(
    state: QuranProUiState,
    pal: ProPalette,
    onBackToApp: () -> Unit,
    onContinueReading: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    vm: QuranProViewModel
) {
    val context = LocalContext.current
    var showHatimDialog by remember { mutableStateOf(false) }
    var showPageTrackerDialog by remember { mutableStateOf(false) }

    if (showHatimDialog) {
        var planName by remember { mutableStateOf(state.hatim.title) }
        var dailyPages by remember { mutableStateOf(state.hatim.dailyTargetPages.toString()) }
        AlertDialog(
            onDismissRequest = { showHatimDialog = false },
            containerColor = pal.card,
            title = { Text("Hatim Planı Oluştur", color = pal.accent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = planName, onValueChange = { planName = it }, label = { Text("Plan Adı") }, singleLine = true)
                    OutlinedTextField(value = dailyPages, onValueChange = { dailyPages = it.filter { ch -> ch.isDigit() }.take(3) }, label = { Text("Günlük Sayfa Hedefi") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("30 Günde Hatim" to 20, "Günde 5 Sayfa" to 5).forEach { (t, p) ->
                            OutlinedButton(onClick = { planName = t; dailyPages = p.toString() }, modifier = Modifier.weight(1f)) {
                                Text(t, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.updateHatimGoal(planName.ifBlank { "Kişisel Hatim" }, dailyPages.toIntOrNull() ?: 20)
                        showHatimDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.onAccent)
                ) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showHatimDialog = false }) { Text("İptal") } }
        )
    }

    if (showPageTrackerDialog) {
        var tabJuz by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showPageTrackerDialog = false },
            containerColor = pal.card,
            title = { Text("Sayfa / Cüz Okundu İşaretle", color = pal.accent, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 380.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !tabJuz, onClick = { tabJuz = false }, label = { Text("Sayfalar (1-604)") })
                        FilterChip(selected = tabJuz, onClick = { tabJuz = true }, label = { Text("Cüzler (1-30)") })
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (tabJuz) {
                            items((1..30).chunked(5)) { rowJuz ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowJuz.forEach { j ->
                                        val done = j in state.hatim.readJuzs
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (done) pal.accent else pal.bg)
                                                .border(1.dp, pal.border, RoundedCornerShape(8.dp))
                                                .clickable { vm.toggleHatimJuz(j) }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("$j", color = if (done) pal.onAccent else pal.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        } else {
                            items((1..604).chunked(6)) { rowPages ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowPages.forEach { p ->
                                        val done = p in state.hatim.readPages
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (done) pal.accent else pal.bg)
                                                .border(0.8.dp, pal.border, RoundedCornerShape(6.dp))
                                                .clickable { vm.toggleHatimPage(p) }
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("$p", color = if (done) pal.onAccent else pal.textPrimary, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    repeat(6 - rowPages.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showPageTrackerDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.onAccent)) { Text("Tamam") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBackToApp) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Mustakim'e Dön", tint = pal.accent)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kur'ân-ı Kerîm", color = pal.accent, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
            }
        }

        // Kaldığın Yerden Devam Et
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = pal.accent),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onContinueReading)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kaldığın Yerden Devam Et", color = pal.onAccent.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("${state.lastRead.surahName} Sûresi", color = pal.onAccent, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${state.lastRead.ayahNumber}. Ayet • Sayfa ${state.lastRead.page}", color = pal.onAccent.copy(alpha = 0.9f), fontSize = 12.5.sp)
                    }
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(pal.onAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = pal.onAccent, modifier = Modifier.size(26.dp))
                    }
                }
            }
        }

        // Hatim & Okuma İstatistikleri
        item {
            val pct = (state.hatim.readPages.size / 604f).coerceIn(0f, 1f)
            Card(
                colors = CardDefaults.cardColors(containerColor = pal.card),
                border = BorderStroke(1.dp, pal.border),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val sw = 7.dp.toPx()
                                drawArc(color = pal.border, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(sw))
                                drawArc(color = pal.accent, startAngle = -90f, sweepAngle = pct * 360f, useCenter = false, style = Stroke(sw, cap = StrokeCap.Round))
                            }
                            Text("%${(pct * 100).roundToInt()}", color = pal.accent, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.hatim.title, color = pal.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${state.hatim.readPages.size} / 604 Sayfa • ${state.hatim.streakDays} Gün Seri", color = pal.textSecondary, fontSize = 12.sp)
                            Text("Günlük Hedef: ${state.hatim.todayPagesRead} / ${state.hatim.dailyTargetPages} sayfa", color = pal.accent, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (state.hatim.todayPagesRead.toFloat() / state.hatim.dailyTargetPages.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = pal.accent,
                        trackColor = pal.border
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { showPageTrackerDialog = true }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, pal.accent)) {
                            Text("Sayfa / Cüz İşaretle", color = pal.accent, fontSize = 11.5.sp)
                        }
                        OutlinedButton(onClick = { showHatimDialog = true }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, pal.border)) {
                            Text("Planı Düzenle", color = pal.textPrimary, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }

        // Günün Ayeti
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = pal.card),
                border = BorderStroke(1.dp, pal.border),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Günün Ayeti • Ra'd, 28", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ\nBilesiniz ki, kalpler ancak Allah'ı zikretmekle huzur bulur. (Ra'd, 28)")
                            }
                            context.startActivity(Intent.createChooser(share, "Ayeti Paylaş"))
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Paylaş", tint = pal.accent, modifier = Modifier.size(19.dp))
                        }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
                            fontFamily = QuranArabicFontFamily,
                            fontSize = 23.sp,
                            color = pal.textPrimary,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Bilesiniz ki, kalpler ancak Allah'ı zikretmekle huzur bulur.", color = pal.textSecondary, fontSize = 13.5.sp)
                }
            }
        }

        // Okuma Ayraçları & Hızlı Sure Geçişleri
        item {
            Text("Okuma Ayraçları & Hızlı Geçiş", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.markers.forEach { m ->
                    AssistChip(
                        onClick = { vm.openSurah(m.surahNumber, m.ayahNumber) },
                        label = { Text("${m.title}: ${m.surahName} ${m.ayahNumber}", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null, tint = pal.accent, modifier = Modifier.size(16.dp)) }
                    )
                }
                listOf(1 to "Fâtiha", 18 to "Kehf", 36 to "Yâsîn", 67 to "Mülk", 112 to "İhlâs").forEach { (num, name) ->
                    AssistChip(
                        onClick = { onOpenSurah(num) },
                        label = { Text("$num. $name", fontSize = 12.sp) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranProSurahsTab(
    state: QuranProUiState,
    pal: ProPalette,
    onBackToApp: () -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onSearch: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Sureler, 1 = Cüzler
    var query by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackToApp) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = pal.accent)
            }
            Text("Sureler ve Cüzler", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                if (it.trim().length >= 3) onSearch(it)
            },
            placeholder = { Text("Sure veya ayet ara (Türkçe / Arapça)...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = pal.accent) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, contentDescription = "Temizle") }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text("Sureler (114)") })
            FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text("Cüzler (30)") })
        }

        if (query.trim().length >= 3 && state.searchResults.isNotEmpty()) {
            Text("Ayet Arama Sonuçları (${state.searchResults.size})", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.padding(vertical = 4.dp))
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.searchResults) { hit ->
                    val parts = hit.tafsirText.split(":")
                    val sNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                    val sName = parts.getOrNull(1) ?: "Sure"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = pal.card),
                        border = BorderStroke(1.dp, pal.border),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(sNum, hit.numberInSurah) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("$sName • ${hit.numberInSurah}. Ayet", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            if (hit.text.isNotBlank()) {
                                Text(hit.text, fontFamily = QuranArabicFontFamily, fontSize = 18.sp, color = pal.textPrimary, maxLines = 2)
                            }
                            if (hit.mealText.isNotBlank()) {
                                Text(hit.mealText, color = pal.textSecondary, fontSize = 12.5.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        } else if (subTab == 0) {
            val filtered = remember(state.surahs, query) {
                if (query.isBlank()) state.surahs
                else state.surahs.filter {
                    it.turkishName.contains(query, ignoreCase = true) ||
                        it.englishName.contains(query, ignoreCase = true) ||
                        it.number.toString() == query.trim()
                }
            }
            if (state.isLoadingSurahs && filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = pal.accent)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(filtered, key = { it.number }) { s ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = pal.card),
                            border = BorderStroke(1.dp, pal.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(s.number, 1) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(pal.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${s.number}", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.turkishName, color = pal.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("${s.revelationTurkish} • ${s.numberOfAyahs} Ayet", color = pal.textSecondary, fontSize = 11.5.sp)
                                }
                                Text(s.name, fontFamily = QuranArabicFontFamily, fontSize = 19.sp, color = pal.accent)
                            }
                        }
                    }
                }
            }
        } else {
            val juzStartSurahs = listOf(1, 2, 2, 3, 4, 4, 5, 6, 7, 8, 9, 11, 12, 15, 17, 18, 21, 23, 25, 27, 29, 33, 36, 39, 41, 46, 51, 58, 67, 78)
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items((1..30).toList()) { juz ->
                    val sNum = juzStartSurahs[juz - 1]
                    val sName = TURKISH_SURAH_NAMES[sNum - 1]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = pal.card),
                        border = BorderStroke(1.dp, pal.border),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(sNum, 1) }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("$juz. Cüz", color = pal.accent, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            Text("Başlangıç: $sName", color = pal.textSecondary, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuranProReaderView(
    bundle: CachedSurahBundle,
    state: QuranProUiState,
    pal: ProPalette,
    isMushafMode: Boolean,
    onToggleMode: () -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    vm: QuranProViewModel
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var sheetAyah by remember { mutableStateOf<AyahItem?>(null) }
    var tafsirAyah by remember { mutableStateOf<AyahItem?>(null) }
    var wordAnalysis by remember { mutableStateOf<Pair<String, Triple<String, String, String>>?>(null) }
    var shareTemplateAyah by remember { mutableStateOf<AyahItem?>(null) }
    var showNoteDialogAyah by remember { mutableStateOf<AyahItem?>(null) }
    var showRepeatDialogAyah by remember { mutableStateOf<AyahItem?>(null) }
    val isLandscapeReader = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isMushafLandscape = isMushafMode && isLandscapeReader
    var showLandscapeControls by remember { mutableStateOf(false) }
    LaunchedEffect(showLandscapeControls, isMushafLandscape) {
        if (isMushafLandscape && showLandscapeControls) {
            kotlinx.coroutines.delay(4500L)
            showLandscapeControls = false
        }
    }
    LaunchedEffect(listState.isScrollInProgress, isMushafLandscape) {
        if (isMushafLandscape && listState.isScrollInProgress) {
            showLandscapeControls = true
        }
    }

    val mushafPages = remember(bundle.ayahs) { bundle.ayahs.groupBy { it.page }.entries.toList() }

    // Auto-scroll when playing ayah changes (supports both Mushaf pages and List mode)
    LaunchedEffect(state.playingAyahNumberInSurah, isMushafMode) {
        val target = state.playingAyahNumberInSurah ?: return@LaunchedEffect
        if (isMushafMode) {
            val pageIdx = mushafPages.indexOfFirst { (_, pageAyahs) ->
                pageAyahs.any { it.numberInSurah == target }
            }
            if (pageIdx >= 0) {
                listState.animateScrollToItem(pageIdx)
            }
        } else {
            val idx = bundle.ayahs.indexOfFirst { it.numberInSurah == target }
            if (idx >= 0) {
                listState.animateScrollToItem(idx)
            }
        }
    }

    if (wordAnalysis != null) {
        val (word, info) = wordAnalysis!!
        AlertDialog(
            onDismissRequest = { wordAnalysis = null },
            containerColor = pal.card,
            title = { Text(word, fontFamily = QuranArabicFontFamily, fontSize = 26.sp, color = pal.accent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Okunuşu: ${info.first}", color = pal.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Kök / Yapı: ${info.second}", color = pal.accent, fontSize = 13.sp)
                    Text("Anlam: ${info.third}", color = pal.textSecondary, fontSize = 13.5.sp)
                }
            },
            confirmButton = {
                Button(onClick = { wordAnalysis = null }, colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.onAccent)) { Text("Kapat") }
            }
        )
    }

    if (tafsirAyah != null) {
        ModalBottomSheet(onDismissRequest = { tafsirAyah = null }, containerColor = pal.card) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp).verticalScroll(rememberScrollState())) {
                Text("${bundle.meta.turkishName} • ${tafsirAyah!!.numberInSurah}. Ayet Tefsiri", color = pal.accent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Spacer(Modifier.height(10.dp))
                Text(tafsirAyah!!.tafsirText, color = pal.textPrimary, fontSize = 14.5.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (shareTemplateAyah != null) {
        AlertDialog(
            onDismissRequest = { shareTemplateAyah = null },
            containerColor = pal.card,
            title = { Text("Görsel Ayet Kartı Şablonu Seçin", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Zümrüt & Altın (Gece)",
                        "Lacivert & Altın (Mustakim)",
                        "Krem Kağıt & Zümrüt",
                        "Osmanlı Bordo & Altın"
                    ).forEachIndexed { idx, label ->
                        OutlinedButton(
                            onClick = {
                                val a = shareTemplateAyah!!
                                shareTemplateAyah = null
                                vm.shareVisualAyahCard(a, bundle.meta.turkishName, idx)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, pal.accent)
                        ) { Text(label, color = pal.textPrimary) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { shareTemplateAyah = null }) { Text("Kapat") } }
        )
    }

    if (showNoteDialogAyah != null) {
        val a = showNoteDialogAyah!!
        var folder by remember { mutableStateOf("Dua Ayetleri") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteDialogAyah = null },
            containerColor = pal.card,
            title = { Text("Yer İmi & Tefekkür Notu", color = pal.accent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("Dua Ayetleri", "Sabır", "Ezberlenecekler").forEach { f ->
                            FilterChip(selected = folder == f, onClick = { folder = f }, label = { Text(f, fontSize = 11.5.sp) })
                        }
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Kişisel Notunuz") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.addOrUpdateBookmark(a, folder, note)
                        Toast.makeText(context, "Yer imine kaydedildi", Toast.LENGTH_SHORT).show()
                        showNoteDialogAyah = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.onAccent)
                ) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showNoteDialogAyah = null }) { Text("İptal") } }
        )
    }

    if (showRepeatDialogAyah != null) {
        val a = showRepeatDialogAyah!!
        var endAyah by remember { mutableStateOf(a.numberInSurah.toString()) }
        var reps by remember { mutableIntStateOf(3) }
        AlertDialog(
            onDismissRequest = { showRepeatDialogAyah = null },
            containerColor = pal.card,
            title = { Text("Ezber / Tekrar Modu", color = pal.accent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Başlangıç Ayeti: ${a.numberInSurah}", color = pal.textPrimary, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = endAyah,
                        onValueChange = { endAyah = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Bitiş Ayeti (ör. ${a.numberInSurah + 4})") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(3 to "3x", 5 to "5x", 10 to "10x", -1 to "∞").forEach { (r, lbl) ->
                            FilterChip(selected = reps == r, onClick = { reps = r }, label = { Text(lbl) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val endNum = (endAyah.toIntOrNull() ?: a.numberInSurah).coerceIn(a.numberInSurah, bundle.meta.numberOfAyahs)
                        vm.setMemorizeRepeat(a.numberInSurah, endNum, reps)
                        showRepeatDialogAyah = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.onAccent)
                ) { Text("Başlat") }
            },
            dismissButton = { TextButton(onClick = { showRepeatDialogAyah = null }) { Text("İptal") } }
        )
    }

    if (sheetAyah != null) {
        val a = sheetAyah!!
        ModalBottomSheet(onDismissRequest = { sheetAyah = null }, containerColor = pal.card) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${bundle.meta.turkishName} • ${a.numberInSurah}. Ayet", color = pal.accent, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                HorizontalDivider(color = pal.border, modifier = Modifier.padding(vertical = 6.dp))
                SheetActionRow(Icons.Filled.VolumeUp, "Ayeti Sesli Dinle", pal) { vm.playAyah(a.numberInSurah); sheetAyah = null }
                SheetActionRow(Icons.Filled.Repeat, "Ezber / Tekrar Modu (3x / 5x / ∞)", pal) { showRepeatDialogAyah = a; sheetAyah = null }
                SheetActionRow(Icons.Filled.MenuBook, "Tefsir Oku", pal) { tafsirAyah = a; sheetAyah = null }
                SheetActionRow(Icons.Filled.BookmarkAdd, "Yer İmine & Not Ekle", pal) { showNoteDialogAyah = a; sheetAyah = null }
                SheetActionRow(Icons.Filled.Image, "Görsel Olarak Paylaş", pal) { shareTemplateAyah = a; sheetAyah = null }
                SheetActionRow(Icons.Filled.ContentCopy, "Kopyala", pal) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Ayet", "${a.text}\n${a.mealText}\n(${bundle.meta.turkishName}, ${a.numberInSurah})"))
                    Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show()
                    sheetAyah = null
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar (yatay Mushaf modunda gizli; dokununca/kaydırınca açılır)
        if (!isMushafLandscape) {
        Row(
            modifier = Modifier.fillMaxWidth().background(pal.card).padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = pal.accent) }
            Column(modifier = Modifier.weight(1f)) {
                Text(bundle.meta.turkishName, color = pal.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("${bundle.meta.revelationTurkish} • ${bundle.meta.numberOfAyahs} Ayet", color = pal.textSecondary, fontSize = 11.sp)
            }
            TextButton(onClick = onToggleMode) {
                Text(if (isMushafMode) "Liste Modu" else "Mushaf Modu", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            IconButton(onClick = onOpenSettings) { Icon(Icons.Filled.Settings, contentDescription = "Ayarlar", tint = pal.accent) }
        }

        if (state.settings.tecvidEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth().background(pal.card).padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("● İdgam/Şedde", color = Color(0xFF16A34A), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                Text("● İhfa/Sakin", color = Color(0xFFEA580C), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                Text("● Kalkale", color = Color(0xFF2563EB), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                Text("● Med", color = Color(0xFFDC2626), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        }

        if (isMushafMode) {
            // Tam Mushaf Sayfa Modu (RTL Arabic flow; yatayda tam ekran + hafif şeffaf araçlar)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { if (isMushafLandscape) showLandscapeControls = !showLandscapeControls }.padding(horizontal = if (isLandscapeReader) 0.dp else 12.dp),
                    contentPadding = PaddingValues(top = if (isLandscapeReader) 0.dp else 8.dp, bottom = if (isLandscapeReader) 0.dp else 8.dp)
                ) {
                    mushafPages.forEach { (pageNo, pageAyahs) ->
                        item(key = "page_$pageNo") {
                            val pageHasActiveAyah = state.playingAyahNumberInSurah != null &&
                                pageAyahs.any { it.numberInSurah == state.playingAyahNumberInSurah }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = pal.card),
                                border = BorderStroke(if (pageHasActiveAyah) 1.5.dp else 1.dp, if (pageHasActiveAyah) pal.accent else pal.border),
                                shape = RoundedCornerShape(if (isLandscapeReader) 0.dp else 16.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = if (isLandscapeReader) 0.dp else 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = if (isLandscapeReader) 8.dp else 12.dp, vertical = if (isLandscapeReader) 6.dp else 14.dp)) {
                                    Text("Sayfa $pageNo", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(Modifier.height(8.dp))
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        val combined = buildAnnotatedString {
                                            pageAyahs.forEach { a ->
                                                val isPlayingAyah = state.playingAyahNumberInSurah == a.numberInSurah
                                                val activeStyle = if (isPlayingAyah) {
                                                    androidx.compose.ui.text.SpanStyle(
                                                        background = pal.activeAyahBg,
                                                        color = pal.accent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                } else {
                                                    androidx.compose.ui.text.SpanStyle()
                                                }
                                                pushStyle(activeStyle)
                                                if (state.settings.tecvidEnabled) {
                                                    append(QuranProRepository.applyTecvidColors(a.text))
                                                } else {
                                                    append(a.text)
                                                }
                                                append(" ﴿${a.numberInSurah}﴾ ")
                                                pop()
                                            }
                                        }
                                        Text(
                                            text = combined,
                                            fontFamily = QuranArabicFontFamily,
                                            fontSize = state.settings.arabicFontSizeSp.sp,
                                            lineHeight = (state.settings.arabicFontSizeSp * 1.7f).sp,
                                            color = pal.textPrimary,
                                            textAlign = TextAlign.Justify,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

            }
        } else {
            // Ayet + Meal Liste Modu
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bundle.ayahs, key = { it.numberInSurah }) { ayah ->
                    val isActive = state.playingAyahNumberInSurah == ayah.numberInSurah
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isActive) pal.activeAyahBg else pal.card),
                        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) pal.accent else pal.border),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().clickable { sheetAyah = ayah }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(30.dp).clip(CircleShape).background(pal.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${ayah.numberInSurah}", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Sayfa ${ayah.page} • Cüz ${ayah.juz}", color = pal.textSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { vm.playAyah(ayah.numberInSurah) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Dinle", tint = pal.accent, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { sheetAyah = ayah }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = "Seçenekler", tint = pal.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                val styled = if (state.settings.tecvidEnabled) {
                                    QuranProRepository.applyTecvidColors(ayah.text)
                                } else {
                                    buildAnnotatedString { append(ayah.text) }
                                }
                                @Suppress("DEPRECATION")
                                ClickableText(
                                    text = styled,
                                    style = TextStyle(
                                        fontFamily = QuranArabicFontFamily,
                                        fontSize = state.settings.arabicFontSizeSp.sp,
                                        lineHeight = (state.settings.arabicFontSizeSp * 1.75f).sp,
                                        color = pal.textPrimary,
                                        textAlign = TextAlign.Right
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { offset ->
                                        val before = ayah.text.substring(0, offset.coerceAtMost(ayah.text.length))
                                        val after = ayah.text.substring(offset.coerceAtMost(ayah.text.length))
                                        val wStart = before.lastIndexOf(' ').let { if (it < 0) 0 else it + 1 }
                                        val wEnd = after.indexOf(' ').let { if (it < 0) ayah.text.length else offset + it }
                                        val tappedWord = ayah.text.substring(wStart, wEnd).trim()
                                        if (tappedWord.isNotBlank()) {
                                            wordAnalysis = tappedWord to QuranProRepository.analyzeArabicWord(tappedWord)
                                        }
                                    }
                                )
                            }
                            if (state.settings.showMeal && ayah.mealText.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = ayah.mealText,
                                    color = pal.textSecondary,
                                    fontSize = state.settings.mealFontSizeSp.sp,
                                    lineHeight = (state.settings.mealFontSizeSp * 1.4f).sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mini Media3 Audio Player Bar (yatay Mushaf modunda sabit kalmaz)
        if (!isMushafLandscape) {
        Surface(color = pal.card, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { vm.playPrevAyah() }) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Önceki Ayet", tint = pal.accent)
                }
                IconButton(onClick = { vm.togglePlayPause() }) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = "Oynat/Duraklat",
                        tint = pal.accent,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(onClick = { vm.playNextAyah() }) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Sonraki Ayet", tint = pal.accent)
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text(
                        text = if (state.playingAyahNumberInSurah != null) "${bundle.meta.turkishName} • ${state.playingAyahNumberInSurah}. Ayet" else "Dinlemek için oynatın",
                        color = pal.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(state.settings.reciter.label, color = pal.textSecondary, fontSize = 10.5.sp, maxLines = 1)
                }
                TextButton(onClick = {
                    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
                    val nextIdx = (speeds.indexOf(state.playbackSpeed) + 1) % speeds.size
                    vm.setPlaybackSpeed(speeds[nextIdx])
                }) {
                    Text("${state.playbackSpeed}x", color = pal.accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }
        }
    }
    if (isMushafLandscape && showLandscapeControls) {
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(pal.card.copy(alpha = 0.78f))
                .border(1.dp, pal.border.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = pal.accent)
            }
            Text(
                "${bundle.meta.turkishName} • Mushaf",
                color = pal.accent,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val next = (state.settings.arabicFontSizeSp - 2f).coerceAtLeast(18f)
                    vm.updateSettings { it.copy(arabicFontSizeSp = next) }
                },
                modifier = Modifier.size(32.dp)
            ) { Text("A-", color = pal.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            IconButton(
                onClick = {
                    val next = (state.settings.arabicFontSizeSp + 2f).coerceAtMost(42f)
                    vm.updateSettings { it.copy(arabicFontSizeSp = next) }
                },
                modifier = Modifier.size(32.dp)
            ) { Text("A+", color = pal.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            TextButton(onClick = onToggleMode, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("Liste", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = "Ayarlar", tint = pal.accent, modifier = Modifier.size(18.dp))
            }
        }
        Surface(
            color = pal.card.copy(alpha = 0.78f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, pal.border.copy(alpha = 0.7f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { vm.playPrevAyah() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Önceki Ayet", tint = pal.accent)
                }
                IconButton(onClick = { vm.togglePlayPause() }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = "Oynat/Duraklat",
                        tint = pal.accent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                IconButton(onClick = { vm.playNextAyah() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Sonraki Ayet", tint = pal.accent)
                }
                Text(
                    text = if (state.playingAyahNumberInSurah != null) "${bundle.meta.turkishName} • ${state.playingAyahNumberInSurah}. Ayet" else state.settings.reciter.label,
                    color = pal.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                )
                TextButton(onClick = {
                    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
                    val nextIdx = (speeds.indexOf(state.playbackSpeed) + 1) % speeds.size
                    vm.setPlaybackSpeed(speeds[nextIdx])
                }) {
                    Text("${state.playbackSpeed}x", color = pal.accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }
    }
    }
}

@Composable
private fun SheetActionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, pal: ProPalette, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = pal.accent, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = pal.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun QuranProBookmarksTab(
    state: QuranProUiState,
    pal: ProPalette,
    onOpenBookmark: (ProBookmark) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    var selectedFolder by remember { mutableStateOf("Tümü") }
    val folders = remember(state.bookmarks) {
        listOf("Tümü", "Dua Ayetleri", "Sabır", "Ezberlenecekler") + state.bookmarks.map { it.folder }.distinct().filterNot { it in listOf("Dua Ayetleri", "Sabır", "Ezberlenecekler") }
    }
    val filtered = remember(state.bookmarks, selectedFolder) {
        if (selectedFolder == "Tümü") state.bookmarks else state.bookmarks.filter { it.folder == selectedFolder }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Yer İmleri ve Notlar", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            folders.forEach { f ->
                FilterChip(selected = selectedFolder == f, onClick = { selectedFolder = f }, label = { Text(f, fontSize = 11.5.sp) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Bu klasörde henüz yer imi yok.", color = pal.textSecondary, fontSize = 13.5.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { bm ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = pal.card),
                        border = BorderStroke(1.dp, pal.border),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenBookmark(bm) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${bm.surahName} • ${bm.ayahNumber}. Ayet (${bm.folder})", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onDeleteBookmark(bm.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Sil", tint = pal.textSecondary, modifier = Modifier.size(17.dp))
                                }
                            }
                            Text(bm.mealText, color = pal.textPrimary, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (bm.note.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text("Not: ${bm.note}", color = pal.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranProSettingsTab(
    settings: QuranProSettings,
    pal: ProPalette,
    onUpdate: ((QuranProSettings) -> QuranProSettings) -> Unit,
    onBack: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri Dön", tint = pal.accent)
                }
            }
            Text("Okuma ve Oynatıcı Ayarları", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = pal.card), border = BorderStroke(1.dp, pal.border)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Okuma Teması", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuranReadingTheme.entries.forEach { t ->
                        FilterChip(
                            selected = settings.theme == t,
                            onClick = { onUpdate { it.copy(theme = t) } },
                            label = { Text(t.label, fontSize = 11.5.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Arapça Yazı Boyutu: ${settings.arabicFontSizeSp.toInt()} sp", color = pal.textPrimary, fontSize = 13.sp)
                Slider(value = settings.arabicFontSizeSp, onValueChange = { v -> onUpdate { it.copy(arabicFontSizeSp = v) } }, valueRange = 20f..38f)

                Text("Meal Yazı Boyutu: ${settings.mealFontSizeSp.toInt()} sp", color = pal.textPrimary, fontSize = 13.sp)
                Slider(value = settings.mealFontSizeSp, onValueChange = { v -> onUpdate { it.copy(mealFontSizeSp = v) } }, valueRange = 12f..22f)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Türkçe Meali Göster", color = pal.textPrimary, modifier = Modifier.weight(1f))
                    Switch(checked = settings.showMeal, onCheckedChange = { v -> onUpdate { it.copy(showMeal = v) } })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tecvid Renklendirme Modu", color = pal.textPrimary, modifier = Modifier.weight(1f))
                    Switch(checked = settings.tecvidEnabled, onCheckedChange = { v -> onUpdate { it.copy(tecvidEnabled = v) } })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Okurken Ekranı Açık Tut", color = pal.textPrimary, modifier = Modifier.weight(1f))
                    Switch(checked = settings.keepScreenOn, onCheckedChange = { v -> onUpdate { it.copy(keepScreenOn = v) } })
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = pal.card), border = BorderStroke(1.dp, pal.border)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tercih Edilen Meal", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                MealEditionOption.entries.forEach { m ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onUpdate { it.copy(mealEdition = m) } }) {
                        RadioButton(selected = settings.mealEdition == m, onClick = { onUpdate { it.copy(mealEdition = m) } })
                        Text(m.label, color = pal.textPrimary, fontSize = 13.5.sp)
                    }
                }
                HorizontalDivider(color = pal.border, modifier = Modifier.padding(vertical = 4.dp))
                Text("Hafız (Kari) Seçimi", color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                ReciterOption.entries.forEach { r ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onUpdate { it.copy(reciter = r) } }) {
                        RadioButton(selected = settings.reciter == r, onClick = { onUpdate { it.copy(reciter = r) } })
                        Text(r.label, color = pal.textPrimary, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}
