package com.haydinamaza.app.ui.screens
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.haydinamaza.app.R
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.ZikirmatikStyle
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.CircularIconAction
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.GoldSweepCanvas
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors

private enum class ZikirmatikTab(val label: String) {
    COUNTER("Sayaç"),
    ARCHIVE("Arşiv & Rapor")
}

@Composable
fun ZikirmatikScreen(
    prefs: AppPreferences,
    onBack: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetSession: () -> Unit,
    onSelectConfig: (String, Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectStyle: (ZikirmatikStyle) -> Unit = {}
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var activeTab by remember { mutableStateOf(ZikirmatikTab.COUNTER) }

    // Sıfır gecikmeli tesbih klik sesi (SoundPool)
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

    var showResumeDialog by remember { mutableStateOf(prefs.zikirmatikCount > 0) }
    var showExitWarningDialog by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showFullscreen by remember { mutableStateOf(false) }
    if (showFullscreen) {
        FullscreenZikirmatikOverlay(
            prefs = prefs,
            onDismiss = { showFullscreen = false },
            onIncrement = onIncrement,
            onResetSession = onResetSession,
            onSelectConfig = onSelectConfig,
            onToggleSound = onToggleSound,
            onSelectStyle = onSelectStyle
        )
    }

    val zikirOptions = remember {
        listOf("Subhanallah", "Elhamdulillah", "Allahu Ekber", "La ilahe illallah", "Estağfirullah", "Serbest Zikir")
    }

    fun requestExit() {
        if (prefs.zikirmatikCount > 0) showExitWarningDialog = true else onBack()
    }

    BackHandler(enabled = prefs.zikirmatikCount > 0) {
        showExitWarningDialog = true
    }

    if (showResumeDialog) {
        AlertDialog(
            onDismissRequest = { showResumeDialog = false },
            containerColor = c.cardBg,
            title = { Text("Kaldığınız Yerden Devam", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Son oturumunuzda \"${prefs.zikirmatikLabel}\" zikrinde ${prefs.zikirmatikCount} sayısında kalmıştınız. Kaldığınız yerden devam etmek mi istersiniz, yoksa sıfırlayıp tekrar mı başlamak istersiniz?",
                    color = c.textPrimary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { showResumeDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kaldığım Yerden Devam Et") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        onResetSession()
                        showResumeDialog = false
                    },
                    border = BorderStroke(1.dp, c.goldBorder)
                ) { Text("Tekrar Başla", color = c.gold) }
            }
        )
    }

    if (showExitWarningDialog) {
        AlertDialog(
            onDismissRequest = { showExitWarningDialog = false },
            containerColor = c.cardBg,
            title = { Text("Zikirden Ayrılmak Üzeresiniz", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "\"Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur.\" (Ra'd, 28)",
                        color = c.goldLight,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "Zikir ve tesbihat kalbi diri tutar, kulun Rabbine yakınlığını artırır. Zikrinizi yarıda bırakmadan devam etmek ister misiniz? Çıkmayı onaylarsanız kaldığınız sayı (${prefs.zikirmatikCount}) kaydedilecektir.",
                        color = c.textPrimary,
                        fontSize = 13.5.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showExitWarningDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Zikre Devam Et") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExitWarningDialog = false
                        onBack()
                    }
                ) { Text("Yine de Çık", color = c.textSecondary) }
            }
        )
    }

    if (showTargetDialog) {
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            containerColor = c.cardBg,
            title = { Text("Zikir ve Hedef Seçimi", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Zikir", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    zikirOptions.forEach { label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectConfig(label, prefs.zikirmatikTarget) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.zikirmatikLabel == label,
                                onClick = { onSelectConfig(label, prefs.zikirmatikTarget) },
                                colors = RadioButtonDefaults.colors(selectedColor = c.gold)
                            )
                            Text(label, color = c.textPrimary, fontSize = 14.sp)
                        }
                    }
                    HorizontalDivider(color = c.divider)
                    Text("Hedef Sayı", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
            confirmButton = {
                TextButton(onClick = { showTargetDialog = false }) { Text("Tamam", color = c.gold) }
            }
        )
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = "Zikirmatik",
                showBack = true,
                onBack = { requestExit() },
                trailing = {
                    CircularIconAction(
                        icon = if (prefs.zikirmatikSoundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        contentDescription = "Klik Sesi"
                    ) {
                        onToggleSound(!prefs.zikirmatikSoundEnabled)
                    }
                }
            )

            // Sayaç / Arşiv & Rapor sekme çubuğu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.cardBg)
                    .border(1.dp, c.goldBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                ZikirmatikTab.entries.forEach { tab ->
                    val active = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) c.gold else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            color = if (active) c.onGold else c.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (activeTab == ZikirmatikTab.COUNTER) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GoldCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Today, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Bugün Çekilen Toplam Zikir", color = c.textSecondary, fontSize = 13.sp)
                            }
                            Text(
                                text = prefs.zikirmatikDailyTotal.toString(),
                                color = c.gold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    GoldCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val isFreeMode = prefs.zikirmatikTarget <= 0 || prefs.zikirmatikLabel == "Serbest Zikir"
                            if (!isFreeMode) {
                                Text(prefs.zikirmatikLabel, color = c.goldLight, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                val rem = (prefs.zikirmatikTarget - (prefs.zikirmatikCount % prefs.zikirmatikTarget)).let {
                                    if (prefs.zikirmatikCount > 0 && prefs.zikirmatikCount % prefs.zikirmatikTarget == 0) 0 else it
                                }
                                Text(
                                    text = if (rem == 0) "Hedef: ${prefs.zikirmatikTarget} • Tamamlandı ✓" else "Hedef: ${prefs.zikirmatikTarget} • Kalan: $rem",
                                    color = c.textSecondary,
                                    fontSize = 13.sp
                                )
                            } else {
                                Text("Serbest Zikret • Sınırsız", color = c.textSecondary, fontSize = 13.sp)
                            }

                            Spacer(Modifier.height(16.dp))

                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()
                            val btnScale by animateFloatAsState(
                                targetValue = if (isPressed) 0.90f else 1.0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "zikir_btn_scale"
                            )
                            val haloScale by animateFloatAsState(
                                targetValue = if (isPressed) 1.12f else 1.0f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                                label = "zikir_halo_scale"
                            )

                            val ringTarget = prefs.zikirmatikTarget.coerceAtLeast(1)
                            val isCycleDone = !isFreeMode && prefs.zikirmatikCount > 0 && prefs.zikirmatikCount % ringTarget == 0
                            val cycleCount = if (prefs.zikirmatikCount <= 0) 0 else ((prefs.zikirmatikCount - 1) % ringTarget) + 1
                            val ringFrac = if (isFreeMode) 1f else (cycleCount.toFloat() / ringTarget.toFloat()).coerceIn(0f, 1f)
                            val animRing by animateFloatAsState(targetValue = ringFrac, label = "zikirmatikRing")
                            val ringColor = if (isCycleDone) Color(0xFF4ADE80) else c.gold
                            var completedVirtue by remember { mutableStateOf<com.haydinamaza.app.data.ZikirCatalog.ZikirVirtueReminder?>(null) }
                            LaunchedEffect(isCycleDone, prefs.zikirmatikCount) {
                                if (isCycleDone) {
                                    completedVirtue = com.haydinamaza.app.data.ZikirCatalog.advanceVirtueCycleDay(context)
                                } else if (prefs.zikirmatikCount == 0 || prefs.zikirmatikCount % ringTarget == 1) {
                                    completedVirtue = null
                                }
                            }

                            Box(
                                modifier = Modifier.size(226.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                    val strokeW = 7.dp.toPx()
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
                                        .size(204.dp)
                                        .scale(haloScale)
                                        .clip(CircleShape)
                                        .background(c.gold.copy(alpha = if (isPressed) 0.28f else 0.10f))
                                        .border(1.5.dp, ringColor.copy(alpha = if (isPressed) 0.9f else 0.4f), CircleShape)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(176.dp)
                                        .scale(btnScale)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(c.goldLight, c.gold, c.goldDark)
                                            )
                                        )
                                        .border(3.dp, c.goldLight, CircleShape)
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = null
                                        ) {
                                            if (prefs.zikirVibrationEnabled) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            if (prefs.zikirmatikSoundEnabled) {
                                                soundPoolHolder.first.play(
                                                    soundPoolHolder.second,
                                                    prefs.appAudioVolume,
                                                    prefs.appAudioVolume,
                                                    1,
                                                    0,
                                                    1.0f
                                                )
                                            }
                                            onIncrement()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = prefs.zikirmatikCount.toString(),
                                            color = c.onGold,
                                            fontSize = 54.sp,
                                            fontWeight = FontWeight.ExtraBold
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

                            Spacer(Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                OutlinedButton(onClick = onResetSession, border = BorderStroke(1.dp, c.goldBorder)) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sıfırla", color = c.textPrimary, fontSize = 12.sp)
                                }
                                OutlinedButton(onClick = onDecrement, border = BorderStroke(1.dp, c.goldBorder)) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Azalt", tint = c.gold, modifier = Modifier.size(16.dp))
                                }
                                OutlinedButton(onClick = { showTargetDialog = true }, border = BorderStroke(1.dp, c.goldBorder), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                    Icon(Icons.Filled.Flag, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Hedef", color = c.textPrimary, fontSize = 11.5.sp)
                                }
                                OutlinedButton(onClick = { showFullscreen = true }, border = BorderStroke(1.dp, c.gold), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                    Icon(Icons.Filled.Fullscreen, contentDescription = "Tam Ekran", tint = c.gold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tam Ekran", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                }
                            }
                            if (isCycleDone && completedVirtue != null) {
                                Spacer(Modifier.height(12.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF102A24))
                                        .border(1.dp, Color(0xFF4ADE80).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Text("✓ ${completedVirtue!!.title}", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text("\"${completedVirtue!!.message}\"", color = c.textPrimary, fontSize = 12.5.sp, lineHeight = 18.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(completedVirtue!!.source, color = c.textSecondary, fontSize = 11.sp)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            GoldSweepCanvas(modifier = Modifier.fillMaxWidth().height(24.dp))
                        }
                    }
                }
            } else {
                ZikirArchiveReportView(prefs = prefs)
            }
        }
    }
}

@Composable
fun ZikirArchiveReportView(prefs: AppPreferences) {
    val c = LocalHaydiColors.current
    val dayCount = prefs.zikirArchive.size
    val avgPerDay = if (dayCount > 0) prefs.zikirTotalAllTime / dayCount else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GoldCard(modifier = Modifier.fillMaxWidth()) {
                Text("Genel Zikir Raporu", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ReportMetricBox("Toplam Zikir", prefs.zikirTotalAllTime.toString(), Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    ReportMetricBox("Bugün", prefs.zikirmatikDailyTotal.toString(), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ReportMetricBox("Kayıtlı Gün", "$dayCount gün", Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    ReportMetricBox("Günlük Ortalama", avgPerDay.toString(), Modifier.weight(1f))
                }
            }
        }

        item {
            Text(
                text = "Tarih ve Gün Bazlı Arşiv",
                color = c.gold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        if (prefs.zikirArchive.isEmpty()) {
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Henüz arşivlenmiş zikir kaydı bulunmuyor. Zikir çektikçe tarih ve gün bazlı kayıtlarınız burada listelenecektir.",
                        color = c.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(prefs.zikirArchive, key = { it.dateKey }) { entry ->
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.dayDisplay, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            if (entry.breakdown.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = entry.breakdown.entries.joinToString(" • ") { "${it.key}: ${it.value}" },
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.gold.copy(alpha = 0.18f))
                                .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${entry.totalCount}",
                                color = c.gold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    val c = LocalHaydiColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.cardElevated)
            .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, color = c.textSecondary, fontSize = 11.5.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, color = c.goldLight, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    }
}
