package com.haydinamaza.app.ui.screens

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.haydinamaza.app.R
import com.haydinamaza.app.data.ZikirCatalog
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.ZikirmatikStyle
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FullscreenZikirmatikOverlay(
    prefs: AppPreferences,
    onDismiss: () -> Unit,
    onIncrement: () -> Unit,
    onResetSession: () -> Unit,
    onSelectConfig: (String, Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectStyle: (ZikirmatikStyle) -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var showStylePicker by remember { mutableStateOf(false) }
    var tesbihatMode by remember { mutableStateOf(false) }
    var tesbihatStepIdx by remember { mutableIntStateOf(0) }
    var tesbihatStepCount by remember { mutableIntStateOf(0) }
    var tesbihatDone by remember { mutableStateOf(false) }

    val tesbihatSteps = remember { listOf("Subhanallah" to 33, "Elhamdulillah" to 33, "Allahu Ekber" to 33) }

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
        onDispose { runCatching { soundPoolHolder.first.release() } }
    }

    val isFreeMode = !tesbihatMode && (prefs.zikirmatikTarget <= 0 || prefs.zikirmatikLabel == "Serbest Zikir")
    val activeTarget = if (tesbihatMode) tesbihatSteps[tesbihatStepIdx].second else prefs.zikirmatikTarget.coerceAtLeast(1)
    val activeLabel = if (tesbihatMode) tesbihatSteps[tesbihatStepIdx].first else prefs.zikirmatikLabel
    val displayCount = if (tesbihatMode) tesbihatStepCount else prefs.zikirmatikCount

    val isCycleDone = if (tesbihatMode) {
        tesbihatDone
    } else {
        !isFreeMode && prefs.zikirmatikCount > 0 && prefs.zikirmatikCount % activeTarget == 0
    }
    val cycleCount = if (tesbihatMode) {
        tesbihatStepCount
    } else if (prefs.zikirmatikCount <= 0) 0 else ((prefs.zikirmatikCount - 1) % activeTarget) + 1

    val progressFrac = if (isFreeMode) 1f else if (isCycleDone) 1f else (cycleCount.toFloat() / activeTarget.toFloat()).coerceIn(0f, 1f)
    val animProgress by animateFloatAsState(targetValue = progressFrac, label = "fsProgress")

    val greenColor = Color(0xFF4ADE80)
    val activeAccent by animateColorAsState(targetValue = if (isCycleDone) greenColor else c.gold, label = "fsAccent")
    val activeAccentLight by animateColorAsState(targetValue = if (isCycleDone) Color(0xFF86EFAC) else c.goldLight, label = "fsAccentLight")

    var virtueReminder by remember { mutableStateOf<ZikirCatalog.ZikirVirtueReminder?>(null) }
    LaunchedEffect(isCycleDone, displayCount, tesbihatStepIdx) {
        if (isCycleDone) {
            virtueReminder = ZikirCatalog.advanceVirtueCycleDay(context)
        } else if (displayCount == 0 || (!tesbihatMode && displayCount % activeTarget == 1) || (tesbihatMode && !tesbihatDone && tesbihatStepCount == 1)) {
            virtueReminder = null
        }
    }

    fun handleTap() {
        if (prefs.zikirVibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (prefs.zikirmatikSoundEnabled) {
            soundPoolHolder.first.play(soundPoolHolder.second, prefs.appAudioVolume, prefs.appAudioVolume, 1, 0, 1.0f)
        }
        if (tesbihatMode) {
            if (tesbihatDone) {
                tesbihatDone = false
                tesbihatStepIdx = 0
                tesbihatStepCount = 1
            } else {
                val next = tesbihatStepCount + 1
                if (next >= tesbihatSteps[tesbihatStepIdx].second) {
                    if (tesbihatStepIdx + 1 < tesbihatSteps.size) {
                        tesbihatStepIdx++
                        tesbihatStepCount = 0
                    } else {
                        tesbihatStepCount = tesbihatSteps[tesbihatStepIdx].second
                        tesbihatDone = true
                    }
                } else {
                    tesbihatStepCount = next
                }
            }
            onIncrement()
        } else {
            onIncrement()
        }
    }

    if (showStylePicker) {
        AlertDialog(
            onDismissRequest = { showStylePicker = false },
            containerColor = c.cardBg,
            title = { Text("Zikirmatik Tam Ekran Stili", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ZikirmatikStyle.entries.forEachIndexed { idx, style ->
                        val sel = prefs.zikirmatikStyle == style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) c.gold.copy(alpha = 0.16f) else c.cardElevated)
                                .border(1.dp, if (sel) c.gold else c.goldBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectStyle(style)
                                    showStylePicker = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = sel,
                                onClick = {
                                    onSelectStyle(style)
                                    showStylePicker = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = c.gold, unselectedColor = c.textSecondary)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${idx + 1}. ${style.displayName}", color = if (sel) c.gold else c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text(style.subtitle, color = c.textSecondary, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStylePicker = false }) { Text("Kapat", color = c.gold) }
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF060E1F), Color(0xFF0A1429), Color(0xFF060E1F))))
                .systemBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val compactScreen = maxHeight < 660.dp
            val numFontSize = if (compactScreen) 52.sp else 64.sp

            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                // Üst minimal bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Tam Ekrandan Çık", tint = activeAccent)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(c.cardBg.copy(alpha = 0.85f))
                            .border(1.dp, activeAccent.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .clickable { showStylePicker = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isFreeMode) "Serbest Zikir" else "$activeLabel • $cycleCount/$activeTarget",
                            color = activeAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = activeAccent, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = {
                            if (tesbihatMode) {
                                tesbihatStepIdx = 0
                                tesbihatStepCount = 0
                                tesbihatDone = false
                            }
                            onResetSession()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Sıfırla", tint = activeAccent)
                    }
                    IconButton(onClick = { onToggleSound(!prefs.zikirmatikSoundEnabled) }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            if (prefs.zikirmatikSoundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            contentDescription = "Ses",
                            tint = activeAccent
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(activeAccent.copy(alpha = 0.16f))
                            .border(1.2.dp, activeAccent.copy(alpha = 0.85f), CircleShape)
                            .clickable {
                                val allStyles = ZikirmatikStyle.entries
                                val nextIdx = (allStyles.indexOf(prefs.zikirmatikStyle) + 1) % allStyles.size
                                onSelectStyle(allStyles[nextIdx])
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Palette,
                            contentDescription = "Stil Değiştir",
                            tint = activeAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(if (compactScreen) 6.dp else 10.dp))

                // Ana tam ekran dokunma yüzeyi (5 İslami Stil)
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val btnScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.985f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "fsBtnScale"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .scale(btnScale)
                        .clickable(interactionSource = interactionSource, indication = null) { handleTap() },
                    contentAlignment = Alignment.Center
                ) {
                    when (prefs.zikirmatikStyle) {
                        ZikirmatikStyle.TESBIH_KEBIR -> {
                            // 1. Tesbîh-i Kebîr: Tam ekran geniş tesbih taneli dokunma alanı
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(Brush.radialGradient(listOf(activeAccent.copy(alpha = 0.28f), Color(0xFF0A1429))))
                                    .border(2.dp, activeAccent.copy(alpha = 0.75f), RoundedCornerShape(32.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                                    val beadCount = activeTarget.coerceIn(12, 33)
                                    val litBeads = (animProgress * beadCount).toInt()
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val rx = size.width * 0.44f
                                    val ry = size.height * 0.43f
                                    for (i in 0 until beadCount) {
                                        val angle = Math.toRadians(-90.0 + (360.0 * i / beadCount))
                                        val bx = cx + (rx * cos(angle)).toFloat()
                                        val by = cy + (ry * sin(angle)).toFloat()
                                        val isLit = i < litBeads
                                        drawCircle(
                                            color = if (isLit) activeAccentLight else activeAccent.copy(alpha = 0.18f),
                                            radius = if (isLit) 7.5.dp.toPx() else 4.5.dp.toPx(),
                                            center = Offset(bx, by)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.76f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(activeAccentLight, activeAccent, activeAccent.copy(alpha = 0.85f))))
                                        .border(3.dp, activeAccentLight, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = displayCount.toString(),
                                            color = Color(0xFF0A1429),
                                            fontSize = numFontSize,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = if (isCycleDone) "TAMAMLANDI ✓" else "DOKUN",
                                            color = Color(0xFF0A1429).copy(alpha = 0.80f),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.8.sp
                                        )
                                    }
                                }
                            }
                        }

                        ZikirmatikStyle.ALTIN_KANDIL -> {
                            // 2. Altın Kandil: Tam ekran sıvı altın dolgu
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(Color(0xFF0D1A35))
                                    .border(1.8.dp, activeAccent, RoundedCornerShape(28.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .fillMaxHeight(animProgress)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    activeAccentLight.copy(alpha = 0.88f),
                                                    activeAccent.copy(alpha = 0.78f),
                                                    activeAccent.copy(alpha = 0.55f)
                                                )
                                            )
                                        )
                                )
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val yLine = size.height * (1f - animProgress)
                                    if (animProgress > 0.02f && animProgress < 0.99f) {
                                        drawLine(
                                            color = Color.White.copy(alpha = 0.85f),
                                            start = Offset(0f, yLine),
                                            end = Offset(size.width, yLine),
                                            strokeWidth = 3.dp.toPx()
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "${(animProgress * 100).toInt()}%",
                                        color = Color.White.copy(alpha = 0.75f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = displayCount.toString(),
                                            color = Color.White,
                                            fontSize = numFontSize,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        if (!isFreeMode) {
                                            Text(
                                                text = " / $activeTarget",
                                                color = Color.White.copy(alpha = 0.82f),
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(bottom = 10.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isCycleDone) "TAMAMLANDI ✓" else "DOKUN",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }
                        }

                        ZikirmatikStyle.SIDRE_HALKASI -> {
                            // 3. Sidre Çerçevesi: Koyu cam + kenar çizgisi boyunca akan ilerleme ışığı
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(Color(0xFF091328)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                    val r = 26.dp.toPx()
                                    val strokeW = 5.dp.toPx()
                                    drawRoundRect(
                                        color = activeAccent.copy(alpha = 0.22f),
                                        cornerRadius = CornerRadius(r, r),
                                        style = Stroke(width = strokeW)
                                    )
                                    val path = Path().apply {
                                        addRoundRect(
                                            androidx.compose.ui.geometry.RoundRect(
                                                left = 0f, top = 0f, right = size.width, bottom = size.height,
                                                cornerRadius = CornerRadius(r, r)
                                            )
                                        )
                                    }
                                    val pm = PathMeasure()
                                    pm.setPath(path, true)
                                    val seg = Path()
                                    pm.getSegment(0f, pm.length * animProgress, seg, true)
                                    drawPath(
                                        path = seg,
                                        color = activeAccent,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${(animProgress * 100).toInt()}%", color = activeAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(10.dp))
                                    Text(displayCount.toString(), color = Color.White, fontSize = numFontSize, fontWeight = FontWeight.ExtraBold)
                                    if (!isFreeMode) {
                                        Text("Hedef: $activeTarget", color = activeAccentLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Spacer(Modifier.height(18.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(86.dp)
                                            .clip(CircleShape)
                                            .background(activeAccent.copy(alpha = if (isPressed) 0.40f else 0.20f))
                                            .border(2.dp, activeAccent, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isCycleDone) "✓" else "DOKUN",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = if (isCycleDone) 24.sp else 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        ZikirmatikStyle.MIHRAB_INCI -> {
                            // 4. Mihrâb-ı Tesbîh: Kemer boyunca parlayan tesbih taneleri
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(topStart = 180.dp, topEnd = 180.dp, bottomStart = 28.dp, bottomEnd = 28.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFF132448), activeAccent.copy(alpha = 0.22f), Color(0xFF0A1429))))
                                    .border(2.dp, activeAccent, RoundedCornerShape(topStart = 180.dp, topEnd = 180.dp, bottomStart = 28.dp, bottomEnd = 28.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                                    val dotCount = activeTarget.coerceIn(10, 33)
                                    val litDots = (animProgress * dotCount).toInt()
                                    val cx = size.width / 2f
                                    val cy = size.height * 0.45f
                                    val rx = size.width * 0.43f
                                    val ry = size.height * 0.39f
                                    for (i in 0 until dotCount) {
                                        val angleDeg = 135.0 + (270.0 * i / (dotCount - 1).coerceAtLeast(1))
                                        val rad = Math.toRadians(angleDeg)
                                        val dx = cx + (rx * cos(rad)).toFloat()
                                        val dy = cy + (ry * sin(rad)).toFloat()
                                        val isLit = i < litDots
                                        drawCircle(
                                            color = if (isLit) activeAccentLight else activeAccent.copy(alpha = 0.20f),
                                            radius = if (isLit) 6.dp.toPx() else 4.dp.toPx(),
                                            center = Offset(dx, dy)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(displayCount.toString(), color = Color.White, fontSize = numFontSize, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = if (isCycleDone) "TAMAMLANDI ✓" else "DOKUN",
                                        color = activeAccentLight,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.8.sp
                                    )
                                }
                            }
                        }

                        ZikirmatikStyle.FECR_DALGASI -> {
                            // 5. Fecr Dalgası: Çerçevesiz gün doğumu ışık dalgası ve halkalar
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val hLevel = size.height * (1f - animProgress)
                                    val wavePath = Path().apply {
                                        moveTo(0f, size.height)
                                        lineTo(0f, hLevel + 28.dp.toPx())
                                        quadraticTo(size.width / 2f, hLevel - 28.dp.toPx(), size.width, hLevel + 28.dp.toPx())
                                        lineTo(size.width, size.height)
                                        close()
                                    }
                                    drawPath(
                                        path = wavePath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(activeAccentLight.copy(alpha = 0.85f), activeAccent.copy(alpha = 0.45f), Color.Transparent),
                                            startY = hLevel,
                                            endY = size.height
                                        )
                                    )
                                    val center = Offset(size.width / 2f, size.height * 0.48f)
                                    for (ringIdx in 1..3) {
                                        val rad = (70.dp.toPx() * ringIdx) + (if (isPressed) 10.dp.toPx() else 0f)
                                        drawCircle(
                                            color = activeAccent.copy(alpha = 0.25f / ringIdx),
                                            radius = rad,
                                            center = center,
                                            style = Stroke(width = 1.5.dp.toPx())
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(displayCount.toString(), color = Color.White, fontSize = numFontSize, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = if (isCycleDone) "TAMAMLANDI ✓" else "DOKUN",
                                        color = activeAccentLight,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(if (compactScreen) 6.dp else 10.dp))

                // Alt hızlı hedef/tesbihat çubuğu
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(c.cardBg.copy(alpha = 0.88f))
                        .border(1.dp, activeAccent.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(33, 99, 100).forEach { targetOpt ->
                        val sel = !tesbihatMode && !isFreeMode && prefs.zikirmatikTarget == targetOpt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) activeAccent else Color.Transparent)
                                .clickable {
                                    tesbihatMode = false
                                    val lbl = if (prefs.zikirmatikLabel == "Serbest Zikir") "Subhanallah" else prefs.zikirmatikLabel
                                    onSelectConfig(lbl, targetOpt)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "$targetOpt",
                                color = if (sel) Color(0xFF0A1429) else c.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (tesbihatMode) activeAccent else Color.Transparent)
                            .clickable {
                                tesbihatMode = true
                                tesbihatStepIdx = 0
                                tesbihatStepCount = 0
                                tesbihatDone = false
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Tesbihat",
                            color = if (tesbihatMode) Color(0xFF0A1429) else c.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                if (isCycleDone && virtueReminder != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0E261B))
                            .border(1.dp, greenColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = greenColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(virtueReminder!!.message, color = Color.White, fontSize = 11.5.sp, lineHeight = 16.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Text(virtueReminder!!.source, color = greenColor, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
