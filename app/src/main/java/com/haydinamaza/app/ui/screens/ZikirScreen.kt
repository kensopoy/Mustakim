package com.haydinamaza.app.ui.screens

import android.app.Activity
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.media.AudioAttributes
import android.media.SoundPool
import android.view.WindowManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.haydinamaza.app.R
import com.haydinamaza.app.data.ZikirCatalog
import com.haydinamaza.app.data.ZikirCategory
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.ZikirmatikStyle
import com.haydinamaza.app.model.ZikirItem
import com.haydinamaza.app.model.ZikirListenLanguage
import com.haydinamaza.app.service.ZikirPlaybackState
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.GoldSweepCanvas
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.ui.theme.QuranArabicFontFamily
import kotlinx.coroutines.delay

private enum class ZikirInnerTab(val label: String) {
    CATEGORIES("Kategoriler"),
    ZIKIR_SETTINGS("Ayarlar")
}

@Composable
fun ZikirScreen(
    prefs: AppPreferences,
    zikirPlayback: ZikirPlaybackState,
    showBack: Boolean = false,
    onBack: () -> Unit,
    onPlayZikirAudio: (ZikirItem, ZikirListenLanguage, Int) -> Unit,
    onStopZikirAudio: () -> Unit,
    onIncrementZikirmatik: () -> Unit,
    onDecrementZikirmatik: () -> Unit,
    onResetZikirmatik: () -> Unit,
    onSelectZikirConfig: (String, Int) -> Unit,
    onUpdateCount: (String, Int) -> Unit,
    onUpdateZikirSettings: (Boolean, Boolean, Boolean, Boolean, Boolean, Int) -> Unit,
    onResetAllStats: () -> Unit,
    onOpenVirtueSettings: () -> Unit,
    onToggleSelectedZikir: (String) -> Unit = {},
    onToggleSelectedCategory: (List<String>, Boolean) -> Unit = { _, _ -> },
    onPlayVirtueAudio: (Int) -> Unit = {},
    onStopVirtueAudio: () -> Unit = {},
    onSelectZikirmatikStyle: (ZikirmatikStyle) -> Unit = {},
    onShowBottomNavLabels: (Boolean) -> Unit = {}
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    var innerTab by remember { mutableStateOf(ZikirInnerTab.CATEGORIES) }
    var showZikirVeDualar by remember { mutableStateOf(false) }
    var showHisnulMuslim by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<ZikirCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAllVirtuesDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedCategory != null || showZikirVeDualar || showAllVirtuesDialog) {
        onStopZikirAudio()
        if (selectedCategory != null) {
            selectedCategory = null
        } else if (showAllVirtuesDialog) {
            showAllVirtuesDialog = false
        } else {
            showZikirVeDualar = false
            searchQuery = ""
        }
    }

    LaunchedEffect(showZikirVeDualar, selectedCategory, innerTab) {
        onShowBottomNavLabels(showZikirVeDualar && selectedCategory == null && innerTab == ZikirInnerTab.CATEGORIES)
    }

    DisposableEffect(Unit) {
        onDispose { onShowBottomNavLabels(false) }
    }

    DisposableEffect(prefs.zikirKeepScreenOn) {
        val window = (context as? Activity)?.window
        if (prefs.zikirKeepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            onStopZikirAudio()
        }
    }


    if (false) {
        AlertDialog(
            onDismissRequest = {
                onStopVirtueAudio()
                showAllVirtuesDialog = false
            },
            containerColor = c.cardBg,
            title = { Text("Zikrin Faziletleri (${ZikirCatalog.virtueReminders.size})", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ZikirCatalog.virtueReminders.size) { idx ->
                        val item = ZikirCatalog.virtueReminders[idx]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.cardElevated)
                                .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text(item.title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(item.message, color = c.textPrimary, fontSize = 12.5.sp, lineHeight = 18.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(item.source, color = c.goldLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { onPlayVirtueAudio(idx) },
                                border = BorderStroke(1.dp, c.gold),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Sesli Dinle", color = c.gold, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onStopVirtueAudio()
                        showAllVirtuesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kapat") }
            }
        )
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = selectedCategory?.title ?: if (showZikirVeDualar) "Sabah ve Akşam Zikirleri" else if (showAllVirtuesDialog) "Zikrin Faziletleri" else "Zikirler",
                showBack = showBack || selectedCategory != null || showZikirVeDualar || showAllVirtuesDialog,
                onBack = {
                    onStopZikirAudio()
                    when {
                        selectedCategory != null -> selectedCategory = null
                        showAllVirtuesDialog -> showAllVirtuesDialog = false
                        showZikirVeDualar -> {
                            showZikirVeDualar = false
                            searchQuery = ""
                        }
                        else -> onBack()
                    }
                }
            )

            if (selectedCategory == null && !showZikirVeDualar && !showAllVirtuesDialog) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.cardBg)
                        .border(1.dp, c.goldBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    ZikirInnerTab.entries.forEach { tab ->
                        val active = innerTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) c.gold else Color.Transparent)
                                .clickable {
                                    onStopZikirAudio()
                                    innerTab = tab
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = if (active) c.onGold else c.textPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (selectedCategory != null) {
                    CategoryItemsView(
                        category = selectedCategory!!,
                        prefs = prefs,
                        onlySelectedFilter = false,
                        zikirPlayback = zikirPlayback,
                        onPlayZikirAudio = onPlayZikirAudio,
                        onUpdateCount = onUpdateCount,
                        onToggleSelectedZikir = onToggleSelectedZikir
                    )
                } else if (showAllVirtuesDialog) {
                    VirtuesFullPageView(
                        onPlayVirtueAudio = onPlayVirtueAudio,
                        onStopVirtueAudio = onStopVirtueAudio
                    )
                } else if (showZikirVeDualar) {
                    ZikirVeDualarListView(
                        prefs = prefs,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        zikirPlayback = zikirPlayback,
                        onSelectCategory = { selectedCategory = it },
                        onToggleSelectedCategory = onToggleSelectedCategory,
                        onToggleSelectedZikir = onToggleSelectedZikir,
                        onPlayZikirAudio = onPlayZikirAudio,
                        onUpdateCount = onUpdateCount
                    )
                } else {
                    when (innerTab) {
                        ZikirInnerTab.CATEGORIES -> {
                            if (showHisnulMuslim) {
                                HisnulMuslimBrowser(
                                    showArabic = prefs.zikirShowArabic,
                                    showLatin = prefs.zikirShowTransliteration,
                                    onBack = { showHisnulMuslim = false }
                                )
                            } else {
                                ZikirHomeOverview(
                                    onOpenAllVirtues = { showAllVirtuesDialog = true },
                                    onOpenZikirVeDualar = { showZikirVeDualar = true },
                                    onOpenHisnulMuslim = { showHisnulMuslim = true },
                                    onSelectCategory = { selectedCategory = it }
                                )
                            }
                        }

                        ZikirInnerTab.ZIKIR_SETTINGS -> ZikirInternalSettingsView(
                            prefs = prefs,
                            onUpdate = onUpdateZikirSettings,
                            onResetAll = onResetAllStats,
                            onOpenVirtueSettings = onOpenVirtueSettings,
                            onSelectZikirmatikStyle = onSelectZikirmatikStyle
                        )
                    }
                }
            }
        }
    }
}

private fun normalizeSearchTr(input: String): String {
    return input.lowercase(java.util.Locale("tr", "TR"))
        .replace('ü', 'u').replace('ö', 'o').replace('ş', 's')
        .replace('ğ', 'g').replace('ç', 'c').replace('ı', 'i')
        .replace('î', 'i').replace('â', 'a').replace('û', 'u')
}

@Composable
private fun ZikirHomeOverview(
    onOpenAllVirtues: () -> Unit,
    onOpenZikirVeDualar: () -> Unit,
    onOpenHisnulMuslim: () -> Unit,
    onSelectCategory: (ZikirCategory) -> Unit
) {
    val c = LocalHaydiColors.current
    val afterPrayerCat = remember { ZikirCatalog.categories.firstOrNull { it.id == "after_prayer" } }
    val kuranDualarCat = remember { ZikirCatalog.categories.firstOrNull { it.id == "kuran_hadis_dualar" } }
    val zikirVeDualarCount = remember {
        ZikirCatalog.categories.count { it.id != "after_prayer" && it.id != "kuran_hadis_dualar" }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenAllVirtues) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Zikrin Faziletleri", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${ZikirCatalog.virtueReminders.size} ayet ve sahih hadis • Sesli dinle", color = c.textSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }
        }
        item {
            GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenZikirVeDualar) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sabah ve Akşam Zikirleri", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Sabah Zikirleri (23) ve Akşam Zikirleri (20) ayrı ayrı", color = c.textSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }
        }
        if (afterPrayerCat != null) {
            item {
                GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { onSelectCategory(afterPrayerCat) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(id = R.drawable.ic_salah_tasbih), contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(afterPrayerCat.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text("Namaz sonrası tesbihat şekilleri", color = c.textSecondary, fontSize = 12.sp)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                    }
                }
            }
        }
        item {
            GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenHisnulMuslim) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoStories, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hisnü'l-Müslim (Dua ve Zikir)", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("15 kategori • 328 sahih dua • Arapça, okunuş ve meal", color = c.textSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }
        }
        if (kuranDualarCat != null) {
            item {
                GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { onSelectCategory(kuranDualarCat) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(id = R.drawable.ic_salah_dua_book), contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(kuranDualarCat.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text("${kuranDualarCat.items.size} sahih dua • Kur'an ve Sünnetten", color = c.textSecondary, fontSize = 12.sp)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ZikirVeDualarListView(
    prefs: AppPreferences,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    zikirPlayback: ZikirPlaybackState,
    onSelectCategory: (ZikirCategory) -> Unit,
    onToggleSelectedCategory: (List<String>, Boolean) -> Unit,
    onToggleSelectedZikir: (String) -> Unit,
    onPlayZikirAudio: (ZikirItem, ZikirListenLanguage, Int) -> Unit,
    onUpdateCount: (String, Int) -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val sabahCat = remember {
        com.haydinamaza.app.data.SabahAksamLoader.loadCategory(
            context, "sabah_zikirleri.json", "sabah_json", "Sabah Zikirleri", "أَذْكَارُ الصَّبَاحِ"
        )
    }
    val aksamCat = remember {
        com.haydinamaza.app.data.SabahAksamLoader.loadCategory(
            context, "aksam_zikirleri.json", "aksam_json", "Akşam Zikirleri", "أَذْكَارُ الْمَسَاءِ"
        )
    }
    val cats = listOf(sabahCat, aksamCat)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cats, key = { it.id }) { cat ->
            val done = cat.items.count { (prefs.zikirCounts[it.id] ?: 0) >= it.targetCount }
            GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { onSelectCategory(cat) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(c.gold.copy(alpha = 0.16f))
                            .border(1.dp, c.goldBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val catIcon = if (cat.id == "sabah_json") R.drawable.ic_salah_morning else R.drawable.ic_salah_evening
                        Icon(painterResource(id = catIcon), contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                        if (prefs.zikirShowArabic) {
                            Text(cat.arabicTitle, color = c.textSecondary, fontFamily = QuranArabicFontFamily, fontSize = 14.sp)
                        }
                    }
                    Text(
                        text = if (done > 0) "$done/${cat.items.size}" else "${cat.items.size}",
                        color = if (done == cat.items.size && cat.items.isNotEmpty()) Color(0xFF4ADE80) else c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }
        }
    }
}

@Composable
private fun CategoryItemsView(
    category: ZikirCategory,
    prefs: AppPreferences,
    onlySelectedFilter: Boolean,
    zikirPlayback: ZikirPlaybackState,
    onPlayZikirAudio: (ZikirItem, ZikirListenLanguage, Int) -> Unit,
    onUpdateCount: (String, Int) -> Unit,
    onToggleSelectedZikir: (String) -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val hiddenSp = remember { context.getSharedPreferences("mustakim_zikir_hidden", Context.MODE_PRIVATE) }
    var hiddenIds by remember(category.id) {
        mutableStateOf(hiddenSp.getStringSet("hidden_${category.id}", emptySet()) ?: emptySet())
    }
    fun hideCompletedId(id: String) {
        val next = hiddenIds + id
        hiddenIds = next
        hiddenSp.edit().putStringSet("hidden_${category.id}", next).apply()
    }
    fun restoreAllHidden() {
        hiddenIds = emptySet()
        hiddenSp.edit().remove("hidden_${category.id}").apply()
    }

    val items = if (onlySelectedFilter) category.items.filter { it.id in prefs.selectedZikirIds } else category.items
    val visibleItems = items
    val done = items.count { (prefs.zikirCounts[it.id] ?: 0) >= it.targetCount }
    val progress = if (items.isNotEmpty()) done.toFloat() / items.size else 0f
    val isKuranHadis = category.id == "kuran_hadis_dualar"
    val isSabahOrAksam = category.id == "sabah_json" || category.id == "aksam_json"
    val isAfterPrayer = category.id == "after_prayer"
    val isFloatingButtonsSection = isSabahOrAksam || isKuranHadis
    var memorizeMode by remember(category.id) { mutableStateOf(false) }
    val scrollSp = remember { context.getSharedPreferences("mustakim_zikir_scroll", Context.MODE_PRIVATE) }
    val savedIndex = remember(category.id) { scrollSp.getInt("idx_${category.id}", 0) }
    val savedOffset = remember(category.id) { scrollSp.getInt("off_${category.id}", 0) }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedIndex,
        initialFirstVisibleItemScrollOffset = savedOffset
    )
    val listScope = rememberCoroutineScope()
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, category.id) {
        if (isFloatingButtonsSection) {
            scrollSp.edit()
                .putInt("idx_${category.id}", listState.firstVisibleItemIndex)
                .putInt("off_${category.id}", listState.firstVisibleItemScrollOffset)
                .apply()
        }
    }

    var controlsVisible by remember(category.id) { mutableStateOf(false) }
    var lastInteractionMs by remember(category.id) { mutableLongStateOf(0L) }
    var upBtnPressed by remember(category.id) { mutableStateOf(false) }
    var resetBtnPressed by remember(category.id) { mutableStateOf(false) }
    LaunchedEffect(controlsVisible, lastInteractionMs) {
        if (controlsVisible) {
            delay(1000L)
            controlsVisible = false
            upBtnPressed = false
            resetBtnPressed = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!isAfterPrayer) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (done == items.size) "Bölüm Tamamlandı ✓" else "İlerleme: $done / ${items.size}",
                        color = if (done == items.size) Color(0xFF4ADE80) else c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    if (!isKuranHadis && !isSabahOrAksam) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (memorizeMode) c.gold else c.cardElevated)
                                .border(1.dp, c.gold, RoundedCornerShape(14.dp))
                                .clickable { memorizeMode = !memorizeMode }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (memorizeMode) Icons.Filled.VisibilityOff else Icons.Filled.Psychology,
                                contentDescription = null,
                                tint = if (memorizeMode) c.onGold else c.gold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (memorizeMode) "Ezber Modu Açık" else "Ezber Modu",
                                color = if (memorizeMode) c.onGold else c.gold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                    color = if (done == items.size) Color(0xFF4ADE80) else c.gold,
                    trackColor = c.cardElevated
                )
            }
        }

        if (visibleItems.isEmpty() && items.isNotEmpty() && category.id != "after_prayer") {
            val virtue = remember(category.id) { com.haydinamaza.app.data.ZikirCatalog.virtueForCycleDay(context) }
            val s = com.haydinamaza.app.model.LocalAppStrings.current
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ConfettiBurstCanvas(modifier = Modifier.size(300.dp))
                Button(
                    onClick = {
                        com.haydinamaza.app.data.ZikirCatalog.advanceVirtueCycleDay(context)
                        items.forEach { onUpdateCount(it.id, 0) }
                        restoreAllHidden()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = s.restoreZikirBtn,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.onGold.copy(alpha = 0.12f))
                                .padding(10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(virtue.title, color = c.onGold, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(3.dp))
                                Text("“${virtue.message}”", color = c.onGold.copy(alpha = 0.9f), fontSize = 11.5.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(virtue.source, color = c.onGold.copy(alpha = 0.72f), fontSize = 10.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(category.id, isFloatingButtonsSection) {
                        if (!isFloatingButtonsSection) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Initial)
                                controlsVisible = true
                                lastInteractionMs = System.currentTimeMillis()
                            }
                        }
                    }
            ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (isAfterPrayer) 12.dp else 16.dp,
                    vertical = if (isAfterPrayer) 2.dp else 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (category.id == "after_prayer") {
                    item(key = "after_prayer_tesbihat_modes") {
                        AfterPrayerTesbihatCard()
                    }
                }
                val displayedItems = if (category.id == "after_prayer") emptyList() else visibleItems
                items(displayedItems, key = { it.id }) { zikir ->
                    val current = prefs.zikirCounts[zikir.id] ?: 0
                    val isPlayingThis = zikirPlayback.isSpeaking && zikirPlayback.activeZikirId == zikir.id
                    ZikirReadCard(
                        item = zikir,
                        showArabic = prefs.zikirShowArabic,
                        showLatin = prefs.zikirShowTransliteration,
                        memorizeMode = if (category.id == "kuran_hadis_dualar") false else memorizeMode,
                        showCheckbox = false,
                        showAudioControls = category.id != "kuran_hadis_dualar",
                        isPlaying = isPlayingThis,
                        activeLanguage = if (isPlayingThis) zikirPlayback.activeLanguage else null,
                        remainingRepeats = if (isPlayingThis) zikirPlayback.remainingRepeats else 0,
                        currentCount = current,
                        isChecked = zikir.id in prefs.selectedZikirIds,
                        onToggleChecked = { onToggleSelectedZikir(zikir.id) },
                        onListenOnce = { lang -> onPlayZikirAudio(zikir, lang, 1) },
                        onListenRepeat = { lang, reps -> onPlayZikirAudio(zikir, lang, reps) },
                        onIncrement = {
                            if (current < zikir.targetCount) {
                                onUpdateCount(zikir.id, current + 1)
                            }
                        },
                        onMarkComplete = {
                            if (current >= zikir.targetCount) {
                                onUpdateCount(zikir.id, 0)
                            } else {
                                onUpdateCount(zikir.id, zikir.targetCount)
                            }
                        }
                    )
                }
            }

            if (isFloatingButtonsSection) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = controlsVisible,
                    enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                    exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 64.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(32.dp)
                            .alpha(if (resetBtnPressed) 1.0f else 0.65f)
                            .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                            .background(c.cardElevated)
                            .border(1.dp, c.gold, RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                            .clickable {
                                resetBtnPressed = true
                                lastInteractionMs = System.currentTimeMillis()
                                items.forEach { onUpdateCount(it.id, 0) }
                                restoreAllHidden()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "Yeşilleri Sarıya Çevir",
                            tint = c.gold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = controlsVisible,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .alpha(if (upBtnPressed) 1.0f else 0.65f)
                            .clip(CircleShape)
                            .background(c.cardElevated)
                            .border(1.dp, c.gold, CircleShape)
                            .clickable {
                                upBtnPressed = true
                                lastInteractionMs = System.currentTimeMillis()
                                listScope.launch { listState.animateScrollToItem(0) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.ArrowUpward,
                            contentDescription = "Yukarı Çık",
                            tint = c.gold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun ManualCounterView(
    prefs: AppPreferences,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onSelectConfig: (String, Int) -> Unit,
    onToggleSound: (Boolean) -> Unit = {},
    onSelectStyle: (ZikirmatikStyle) -> Unit = {}
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showTargetDialog by remember { mutableStateOf(false) }
    var showFullscreen by remember { mutableStateOf(false) }
    if (showFullscreen) {
        FullscreenZikirmatikOverlay(
            prefs = prefs,
            onDismiss = { showFullscreen = false },
            onIncrement = onIncrement,
            onResetSession = onReset,
            onSelectConfig = onSelectConfig,
            onToggleSound = onToggleSound,
            onSelectStyle = onSelectStyle
        )
    }

    val soundPoolHolder = remember {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sp = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attrs).build()
        val soundId = sp.load(context, R.raw.zikir_click, 1)
        Pair(sp, soundId)
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { soundPoolHolder.first.release() }
        }
    }

    val zikirOptions = remember {
        listOf("Subhanallah", "Elhamdulillah", "Allahu Ekber", "La ilahe illallah", "Estağfirullah", "Serbest Zikir")
    }

    if (showTargetDialog) {
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            containerColor = c.cardBg,
            title = { Text("Zikir ve Hedef Seçimi", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    zikirOptions.forEach { label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onSelectConfig(label, prefs.zikirmatikTarget) }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = prefs.zikirmatikLabel == label, onClick = { onSelectConfig(label, prefs.zikirmatikTarget) }, colors = RadioButtonDefaults.colors(selectedColor = c.gold))
                            Text(label, color = c.textPrimary, fontSize = 14.sp)
                        }
                    }
                    HorizontalDivider(color = c.divider)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(33, 99, 100, 1000).forEach { target ->
                                val sel = prefs.zikirmatikTarget == target
                                OutlinedButton(
                                    onClick = { onSelectConfig(prefs.zikirmatikLabel, target) },
                                    border = BorderStroke(1.dp, if (sel) c.gold else c.goldBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) { Text(target.toString(), color = if (sel) c.gold else c.textPrimary, fontSize = 12.sp) }
                            }
                        }

                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTargetDialog = false }) { Text("Tamam", color = c.gold) } }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val isFreeMode = prefs.zikirmatikTarget <= 0 || prefs.zikirmatikLabel == "Serbest Zikir"
        val ringTarget = prefs.zikirmatikTarget.coerceAtLeast(1)
        val isCycleDone = !isFreeMode && prefs.zikirmatikCount > 0 && prefs.zikirmatikCount % ringTarget == 0
        val cycleCount = if (prefs.zikirmatikCount <= 0) 0 else ((prefs.zikirmatikCount - 1) % ringTarget) + 1
        val ringFrac = if (isFreeMode) 1f else (cycleCount.toFloat() / ringTarget.toFloat()).coerceIn(0f, 1f)
        val animRing by animateFloatAsState(targetValue = ringFrac, label = "manualRing")
        val ringColor = if (isCycleDone) Color(0xFF4ADE80) else c.gold
        var manualCompletedVirtue by remember { mutableStateOf<com.haydinamaza.app.data.ZikirCatalog.ZikirVirtueReminder?>(null) }
        LaunchedEffect(isCycleDone, prefs.zikirmatikCount) {
            if (isCycleDone) {
                manualCompletedVirtue = ZikirCatalog.advanceVirtueCycleDay(context)
            } else if (prefs.zikirmatikCount == 0 || prefs.zikirmatikCount % ringTarget == 1) {
                manualCompletedVirtue = null
            }
        }

        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (isFreeMode) "Serbest Zikret" else prefs.zikirmatikLabel, color = c.goldLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    val rem = (ringTarget - (prefs.zikirmatikCount % ringTarget)).let { if (prefs.zikirmatikCount > 0 && prefs.zikirmatikCount % ringTarget == 0) 0 else it }
                    Text(if (isFreeMode) "Sınırsız • Bugün: ${prefs.zikirmatikDailyTotal}" else "Hedef: $ringTarget • Kalan: $rem • Bugün: ${prefs.zikirmatikDailyTotal}", color = c.textSecondary, fontSize = 11.5.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                OutlinedButton(onClick = onReset, border = BorderStroke(1.dp, c.goldBorder), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Sıfırla", color = c.textPrimary, fontSize = 11.sp)
                }
                OutlinedButton(onClick = onDecrement, border = BorderStroke(1.dp, c.goldBorder), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                    Icon(Icons.Filled.Remove, contentDescription = "Azalt", tint = c.gold, modifier = Modifier.size(15.dp))
                }
                OutlinedButton(onClick = { showTargetDialog = true }, border = BorderStroke(1.dp, c.goldBorder), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                    Icon(Icons.Filled.Flag, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Hedef", color = c.textPrimary, fontSize = 11.sp)
                }
                OutlinedButton(onClick = { showFullscreen = true }, border = BorderStroke(1.dp, c.gold), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                    Icon(Icons.Filled.Fullscreen, contentDescription = "Tam Ekran", tint = c.gold, modifier = Modifier.size(17.dp))
                }
            }
        }

        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val btnScale by animateFloatAsState(
            targetValue = if (isPressed) 0.93f else 1.0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "m_btn_scale"
        )
        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val outerSize = minOf(maxWidth, maxHeight) * 0.94f
            val innerSize = outerSize * 0.86f
            Box(modifier = Modifier.size(outerSize), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    val strokeW = 9.dp.toPx()
                    drawArc(
                        color = c.goldBorder.copy(alpha = 0.28f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeW)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animRing * 360f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(innerSize)
                        .scale(btnScale)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(c.goldLight, c.gold, c.goldDark)))
                        .border(3.dp, if (isCycleDone) Color(0xFF4ADE80) else c.goldLight, CircleShape)
                        .clickable(interactionSource = interactionSource, indication = null) {
                            if (prefs.zikirVibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (prefs.zikirmatikSoundEnabled) {
                                soundPoolHolder.first.play(soundPoolHolder.second, prefs.appAudioVolume, prefs.appAudioVolume, 1, 0, 1.0f)
                            }
                            onIncrement()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(prefs.zikirmatikCount.toString(), color = c.onGold, fontSize = 62.sp, fontWeight = FontWeight.ExtraBold)
                        Text(if (isCycleDone) "TAMAMLANDI ✓" else "DOKUN", color = c.onGold.copy(alpha = 0.80f), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                    }
                }
            }
        }

        if (isCycleDone && manualCompletedVirtue != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF102A24))
                    .border(1.dp, Color(0xFF4ADE80).copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text("✓ ${manualCompletedVirtue!!.title} — ${manualCompletedVirtue!!.source}", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(2.dp))
                Text("\"${manualCompletedVirtue!!.message}\"", color = c.textPrimary, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun AutoCounterView(
    prefs: AppPreferences,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onChangeAutoSec: (Int) -> Unit
) {
    val c = LocalHaydiColors.current
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, prefs.zikirAutoIntervalSec) {
        while (isRunning) {
            delay(prefs.zikirAutoIntervalSec * 1000L)
            onIncrement()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Text("Otomatik Sayaç (Süreyle Say)", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text("Zikri ve hızı seçip Başlat'a dokunduğunuzda belirlenen saniye aralığında otomatik sayar.", color = c.textSecondary, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))

        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                val isFreeMode = prefs.zikirmatikTarget <= 0 || prefs.zikirmatikLabel == "Serbest Zikir"
                if (!isFreeMode) {
                    Text(prefs.zikirmatikLabel, color = c.goldLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Text(prefs.zikirmatikCount.toString(), color = c.gold, fontSize = 54.sp, fontWeight = FontWeight.ExtraBold)
                if (!isFreeMode) {
                    val rem = (prefs.zikirmatikTarget - (prefs.zikirmatikCount % prefs.zikirmatikTarget)).let {
                        if (prefs.zikirmatikCount > 0 && prefs.zikirmatikCount % prefs.zikirmatikTarget == 0) 0 else it
                    }
                    Text("Hedef: ${prefs.zikirmatikTarget} • Kalan: $rem", color = c.textSecondary, fontSize = 13.sp)
                } else {
                    Text("Serbest Zikret • Sınırsız", color = c.textSecondary, fontSize = 13.sp)
                }
                Spacer(Modifier.height(14.dp))

                Text("Sayaç Hızı (Saniye)", color = c.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 5, 8).forEach { sec ->
                        val sel = prefs.zikirAutoIntervalSec == sec
                        OutlinedButton(
                            onClick = { onChangeAutoSec(sec) },
                            border = BorderStroke(1.dp, if (sel) c.gold else c.goldBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) { Text("$sec sn", color = if (sel) c.gold else c.textPrimary, fontSize = 12.sp) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        modifier = Modifier.weight(1.5f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                    ) {
                        Icon(if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRunning) "Duraklat" else "Başlat", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            onReset()
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        border = BorderStroke(1.dp, c.goldBorder)
                    ) { Text("Sıfırla", color = c.textPrimary) }
                }
            }
        }
    }
}

@Composable
private fun ZikirInternalSettingsView(
    prefs: AppPreferences,
    onUpdate: (Boolean, Boolean, Boolean, Boolean, Boolean, Int) -> Unit,
    onResetAll: () -> Unit,
    onOpenVirtueSettings: () -> Unit,
    onSelectZikirmatikStyle: (ZikirmatikStyle) -> Unit = {}
) {
    val c = LocalHaydiColors.current
    var showConfirmReset by remember { mutableStateOf(false) }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            containerColor = c.cardBg,
            title = { Text("Zikir Verilerini Sıfırla", color = c.gold, fontWeight = FontWeight.Bold) },
            text = { Text("Tüm sayaçlar, arşiv ve istatistikler sıfırlanacaktır. Emin misiniz?", color = c.textPrimary) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAll()
                        showConfirmReset = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White)
                ) { Text("Sıfırla") }
            },
            dismissButton = { TextButton(onClick = { showConfirmReset = false }) { Text("İptal", color = c.gold) } }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Text("İstatistikler & Arşiv Özeti", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Bugün Çekilen", color = c.textSecondary, fontSize = 12.sp)
                    Text(prefs.zikirmatikDailyTotal.toString(), color = c.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Toplam Zikir (${prefs.zikirArchive.size} gün)", color = c.textSecondary, fontSize = 12.sp)
                    Text(prefs.zikirTotalAllTime.toString(), color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
            }
        }

        GoldCard(modifier = Modifier.fillMaxWidth()) {
            ZikirToggleRow("Arapça göster", "Zikirlerin Arapça metnini göster", prefs.zikirShowArabic) {
                onUpdate(it, prefs.zikirShowTransliteration, prefs.zikirVibrationEnabled, prefs.zikirKeepScreenOn, prefs.zikirmatikSoundEnabled, prefs.zikirAutoIntervalSec)
            }
            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 6.dp))
            ZikirToggleRow("Latin harfleri (Okunuş) göster", "Türkçe okunuş metnini göster", prefs.zikirShowTransliteration) {
                onUpdate(prefs.zikirShowArabic, it, prefs.zikirVibrationEnabled, prefs.zikirKeepScreenOn, prefs.zikirmatikSoundEnabled, prefs.zikirAutoIntervalSec)
            }
            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 6.dp))
            ZikirToggleRow("Titreşim", "Butona basınca hafif titret", prefs.zikirVibrationEnabled) {
                onUpdate(prefs.zikirShowArabic, prefs.zikirShowTransliteration, it, prefs.zikirKeepScreenOn, prefs.zikirmatikSoundEnabled, prefs.zikirAutoIntervalSec)
            }
            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 6.dp))
            ZikirToggleRow("Ekranı açık tut", "Zikir çekerken ekran kapanmasın", prefs.zikirKeepScreenOn) {
                onUpdate(prefs.zikirShowArabic, prefs.zikirShowTransliteration, prefs.zikirVibrationEnabled, it, prefs.zikirmatikSoundEnabled, prefs.zikirAutoIntervalSec)
            }
            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 6.dp))
            ZikirToggleRow("Ses", "Zikir çekerken tık sesi çal", prefs.zikirmatikSoundEnabled) {
                onUpdate(prefs.zikirShowArabic, prefs.zikirShowTransliteration, prefs.zikirVibrationEnabled, prefs.zikirKeepScreenOn, it, prefs.zikirAutoIntervalSec)
            }
        }

        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Text("Zikirmatik Tam Ekran Temaları", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
            Spacer(Modifier.height(6.dp))
            ZikirmatikStyle.entries.forEachIndexed { idx, st ->
                val sel = prefs.zikirmatikStyle == st
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) c.gold.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { onSelectZikirmatikStyle(st) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = sel,
                        onClick = { onSelectZikirmatikStyle(st) },
                        colors = RadioButtonDefaults.colors(selectedColor = c.gold, unselectedColor = c.textSecondary)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${idx + 1}. ${st.displayName}", color = if (sel) c.gold else c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(st.subtitle, color = c.textSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenVirtueSettings) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = c.gold)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Günlük Zikir Hatırlatıcısı", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        if (prefs.zikirVirtueEnabled) "Aktif • Her ${prefs.zikirVirtueIntervalHours} saatte bir" else "Kapalı",
                        color = c.textSecondary,
                        fontSize = 12.sp
                    )
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
            }
        }

        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { showConfirmReset = true }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = Color(0xFFEF4444))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Tüm zikir verilerini sıfırla", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Sayaçlar, arşiv ve istatistikler silinir", color = c.textSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ZikirToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = LocalHaydiColors.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = c.textSecondary, fontSize = 11.5.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
        )
    }
}

@Composable
private fun ZikirReadCard(
    item: ZikirItem,
    showArabic: Boolean,
    showLatin: Boolean,
    memorizeMode: Boolean,
    showCheckbox: Boolean = true,
    showAudioControls: Boolean = true,
    isPlaying: Boolean,
    activeLanguage: ZikirListenLanguage?,
    remainingRepeats: Int,
    currentCount: Int,
    isChecked: Boolean = false,
    onToggleChecked: () -> Unit = {},
    onListenOnce: (ZikirListenLanguage) -> Unit,
    onListenRepeat: (ZikirListenLanguage, Int) -> Unit,
    onIncrement: () -> Unit,
    onMarkComplete: () -> Unit
) {
    val c = LocalHaydiColors.current
    val isDone = currentCount >= item.targetCount
    val shape = RoundedCornerShape(16.dp)
    var revealedInMemorize by remember(memorizeMode, item.id) { mutableStateOf(false) }
    var selectedLang by remember(item.id) { mutableStateOf(ZikirListenLanguage.ARABIC) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDone) Color(0xFF102A24) else c.cardBg)
            .border(1.2.dp, if (isDone) Color(0xFF4ADE80) else c.goldBorder, shape)
            .padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

            Text(item.title, color = if (isDone) Color(0xFF4ADE80) else c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDone) Color(0xFF4ADE80).copy(alpha = 0.2f) else c.gold.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("$currentCount / ${item.targetCount}", color = if (isDone) Color(0xFF4ADE80) else c.gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        if (showAudioControls) {
        // Dinleme dili seçimi (Arapça / Latince / Türkçe) - Erkek sesi
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            ZikirListenLanguage.entries.forEach { lang ->
                val sel = selectedLang == lang
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) c.gold.copy(alpha = 0.22f) else c.cardElevated)
                        .border(1.dp, if (sel) c.gold else c.goldBorder, RoundedCornerShape(10.dp))
                        .clickable { selectedLang = lang }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = lang.label,
                        color = if (sel) c.gold else c.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Sesli Dinle & Ezber Tekrarı Kontrolleri
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val isPlayingSelected = isPlaying && activeLanguage == selectedLang
            OutlinedButton(
                onClick = { onListenOnce(selectedLang) },
                border = BorderStroke(1.dp, if (isPlayingSelected) c.gold else c.goldBorder),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (isPlayingSelected) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                    contentDescription = null,
                    tint = c.gold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isPlayingSelected) "Durdur ($remainingRepeats)" else "Dinle (${selectedLang.label})",
                    color = c.gold,
                    fontSize = 11.5.sp
                )
            }
            var repeatCount by remember(item.id) { mutableIntStateOf(3) }
            var showRepeatMenu by remember(item.id) { mutableStateOf(false) }
            Box {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = { onListenRepeat(selectedLang, repeatCount) },
                        border = BorderStroke(1.dp, c.goldBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Repeat, contentDescription = null, tint = c.goldLight, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${repeatCount}x Ezber Dinle", color = c.goldLight, fontSize = 11.5.sp)
                    }
                    OutlinedButton(
                        onClick = { showRepeatMenu = true },
                        border = BorderStroke(1.dp, c.goldBorder),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("${repeatCount}x ▾", color = c.gold, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                DropdownMenu(expanded = showRepeatMenu, onDismissRequest = { showRepeatMenu = false }) {
                    listOf(1, 2, 3, 5, 7, 10, 33).forEach { r ->
                        DropdownMenuItem(
                            text = { Text("$r Tekrar Ezber Dinle") },
                            onClick = {
                                repeatCount = r
                                showRepeatMenu = false
                            }
                        )
                    }
                }
            }
        }
        }

        if (memorizeMode && !revealedInMemorize) {
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.cardElevated)
                    .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
                    .clickable { revealedInMemorize = true }
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ezberden okuyun — Kontrol için dokunun (Metni Göster)",
                    color = c.goldLight,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            if (showArabic) {
                Spacer(Modifier.height(10.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.arabicText,
                        color = c.textPrimary,
                        fontFamily = QuranArabicFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 44.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (showLatin && item.transliteration.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text("Okunuşu: ${item.transliteration}", color = c.goldLight, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }

        Spacer(Modifier.height(6.dp))
        Text("Anlamı: ${item.turkishMeaning}", color = c.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(8.dp))
        Text("Kaynak: ${item.sourceCitation} • Sünnet Tekrarı: ${item.targetCount} kez", color = c.textSecondary.copy(alpha = 0.85f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { if (isDone) onMarkComplete() else onIncrement() },
                enabled = true,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDone) Color(0xFF1F4D3A) else c.gold,
                    contentColor = if (isDone) Color(0xFF4ADE80) else c.onGold
                )
            ) { Text(if (isDone) "✓ Okundu (Sarıya Çevir)" else "Okudum (+1)", fontWeight = FontWeight.Bold) }
            if (!isDone && item.targetCount > 3) {
                OutlinedButton(onClick = onMarkComplete, border = BorderStroke(1.dp, c.goldBorder)) {
                    Text("Tamamla", color = c.gold, fontSize = 12.sp)
                }
            }
        }
    }
}

private data class TesbihatStep(val zikir: String, val target: Int, val detail: String = "")
private data class TesbihatMode(val id: String, val title: String, val source: String, val steps: List<TesbihatStep>)

private val afterPrayerModes = listOf(
    TesbihatMode(
        id = "m1",
        title = "33-33-33 + Tehlil",
        source = "",
        steps = listOf(
            TesbihatStep("Subhanallah", 33),
            TesbihatStep("Elhamdulillah", 33),
            TesbihatStep("Allahu Ekber", 33),
            TesbihatStep(
                "Tehlil",
                1,
                "Lâ ilâhe illallâhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü ve hüve alâ külli şey'in kadîr."
            )
        )
    ),
    TesbihatMode(
        id = "m2",
        title = "33-33-34",
        source = "",
        steps = listOf(
            TesbihatStep("Subhanallah", 33),
            TesbihatStep("Elhamdulillah", 33),
            TesbihatStep("Allahu Ekber", 34)
        )
    ),
    TesbihatMode(
        id = "m3",
        title = "10-10-10",
        source = "",
        steps = listOf(
            TesbihatStep("Subhanallah", 10),
            TesbihatStep("Elhamdulillah", 10),
            TesbihatStep("Allahu Ekber", 10)
        )
    ),
    TesbihatMode(
        id = "m4",
        title = "25-25-25-25",
        source = "",
        steps = listOf(
            TesbihatStep("Subhanallah", 25),
            TesbihatStep("Elhamdulillah", 25),
            TesbihatStep("Allahu Ekber", 25),
            TesbihatStep("Lâ ilâhe illallâh", 25)
        )
    )
)

@Composable
private fun AfterPrayerTesbihatCard() {
    val c = LocalHaydiColors.current
    val haptic = LocalHapticFeedback.current
    var selectedModeIdx by remember { mutableIntStateOf(0) }
    var stepIdx by remember(selectedModeIdx) { mutableIntStateOf(0) }
    var stepCount by remember(selectedModeIdx) { mutableIntStateOf(0) }
    var completed by remember(selectedModeIdx) { mutableStateOf(false) }

    val mode = afterPrayerModes[selectedModeIdx]
    val currentStep = mode.steps.getOrElse(stepIdx) { mode.steps.last() }

    val doneGreen = Color(0xFF4ADE80)
    val doneBg = Color(0xFF102A24)
    val rawProgress = if (completed) 1f else (stepCount.toFloat() / currentStep.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animProgress by animateFloatAsState(targetValue = rawProgress, label = "tesbihatRing")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (completed) doneBg else c.cardBg)
            .border(1.2.dp, if (completed) doneGreen else c.goldBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Text(
            "Namaz Sonrası Tesbihat Şekilleri",
            color = if (completed) doneGreen else c.gold,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Farz namazlardan sonra Resûlullah ﷺ'den rivayet edilen tesbihat şeklini seçip ortadaki daireye dokunarak sayabilirsiniz:",
            color = c.textSecondary,
            fontSize = 11.5.sp
        )
        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            afterPrayerModes.chunked(2).forEach { rowModes ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowModes.forEach { m ->
                        val idx = afterPrayerModes.indexOf(m)
                        val sel = selectedModeIdx == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (sel) (if (completed) doneGreen else c.gold) else c.cardElevated)
                                .border(1.dp, if (sel) (if (completed) doneGreen else c.gold) else c.goldBorder, RoundedCornerShape(10.dp))
                                .clickable { selectedModeIdx = idx }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(m.title, color = if (sel) c.onGold else c.textPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (completed) Color(0xFF0C221D) else c.cardElevated)
                .border(1.dp, if (completed) doneGreen.copy(alpha = 0.65f) else c.goldBorder, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            mode.steps.forEachIndexed { idx, s ->
                val isCurrent = !completed && idx == stepIdx
                val isDone = completed || idx < stepIdx
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "• ${s.target} defa ${s.zikir}",
                        color = if (isDone) doneGreen else if (isCurrent) c.gold else c.textPrimary,
                        fontWeight = if (isCurrent || isDone) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCurrent) {
                        Text("$stepCount / ${s.target}", color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    } else if (isDone) {
                        Text("✓", color = doneGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                if (s.detail.isNotBlank()) {
                    Text(s.detail, color = c.goldLight, fontSize = 11.5.sp, lineHeight = 16.sp, modifier = Modifier.padding(start = 10.dp, bottom = 4.dp))
                }
            }

        }

        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF283344))
                .border(1.dp, Color(0xFF475569), RoundedCornerShape(10.dp))
                .clickable {
                    stepIdx = 0
                    stepCount = 0
                    completed = false
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color(0xFFCBD5E1), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sıfırla", color = Color(0xFFE2E8F0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(c.goldBorder.copy(alpha = 0.25f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (completed) doneGreen else c.gold)
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (completed) Brush.verticalGradient(listOf(Color(0xFF1F4D3A), Color(0xFF143628)))
                    else Brush.verticalGradient(listOf(c.goldLight, c.gold, c.goldDark))
                )
                .border(2.dp, if (completed) doneGreen else c.goldLight, RoundedCornerShape(18.dp))
                .clickable(enabled = !completed) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val nextCount = stepCount + 1
                    if (nextCount >= currentStep.target) {
                        if (stepIdx + 1 < mode.steps.size) {
                            stepIdx++
                            stepCount = 0
                        } else {
                            stepCount = currentStep.target
                            completed = true
                        }
                    } else {
                        stepCount = nextCount
                    }
                }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (completed) "Tamamlandı ✓" else currentStep.zikir,
                    color = if (completed) doneGreen else c.onGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                if (!completed) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$stepCount / ${currentStep.target}",
                        color = c.onGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp
                    )
                    Text(
                        text = "DOKUN",
                        color = c.onGold.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }

        if (completed) {
            val ctx = LocalContext.current
            val virtue = remember(completed, selectedModeIdx) { com.haydinamaza.app.data.ZikirCatalog.advanceVirtueCycleDay(ctx) }
            val s = com.haydinamaza.app.model.LocalAppStrings.current
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                ConfettiBurstCanvas(modifier = Modifier.size(260.dp))
                Button(
                    onClick = {
                        com.haydinamaza.app.data.ZikirCatalog.advanceVirtueCycleDay(ctx)
                        stepIdx = 0
                        stepCount = 0
                        completed = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.restoreZikirBtn, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text("“${virtue.message}” (${virtue.source})", color = c.onGold.copy(alpha = 0.85f), fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}


@Composable
private fun ConfettiBurstCanvas(modifier: Modifier = Modifier) {
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.tween(durationMillis = 1500)
        )
    }
    val p = progress.value
    if (p >= 1f) return
    val colors = remember {
        listOf(
            Color(0xFFE9B83F),
            Color(0xFF4ADE80),
            Color(0xFF38BDF8),
            Color(0xFFF472B6),
            Color(0xFFFFFFFF),
            Color(0xFFFBBF24)
        )
    }
    val particles = remember {
        List(34) { idx ->
            val angle = (idx * 360f / 34f) + ((idx % 3) * 7f)
            val speed = 0.45f + (idx % 5) * 0.14f
            Triple(angle, speed, colors[idx % colors.size])
        }
    }
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.55f
        particles.forEachIndexed { idx, (deg, speed, col) ->
            val rad = Math.toRadians(deg.toDouble())
            val dist = maxR * speed * p
            val x = cx + (kotlin.math.cos(rad) * dist).toFloat()
            val y = cy + (kotlin.math.sin(rad) * dist).toFloat() + (p * p * 36f)
            val alpha = (1f - p).coerceIn(0f, 1f)
            val r = (5.dp.toPx() * (1f - p * 0.4f)).coerceAtLeast(2f)
            drawCircle(color = col.copy(alpha = alpha), radius = r, center = androidx.compose.ui.geometry.Offset(x, y))
        }
    }
}


@Composable
private fun VirtuesFullPageView(
    onPlayVirtueAudio: (Int) -> Unit,
    onStopVirtueAudio: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    var filterTab by remember { mutableIntStateOf(0) }
    val allItems = remember {
        ZikirCatalog.dailyZikirVirtues30.mapIndexed { idx, item ->
            val isAyet = item.source.contains("Kur'ân", ignoreCase = true) || item.source.contains("Sûre", ignoreCase = true)
            Triple(idx, isAyet, item)
        }
    }
    val shown = remember(filterTab, allItems) {
        when (filterTab) {
            1 -> allItems.filter { it.second }
            2 -> allItems.filter { !it.second }
            else -> allItems
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(c.cardBg)
                .border(1.dp, c.goldBorder, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            listOf("Tümü (${allItems.size})", "Ayetler (30)", "Hadisler (30)").forEachIndexed { idx, label ->
                val active = filterTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) c.gold else Color.Transparent)
                        .clickable { filterTab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (active) c.onGold else c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shown, key = { it.first }) { (idx, isAyet, v) ->
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isAyet) Color(0xFF102A24) else c.gold.copy(alpha = 0.16f))
                                .border(1.dp, if (isAyet) Color(0xFF4ADE80).copy(alpha = 0.6f) else c.goldBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isAyet) "Âyet" else "Hadis",
                                color = if (isAyet) Color(0xFF4ADE80) else c.gold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(v.title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "\"${v.message}\"",
                        color = c.textPrimary,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(v.source, color = c.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                cm.setPrimaryClip(android.content.ClipData.newPlainText("Fazilet", "${v.title}\n\"${v.message}\"\n(${v.source})"))
                                Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, c.goldBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kopyala", color = c.gold, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }
    }
}
