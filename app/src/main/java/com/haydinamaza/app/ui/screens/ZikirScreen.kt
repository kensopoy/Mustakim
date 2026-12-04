package com.haydinamaza.app.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.media.AudioAttributes
import android.media.SoundPool
import android.view.WindowManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
    MANUAL("Dokunarak Zikret"),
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
    onStopVirtueAudio: () -> Unit = {}
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    var innerTab by remember { mutableStateOf(ZikirInnerTab.CATEGORIES) }
    var selectedCategory by remember { mutableStateOf<ZikirCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var onlySelectedFilter by remember { mutableStateOf(false) }
    var showAllVirtuesDialog by remember { mutableStateOf(false) }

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


    if (showAllVirtuesDialog) {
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
                title = selectedCategory?.title ?: "Zikirler",
                showBack = showBack || selectedCategory != null,
                onBack = {
                    onStopZikirAudio()
                    if (selectedCategory != null) selectedCategory = null else onBack()
                }
            )

            if (selectedCategory == null) {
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
                        onlySelectedFilter = onlySelectedFilter,
                        zikirPlayback = zikirPlayback,
                        onPlayZikirAudio = onPlayZikirAudio,
                        onUpdateCount = onUpdateCount,
                        onToggleSelectedZikir = onToggleSelectedZikir
                    )
                } else {
                    when (innerTab) {
                        ZikirInnerTab.CATEGORIES -> CategoriesListView(
                            prefs = prefs,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            onlySelectedFilter = onlySelectedFilter,
                            onToggleOnlySelected = { onlySelectedFilter = !onlySelectedFilter },
                            zikirPlayback = zikirPlayback,
                            onSelectCategory = { selectedCategory = it },
                            onOpenVirtueSettings = onOpenVirtueSettings,
                            onOpenAllVirtues = { showAllVirtuesDialog = true },
                            onToggleSelectedCategory = onToggleSelectedCategory,
                            onToggleSelectedZikir = onToggleSelectedZikir,
                            onPlayZikirAudio = onPlayZikirAudio,
                            onUpdateCount = onUpdateCount
                        )
                        ZikirInnerTab.MANUAL -> ManualCounterView(
                            prefs = prefs,
                            onIncrement = onIncrementZikirmatik,
                            onDecrement = onDecrementZikirmatik,
                            onReset = onResetZikirmatik,
                            onSelectConfig = onSelectZikirConfig
                        )

                        ZikirInnerTab.ZIKIR_SETTINGS -> ZikirInternalSettingsView(
                            prefs = prefs,
                            onUpdate = onUpdateZikirSettings,
                            onResetAll = onResetAllStats,
                            onOpenVirtueSettings = onOpenVirtueSettings,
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
private fun CategoriesListView(
    prefs: AppPreferences,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onlySelectedFilter: Boolean,
    onToggleOnlySelected: () -> Unit,
    zikirPlayback: ZikirPlaybackState,
    onSelectCategory: (ZikirCategory) -> Unit,
    onOpenVirtueSettings: () -> Unit,
    onOpenAllVirtues: () -> Unit = {},
    onToggleSelectedCategory: (List<String>, Boolean) -> Unit,
    onToggleSelectedZikir: (String) -> Unit,
    onPlayZikirAudio: (ZikirItem, ZikirListenLanguage, Int) -> Unit,
    onUpdateCount: (String, Int) -> Unit
) {
    val c = LocalHaydiColors.current
    val normQ = remember(searchQuery) { normalizeSearchTr(searchQuery.trim()) }

    val baseCategories = remember(onlySelectedFilter, prefs.selectedZikirIds) {
        if (!onlySelectedFilter) ZikirCatalog.categories
        else ZikirCatalog.categories.filter { cat -> cat.items.any { it.id in prefs.selectedZikirIds } }
    }

    val filteredCategories = remember(baseCategories, normQ) {
        if (normQ.isEmpty()) baseCategories
        else baseCategories.filter { cat ->
            normalizeSearchTr(cat.title).contains(normQ) ||
                cat.items.any {
                    normalizeSearchTr(it.title).contains(normQ) ||
                        normalizeSearchTr(it.transliteration).contains(normQ) ||
                        normalizeSearchTr(it.turkishMeaning).contains(normQ)
                }
        }
    }

    val matchingItems = remember(baseCategories, normQ, onlySelectedFilter, prefs.selectedZikirIds) {
        if (normQ.isEmpty()) emptyList()
        else baseCategories.flatMap { cat ->
            cat.items.filter { item ->
                (!onlySelectedFilter || item.id in prefs.selectedZikirIds) &&
                    (normalizeSearchTr(cat.title).contains(normQ) ||
                        normalizeSearchTr(item.title).contains(normQ) ||
                        normalizeSearchTr(item.transliteration).contains(normQ) ||
                        normalizeSearchTr(item.turkishMeaning).contains(normQ))
            }
        }
    }

    var categoriesExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item {
            GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenAllVirtues) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Zikrin Faziletleri — Ayet ve Sahih Hadisler", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${ZikirCatalog.virtueReminders.size} ayet ve sahih hadis • Sesli dinle", color = c.textSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }
        }
        item {
            GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { categoriesExpanded = !categoriesExpanded }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Category, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Zikir Kategorileri (${filteredCategories.size})", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(if (categoriesExpanded) "Kapatmak için dokunun" else "Tüm zikir başlıklarını açmak için dokunun", color = c.textSecondary, fontSize = 12.sp)
                    }
                    Icon(
                        imageVector = if (categoriesExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = c.gold
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Hısnü'l-Müslim kategori veya zikir ara...", color = c.textSecondary, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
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
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (onlySelectedFilter) c.gold else c.cardBg)
                        .border(1.dp, if (onlySelectedFilter) c.gold else c.goldBorder, RoundedCornerShape(12.dp))
                        .clickable { onToggleOnlySelected() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (onlySelectedFilter) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                        contentDescription = null,
                        tint = if (onlySelectedFilter) c.onGold else c.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Sadece Seçtiklerim (${prefs.selectedZikirIds.size})",
                        color = if (onlySelectedFilter) c.onGold else c.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text("${filteredCategories.size} Kategori", color = c.textSecondary, fontSize = 12.sp)
            }
        }

        if (filteredCategories.isEmpty()) {
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (onlySelectedFilter && prefs.selectedZikirIds.isEmpty())
                            "Henüz zikir seçmediniz. Kategorilerin veya zikirlerin yanındaki kutucuğu işaretleyerek kendi listenizi oluşturabilirsiniz."
                        else "Aramanızla eşleşen kategori veya zikir bulunamadı.",
                        color = c.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        items(if (categoriesExpanded || normQ.isNotEmpty()) filteredCategories else emptyList(), key = { it.id }) { cat ->
            val done = cat.items.count { (prefs.zikirCounts[it.id] ?: 0) >= it.targetCount }
            val allChecked = cat.items.isNotEmpty() && cat.items.all { it.id in prefs.selectedZikirIds }
            GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { onSelectCategory(cat) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = allChecked,
                        onCheckedChange = { checked ->
                            onToggleSelectedCategory(cat.items.map { it.id }, checked)
                        },
                        colors = CheckboxDefaults.colors(checkedColor = c.gold, checkmarkColor = c.onGold, uncheckedColor = c.goldBorder)
                    )
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(c.gold.copy(alpha = 0.16f))
                            .border(1.dp, c.goldBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val catIcon = when (cat.id) {
                            "morning" -> R.drawable.ic_salah_morning
                            "evening" -> R.drawable.ic_salah_evening
                            "after_prayer" -> R.drawable.ic_salah_tasbih
                            "sleep" -> R.drawable.ic_salah_sleep
                            "wudu" -> R.drawable.ic_salah_wudu
                            "adhan_zikir" -> R.drawable.ic_salah_adhan
                            else -> R.drawable.ic_salah_dhikr
                        }
                        Icon(painterResource(id = catIcon), contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        if (prefs.zikirShowArabic) {
                            Text(cat.arabicTitle, color = c.textSecondary, fontFamily = QuranArabicFontFamily, fontSize = 13.5.sp)
                        }
                    }
                    Text(
                        text = if (done > 0) "$done/${cat.items.size}" else "${cat.items.size}",
                        color = if (done == cat.items.size) Color(0xFF4ADE80) else c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }

        if (normQ.isNotEmpty() && matchingItems.isNotEmpty()) {
            item {
                Text("Eşleşen Zikirler (${matchingItems.size})", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            }
            items(matchingItems, key = { "search_${it.id}" }) { zikir ->
                val current = prefs.zikirCounts[zikir.id] ?: 0
                val isPlayingThis = zikirPlayback.isSpeaking && zikirPlayback.activeZikirId == zikir.id
                ZikirReadCard(
                    item = zikir,
                    showArabic = prefs.zikirShowArabic,
                    showLatin = prefs.zikirShowTransliteration,
                    memorizeMode = false,
                    isPlaying = isPlayingThis,
                    activeLanguage = if (isPlayingThis) zikirPlayback.activeLanguage else null,
                    remainingRepeats = if (isPlayingThis) zikirPlayback.remainingRepeats else 0,
                    currentCount = current,
                    isChecked = zikir.id in prefs.selectedZikirIds,
                    onToggleChecked = { onToggleSelectedZikir(zikir.id) },
                    onListenOnce = { lang -> onPlayZikirAudio(zikir, lang, 1) },
                    onListenRepeat = { lang, reps -> onPlayZikirAudio(zikir, lang, reps) },
                    onIncrement = { if (current < zikir.targetCount) onUpdateCount(zikir.id, current + 1) },
                    onMarkComplete = { onUpdateCount(zikir.id, zikir.targetCount) }
                )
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
    val items = if (onlySelectedFilter) category.items.filter { it.id in prefs.selectedZikirIds } else category.items
    val done = items.count { (prefs.zikirCounts[it.id] ?: 0) >= it.targetCount }
    val progress = if (items.isNotEmpty()) done.toFloat() / items.size else 0f
    var memorizeMode by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (done == items.size) "Bölüm Tamamlandı ✓" else "İlerleme: $done / ${items.size}",
                    color = if (done == items.size) Color(0xFF4ADE80) else c.gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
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
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                color = if (done == items.size) Color(0xFF4ADE80) else c.gold,
                trackColor = c.cardElevated
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (category.id == "after_prayer") {
                item(key = "after_prayer_tesbihat_modes") {
                    AfterPrayerTesbihatCard()
                }
            }
            items(items, key = { it.id }) { zikir ->
                val current = prefs.zikirCounts[zikir.id] ?: 0
                val isPlayingThis = zikirPlayback.isSpeaking && zikirPlayback.activeZikirId == zikir.id
                ZikirReadCard(
                    item = zikir,
                    showArabic = prefs.zikirShowArabic,
                    showLatin = prefs.zikirShowTransliteration,
                    memorizeMode = memorizeMode,
                    isPlaying = isPlayingThis,
                    activeLanguage = if (isPlayingThis) zikirPlayback.activeLanguage else null,
                    remainingRepeats = if (isPlayingThis) zikirPlayback.remainingRepeats else 0,
                    currentCount = current,
                    isChecked = zikir.id in prefs.selectedZikirIds,
                    onToggleChecked = { onToggleSelectedZikir(zikir.id) },
                    onListenOnce = { lang -> onPlayZikirAudio(zikir, lang, 1) },
                    onListenRepeat = { lang, reps -> onPlayZikirAudio(zikir, lang, reps) },
                    onIncrement = { if (current < zikir.targetCount) onUpdateCount(zikir.id, current + 1) },
                    onMarkComplete = { onUpdateCount(zikir.id, zikir.targetCount) }
                )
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
    onSelectConfig: (String, Int) -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showTargetDialog by remember { mutableStateOf(false) }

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
                        val isFreeTarget = prefs.zikirmatikTarget <= 0
                        OutlinedButton(
                            onClick = { onSelectConfig("Serbest Zikir", 0) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, if (isFreeTarget) c.gold else c.goldBorder)
                        ) { Text("Serbest Zikret (İsimsiz / Sınırsız)", color = if (isFreeTarget) c.gold else c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTargetDialog = false }) { Text("Tamam", color = c.gold) } }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bugün Çekilen Toplam Zikir", color = c.textSecondary, fontSize = 13.sp)
                Text(prefs.zikirmatikDailyTotal.toString(), color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            }
        }


        Spacer(Modifier.height(10.dp))
        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                val isFreeMode = prefs.zikirmatikTarget <= 0 || prefs.zikirmatikLabel == "Serbest Zikir"
                if (!isFreeMode) {
                    Text(prefs.zikirmatikLabel, color = c.goldLight, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    val rem = (prefs.zikirmatikTarget - (prefs.zikirmatikCount % prefs.zikirmatikTarget)).let {
                        if (prefs.zikirmatikCount > 0 && prefs.zikirmatikCount % prefs.zikirmatikTarget == 0) 0 else it
                    }
                    Text("Hedef: ${prefs.zikirmatikTarget} • Kalan: $rem", color = c.textSecondary, fontSize = 13.sp)
                } else {
                    Text("Serbest Zikret • Sınırsız", color = c.textSecondary, fontSize = 13.sp)
                }
                Spacer(Modifier.height(16.dp))

                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val btnScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.90f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "m_btn_scale"
                )

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(btnScale)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(c.goldLight, c.gold, c.goldDark)))
                        .border(3.dp, c.goldLight, CircleShape)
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
                        Text(prefs.zikirmatikCount.toString(), color = c.onGold, fontSize = 52.sp, fontWeight = FontWeight.ExtraBold)
                        Text("DOKUN", color = c.onGold.copy(alpha = 0.78f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    OutlinedButton(onClick = onReset, border = BorderStroke(1.dp, c.goldBorder)) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sıfırla", color = c.textPrimary, fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onDecrement, border = BorderStroke(1.dp, c.goldBorder)) {
                        Icon(Icons.Filled.Remove, contentDescription = "Azalt", tint = c.gold, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(onClick = { showTargetDialog = true }, border = BorderStroke(1.dp, c.goldBorder)) {
                        Icon(Icons.Filled.Flag, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hedef", color = c.textPrimary, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                GoldSweepCanvas(modifier = Modifier.fillMaxWidth().height(22.dp))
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
    onOpenVirtueSettings: () -> Unit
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
            Checkbox(
                checked = isChecked,
                onCheckedChange = { onToggleChecked() },
                colors = CheckboxDefaults.colors(checkedColor = c.gold, checkmarkColor = c.onGold, uncheckedColor = c.goldBorder),
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(4.dp))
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

            if (showLatin) {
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
                onClick = onIncrement,
                enabled = !isDone,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.gold,
                    contentColor = c.onGold,
                    disabledContainerColor = Color(0xFF1F4D3A),
                    disabledContentColor = Color(0xFF4ADE80)
                )
            ) { Text(if (isDone) "Tamamlandı ✓" else "Okudum (+1)", fontWeight = FontWeight.Bold) }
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
        source = "Kaynak: Sahih Buhârî, Sahih Müslim",
        steps = listOf(
            TesbihatStep("Sübhânallah", 33),
            TesbihatStep("Elhamdülillah", 33),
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
        source = "Kaynak: Sahih Müslim",
        steps = listOf(
            TesbihatStep("Sübhânallah", 33),
            TesbihatStep("Elhamdülillah", 33),
            TesbihatStep("Allahu Ekber", 34)
        )
    ),
    TesbihatMode(
        id = "m3",
        title = "10-10-10",
        source = "Kaynak: Sünen Ebû Dâvûd, Sünen Tirmizî, Sünen Nesâî",
        steps = listOf(
            TesbihatStep("Sübhânallah", 10),
            TesbihatStep("Elhamdülillah", 10),
            TesbihatStep("Allahu Ekber", 10)
        )
    ),
    TesbihatMode(
        id = "m4",
        title = "25-25-25-25",
        source = "Kaynak: Sünen Tirmizî (rivayetin sıhhati hakkında hadis âlimleri arasında farklı değerlendirmeler bulunmaktadır)",
        steps = listOf(
            TesbihatStep("Sübhânallah", 25),
            TesbihatStep("Elhamdülillah", 25),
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

    GoldCard(modifier = Modifier.fillMaxWidth()) {
        Text("Namaz Sonrası Tesbihat Şekilleri", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        Text("Farz namazlardan sonra Resûlullah ﷺ'den rivayet edilen tesbihat şeklini seçip adım adım sayabilirsiniz:", color = c.textSecondary, fontSize = 11.5.sp)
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
                                .background(if (sel) c.gold else c.cardElevated)
                                .border(1.dp, if (sel) c.gold else c.goldBorder, RoundedCornerShape(10.dp))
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
                .background(c.cardElevated)
                .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            mode.steps.forEachIndexed { idx, s ->
                val isCurrent = !completed && idx == stepIdx
                val isDone = completed || idx < stepIdx
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "• ${s.target} defa ${s.zikir}",
                        color = if (isDone) Color(0xFF4ADE80) else if (isCurrent) c.gold else c.textPrimary,
                        fontWeight = if (isCurrent || isDone) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCurrent) {
                        Text("$stepCount / ${s.target}", color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    } else if (isDone) {
                        Text("✓", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                if (s.detail.isNotBlank()) {
                    Text(s.detail, color = c.goldLight, fontSize = 11.5.sp, lineHeight = 16.sp, modifier = Modifier.padding(start = 10.dp, bottom = 4.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(mode.source, color = c.textSecondary, fontSize = 10.5.sp)
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (!completed) {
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
                },
                enabled = !completed,
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.gold,
                    contentColor = c.onGold,
                    disabledContainerColor = Color(0xFF1F4D3A),
                    disabledContentColor = Color(0xFF4ADE80)
                )
            ) {
                Text(
                    text = if (completed) "Tesbihat Tamamlandı ✓" else "${currentStep.zikir} ($stepCount/${currentStep.target}) +1",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
            OutlinedButton(
                onClick = {
                    stepIdx = 0
                    stepCount = 0
                    completed = false
                },
                border = BorderStroke(1.dp, c.goldBorder),
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text("Sıfırla", color = c.gold, fontSize = 12.sp)
            }
        }
    }
}
