package com.haydinamaza.app.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.haydinamaza.app.R
import com.haydinamaza.app.service.AdhanScheduler
import com.haydinamaza.app.model.*
import com.haydinamaza.app.ui.components.*
import com.haydinamaza.app.ui.theme.LocalHaydiColors

@Composable
fun NewGreenBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF16A34A))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text("Yeni", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

private data class GridTileItem(
    val title: String,
    val icon: ImageVector? = null,
    @androidx.annotation.DrawableRes val iconRes: Int? = null,
    val showNewBadge: Boolean = false,
    val pastelTint: Color? = null,
    val onClick: () -> Unit
)

@Composable
private fun TwoColumnIconGrid(items: List<GridTileItem>, modifier: Modifier = Modifier) {
    val c = LocalHaydiColors.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { item ->
                    val shape = RoundedCornerShape(18.dp)
                    val accent = item.pastelTint ?: c.gold
                    val cardTintBg = if (item.pastelTint != null) {
                        accent.copy(alpha = if (c.isDark) 0.16f else 0.13f)
                    } else c.cardBg
                    val cardBorderColor = if (item.pastelTint != null) {
                        accent.copy(alpha = if (c.isDark) 0.45f else 0.38f)
                    } else c.goldBorder
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 112.dp)
                            .clip(shape)
                            .background(c.cardBg)
                            .background(cardTintBg)
                            .border(1.dp, cardBorderColor, shape)
                            .clickable(onClick = item.onClick)
                            .padding(horizontal = 10.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.18f))
                                .border(1.dp, cardBorderColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.iconRes != null) {
                                Icon(painterResource(id = item.iconRes), contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                            } else if (item.icon != null) {
                                Icon(item.icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = item.title,
                            color = c.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 16.sp,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.showNewBadge) {
                            Spacer(Modifier.height(4.dp))
                            NewGreenBadge()
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun MoreScreen(
    enabledSections: Set<String> = AppSection.defaultKeys,
    seenNewBadges: Set<String> = emptySet(),
    onMarkBadgeSeen: (String) -> Unit = {},
    onOpenQuran: () -> Unit = {},
    onOpenQuranAudioTest: () -> Unit = {},
    onOpenQibla: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenWomen: () -> Unit = {},
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp)
        ) {
            BrandTitleHeader(title = "Ayarlar")

            Spacer(Modifier.height(8.dp))

            val tiles = listOf(
                GridTileItem("Ayarlar", icon = Icons.Filled.Settings, pastelTint = null, onClick = onOpenSettings)
            )

            TwoColumnIconGrid(
                items = tiles,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(14.dp))
            GoldSweepCanvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(26.dp)
            )
        }
    }
}

@Composable
private fun CompactDialogRadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalHaydiColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) c.gold else c.textSecondary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(c.gold))
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(label, color = c.textPrimary, fontSize = 13.5.sp)
    }
}


@Composable
fun FridaySunnahDialog(onDismiss: () -> Unit) {
    val c = LocalHaydiColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardBg,
        title = { Text("Cuma Günü Sünnetleri ve Faziletleri", color = c.gold, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                com.haydinamaza.app.data.ZikirCatalog.fridayDeeds.forEach { deed ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.cardElevated)
                            .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(deed.title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        Text("Vakit: ${deed.timing}", color = c.goldLight, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(deed.description, color = c.textPrimary, fontSize = 12.5.sp, lineHeight = 18.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Kaynak: ${deed.source}", color = c.textSecondary, fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
            ) { Text("Kapat") }
        }
    )
}

@Composable
fun ZikirVirtueReminderDialog(
    enabled: Boolean,
    intervalHours: Int,
    displayMode: ZikirNotificationDisplayMode = ZikirNotificationDisplayMode.CENTER_POPUP,
    autoSpeak: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (Boolean, Int, ZikirNotificationDisplayMode, Boolean) -> Unit
) {
    val c = LocalHaydiColors.current
    var en by remember(enabled) { mutableStateOf(enabled) }
    var hrs by remember(intervalHours) { mutableIntStateOf(intervalHours) }
    var mode by remember(displayMode) { mutableStateOf(displayMode) }
    var speak by remember(autoSpeak) { mutableStateOf(autoSpeak) }
    var showOverlayGuide by remember { mutableStateOf(false) }

    if (showOverlayGuide) {
        val ctx = LocalContext.current
        val appName = stringResource(id = R.string.app_name)
        AlertDialog(
            onDismissRequest = { showOverlayGuide = false },
            containerColor = c.cardBg,
            title = { Text("Üstte Gösterme İzni", color = c.gold, fontWeight = FontWeight.Bold) },
            text = { Text("Açılan listeden sadece $appName seçmeniz yeterlidir.", color = c.textPrimary, fontSize = 14.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showOverlayGuide = false
                        val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))
                        runCatching { ctx.startActivity(i) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Ayara Git") }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayGuide = false }) { Text("Kapat", color = c.textSecondary) }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardBg,
        title = { Text("Zikir & Fazilet Hatırlatıcısı", color = c.gold, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Gün içinde belirlediğiniz aralıklarla sahih sünnetten zikrin faziletini ve Peygamber Efendimizin ﷺ zikirlerini hatırlatan bildirim gönderir (gece 22:30–07:30 arası uyarı gelmez).",
                    color = c.textSecondary,
                    fontSize = 12.5.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Hatırlatıcı Aktif", color = c.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Switch(
                        checked = en,
                        onCheckedChange = { en = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                    )
                }
                if (en) {
                    HorizontalDivider(color = c.divider)
                    Text("Hatırlatma Sıklığı", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    listOf(1, 3, 5, 7).forEach { h ->
                        CompactDialogRadioRow(
                            label = "Her $h Saatte Bir",
                            selected = hrs == h,
                            onClick = { hrs = h }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hatırlatma Çıkınca Sesli Dinle", color = c.textPrimary, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = speak,
                            onCheckedChange = { speak = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                        )
                    }
                    HorizontalDivider(color = c.divider)
                    Text("Görünüm Seçeneği", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    ZikirNotificationDisplayMode.entries.forEach { opt ->
                        CompactDialogRadioRow(
                            label = opt.label,
                            selected = mode == opt,
                            onClick = { mode = opt }
                        )
                    }
                    val ctx = LocalContext.current
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(ctx)) {
                        OutlinedButton(
                            onClick = { showOverlayGuide = true },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, c.goldBorder)
                        ) {
                            Text("Her Uygulamanın Üzerinde Göster İzni Ver", color = c.goldLight, fontSize = 11.5.sp)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            AdhanScheduler.triggerImmediateVirtueTest(ctx)
                            Toast.makeText(ctx, "Test bildirimi gönderildi", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, c.gold)
                    ) {
                        Text("Örnek Bildirim Gönder (Test)", color = c.gold, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(en, hrs, mode, speak) },
                colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
            ) { Text("Kaydet") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = c.textSecondary) }
        }
    )
}

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    isTestingAudio: Boolean,
    onBack: () -> Unit,
    onSelectCityDistrict: (City, String) -> Unit,
    onUseGps: () -> Unit,
    onSetCalculationMethod: (CalculationMethod) -> Unit,
    onSetAsrJuristic: (AsrJuristic) -> Unit,
    onSetHighLatitude: (HighLatitudeRule) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenWidgets: () -> Unit,
    onSetZikirReminder: (ZikirPeriod, Boolean, Int, Int) -> Unit,
    onSetVirtueReminder: (Boolean, Int, ZikirNotificationDisplayMode, Boolean) -> Unit,
    onSetPeriodicVoiceZikir: (Boolean, Int) -> Unit = { _, _ -> },
    onSetDailyLecture: (Boolean) -> Unit = {},
    onToggleQuranReminder: (Boolean) -> Unit = {},
    onToggleFridaySunnah: (Boolean) -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAppearance: (Float, Boolean) -> Unit,
    onSetVolume: (Float) -> Unit,
    onTestAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onToggleSection: (String, Boolean) -> Unit = { _, _ -> },
    onOpenHelp: () -> Unit = {},
    onSetAccentColor: (Long) -> Unit = {},
    onCheckUpdate: () -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onSelectZikirmatikStyle: (ZikirmatikStyle) -> Unit = {},
    onShowTips: () -> Unit = {},
    onRestartOnboarding: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    var showCityDialog by remember { mutableStateOf(false) }
    var showPrayerCalcDialog by remember { mutableStateOf(false) }
    var showZikirReminderDialog by remember { mutableStateOf(false) }
    var showVirtueDialog by remember { mutableStateOf(false) }
    var showPeriodicVoiceDialog by remember { mutableStateOf(false) }
    var showFridayDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showZikirmatikStyleDialog by remember { mutableStateOf(false) }
    if (showZikirmatikStyleDialog) {
        AlertDialog(
            onDismissRequest = { showZikirmatikStyleDialog = false },
            containerColor = c.cardBg,
            title = { Text("Zikirmatik Tam Ekran Temaları", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ZikirmatikStyle.entries.forEachIndexed { idx, st ->
                        val sel = prefs.zikirmatikStyle == st
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) c.gold.copy(alpha = 0.16f) else c.cardElevated)
                                .border(1.dp, if (sel) c.gold else c.goldBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectZikirmatikStyle(st)
                                    showZikirmatikStyleDialog = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = sel,
                                onClick = {
                                    onSelectZikirmatikStyle(st)
                                    showZikirmatikStyleDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = c.gold, unselectedColor = c.textSecondary)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${idx + 1}. ${st.displayName}", color = if (sel) c.gold else c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text(st.subtitle, color = c.textSecondary, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showZikirmatikStyleDialog = false }) { Text("Kapat", color = c.gold) }
            }
        )
    }
    var showAudioDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSectionsDialog by remember { mutableStateOf(false) }
    var showAlarmDiagDialog by remember { mutableStateOf(false) }

    if (showAlarmDiagDialog) {
        val diagLog = remember {
            context.getSharedPreferences("mustakim_alarm_diag", Context.MODE_PRIVATE)
                .getString("log", "")
                ?.takeIf { it.isNotBlank() }
                ?: "Henüz kaydedilmiş alarm tetiklemesi yok."
        }
        AlertDialog(
            onDismissRequest = { showAlarmDiagDialog = false },
            containerColor = c.cardBg,
            title = { Text("Son Alarm Kayıtları", color = c.gold, fontWeight = FontWeight.Bold) },
            text = { Text(diagLog, color = c.textPrimary, fontSize = 11.5.sp, lineHeight = 17.sp) },
            confirmButton = {
                Button(onClick = { showAlarmDiagDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)) {
                    Text("Kapat")
                }
            }
        )
    }

    if (showCityDialog) {
        CityPickerDialog(
            currentCity = prefs.cityName,
            onDismiss = { showCityDialog = false },
            onSelectCityDistrict = onSelectCityDistrict,
            onUseGps = onUseGps
        )
    }

    if (showFridayDialog) {
        FridaySunnahDialog(onDismiss = { showFridayDialog = false })
    }

    if (showPeriodicVoiceDialog) {
        var pvEn by remember(prefs) { mutableStateOf(prefs.periodicVoiceZikirEnabled) }
        val initUnit = when {
            prefs.periodicVoiceZikirMinutes >= 1440 && prefs.periodicVoiceZikirMinutes % 1440 == 0 -> 2
            prefs.periodicVoiceZikirMinutes >= 60 && prefs.periodicVoiceZikirMinutes % 60 == 0 -> 1
            else -> 0
        }
        val initVal = when (initUnit) {
            2 -> (prefs.periodicVoiceZikirMinutes / 1440).toString()
            1 -> (prefs.periodicVoiceZikirMinutes / 60).toString()
            else -> prefs.periodicVoiceZikirMinutes.toString()
        }
        var unitIndex by remember(prefs) { mutableIntStateOf(initUnit) }
        var valueText by remember(prefs) { mutableStateOf(initVal) }
        val units = listOf("Dakika", "Saat", "Gün")

        AlertDialog(
            onDismissRequest = { showPeriodicVoiceDialog = false },
            containerColor = c.cardBg,
            title = { Text("Sesli Arka Plan Zikir Hatırlatıcısı", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Belirlediğiniz aralıkla arka planda Subhanallah, Elhamdulillah, La ilahe illallah, Allahu Ekber ve Salavat zikirlerini sırayla 1 kez doğal erkek sesiyle hatırlatır.",
                        color = c.textSecondary,
                        fontSize = 12.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sesli Hatırlatıcı Aktif", color = c.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Switch(checked = pvEn, onCheckedChange = { pvEn = it }, colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold))
                    }
                    if (pvEn) {
                        HorizontalDivider(color = c.divider)
                        Text("Birim Seçin", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            units.forEachIndexed { idx, lbl ->
                                val sel = unitIndex == idx
                                OutlinedButton(
                                    onClick = { unitIndex = idx },
                                    modifier = Modifier.weight(1f),
                                    border = BorderStroke(1.dp, if (sel) c.gold else c.goldBorder),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) { Text(lbl, color = if (sel) c.gold else c.textPrimary, fontSize = 12.sp) }
                            }
                        }
                        OutlinedTextField(
                            value = valueText,
                            onValueChange = { input -> valueText = input.filter { it.isDigit() }.take(3) },
                            label = { Text("Süre (${units[unitIndex]})", color = c.textSecondary, fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = c.gold,
                                unfocusedBorderColor = c.goldBorder,
                                focusedTextColor = c.textPrimary,
                                unfocusedTextColor = c.textPrimary
                            )
                        )
                        OutlinedButton(
                            onClick = {
                                AdhanScheduler.triggerImmediatePeriodicVoiceZikirTest(context)
                                Toast.makeText(context, "Sesli zikir hatırlatması çalınıyor...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, c.gold)
                        ) { Text("Şimdi Sesli Test Et", color = c.gold, fontSize = 12.sp) }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = (valueText.toIntOrNull() ?: 1).coerceAtLeast(1)
                        val totalMinutes = when (unitIndex) {
                            2 -> num * 1440
                            1 -> num * 60
                            else -> num.coerceAtLeast(1)
                        }
                        onSetPeriodicVoiceZikir(pvEn, totalMinutes)
                        showPeriodicVoiceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showPeriodicVoiceDialog = false }) { Text("İptal", color = c.textSecondary) } }
        )
    }

    if (showVirtueDialog) {
        ZikirVirtueReminderDialog(
            enabled = prefs.zikirVirtueEnabled,
            intervalHours = prefs.zikirVirtueIntervalHours,
            displayMode = prefs.zikirVirtueDisplayMode,
            autoSpeak = prefs.zikirVirtueAutoSpeak,
            onDismiss = { showVirtueDialog = false },
            onSave = { en, hrs, mode, speak ->
                onSetVirtueReminder(en, hrs, mode, speak)
                showVirtueDialog = false
            }
        )
    }

    if (showPrayerCalcDialog) {
        AlertDialog(
            onDismissRequest = { showPrayerCalcDialog = false },
            containerColor = c.cardBg,
            title = { Text("Namaz Vakitleri Ayarları", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Hesaplama Yöntemi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    CalculationMethod.entries.filter { it != CalculationMethod.AZERBAIJAN_QMI }.forEach { m ->
                        CompactDialogRadioRow(
                            label = m.displayName,
                            selected = prefs.calculationMethod == m,
                            onClick = { onSetCalculationMethod(m) }
                        )
                    }
                    HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 4.dp))
                    Text("Yüksek Enlem Kuralı", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    HighLatitudeRule.entries.forEach { h ->
                        CompactDialogRadioRow(
                            label = h.displayName,
                            selected = prefs.highLatitudeRule == h,
                            onClick = { onSetHighLatitude(h) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrayerCalcDialog = false }) { Text("Tamam", color = c.gold) }
            }
        )
    }

    if (showZikirReminderDialog) {
        var mEnabled by remember(prefs) { mutableStateOf(prefs.morningZikirReminderEnabled) }
        var mHour by remember(prefs) { mutableIntStateOf(prefs.morningZikirHour) }
        var eEnabled by remember(prefs) { mutableStateOf(prefs.eveningZikirReminderEnabled) }
        var eHour by remember(prefs) { mutableIntStateOf(prefs.eveningZikirHour) }
        AlertDialog(
            onDismissRequest = { showZikirReminderDialog = false },
            containerColor = c.cardBg,
            title = { Text("Sabah ve Akşam Zikirleri", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sabah Zikirleri Hatırlatması", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.5.sp)
                        Switch(checked = mEnabled, onCheckedChange = { mEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold))
                    }
                    if (mEnabled) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Saat: ${String.format("%02d:00", mHour)}", color = c.gold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { mHour = (mHour - 1).coerceAtLeast(4) }) { Text("-1s", color = c.gold) }
                            TextButton(onClick = { mHour = (mHour + 1).coerceAtMost(11) }) { Text("+1s", color = c.gold) }
                        }
                    }
                    HorizontalDivider(color = c.divider)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Akşam Zikirleri Hatırlatması", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.5.sp)
                        Switch(checked = eEnabled, onCheckedChange = { eEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold))
                    }
                    if (eEnabled) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Saat: ${String.format("%02d:00", eHour)}", color = c.gold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { eHour = (eHour - 1).coerceAtLeast(15) }) { Text("-1s", color = c.gold) }
                            TextButton(onClick = { eHour = (eHour + 1).coerceAtMost(22) }) { Text("+1s", color = c.gold) }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetZikirReminder(ZikirPeriod.MORNING, mEnabled, mHour, 0)
                        onSetZikirReminder(ZikirPeriod.EVENING, eEnabled, eHour, 0)
                        showZikirReminderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kaydet") }
            }
        )
    }

    if (showAppearanceDialog) {
        var scale by remember(prefs) { mutableFloatStateOf(prefs.uiFontScale) }
        var hc by remember(prefs) { mutableStateOf(prefs.highContrastEnabled) }
        AlertDialog(
            onDismissRequest = { showAppearanceDialog = false },
            containerColor = c.cardBg,
            title = { Text("Görünüm ve Tema Seçimi", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tema Modu", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThemeMode.entries.chunked(2).forEach { rowModes ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowModes.forEach { mode ->
                                    val active = prefs.themeMode == mode
                                    val shape = RoundedCornerShape(12.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 38.dp)
                                            .clip(shape)
                                            .background(if (active) c.gold.copy(alpha = 0.22f) else c.cardElevated)
                                            .border(if (active) 1.4.dp else 0.8.dp, if (active) c.gold else c.goldBorder.copy(alpha = 0.4f), shape)
                                            .clickable { onSetThemeMode(mode) }
                                            .padding(vertical = 8.dp, horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(mode.displayName, color = if (active) c.gold else c.textPrimary, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = c.divider)
                    Text("Ana Tema Rengi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeAccentPalette.swatches.chunked(4).forEach { rowSwatches ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowSwatches.forEach { (name, argb) ->
                                    val sel = prefs.accentColorHex == argb
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(argb))
                                            .border(if (sel) 2.5.dp else 1.dp, if (sel) Color.White else Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                            .clickable { onSetAccentColor(argb) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (sel) {
                                            Icon(Icons.Filled.Check, contentDescription = name, tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.cardElevated)
                            .border(1.dp, c.goldBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Color(prefs.accentColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Seçilen Tema Rengi", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Text("Bu renk uygulamanın ana temasında kullanılacak", color = c.textSecondary, fontSize = 11.sp)
                        }
                    }

                    HorizontalDivider(color = c.divider)
                    Text("Uygulama Yazı Boyutu: ${(scale * 100).toInt()}%", color = c.textPrimary, fontSize = 13.sp)
                    Slider(value = scale, onValueChange = { scale = it }, valueRange = 0.85f..1.25f, colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Yüksek Kontrast Modu", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.5.sp)
                        Switch(checked = hc, onCheckedChange = { hc = it }, colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetAppearance(scale, hc)
                        showAppearanceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kaydet") }
            }
        )
    }

    if (showAudioDialog) {
        var vol by remember(prefs) { mutableFloatStateOf(prefs.appAudioVolume) }
        AlertDialog(
            onDismissRequest = {
                onStopAudio()
                showAudioDialog = false
            },
            containerColor = c.cardBg,
            title = { Text("Ses Ayarları", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Uygulama İçi Ses Seviyesi: ${(vol * 100).toInt()}%", color = c.textPrimary, fontSize = 13.sp)
                    Slider(value = vol, onValueChange = { vol = it }, valueRange = 0.1f..1f, colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold))
                    OutlinedButton(
                        onClick = onTestAudio,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, c.gold)
                    ) {
                        Text(if (isTestingAudio) "Önizlemeyi Durdur" else "Seçili Uyarı Sesini Test Et", color = c.gold)
                    }
                    TextButton(
                        onClick = {
                            onStopAudio()
                            showAudioDialog = false
                            onOpenNotifications()
                        }
                    ) { Text("Bildirim ve Zil Sesi Tercihlerine Git >", color = c.gold) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onStopAudio()
                        onSetVolume(vol)
                        showAudioDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kaydet") }
            }
        )
    }

    if (showSectionsDialog) {
        AlertDialog(
            onDismissRequest = { showSectionsDialog = false },
            containerColor = c.cardBg,
            title = { Text("Görünür Bölümler ve Sekmeler", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "İhtiyacınız olmayan sekmeleri veya bölümleri gizleyebilirsiniz. Ana Sayfa ve Ayarlar her zaman erişilebilir kalır.",
                        color = c.textSecondary,
                        fontSize = 12.sp
                    )
                    AppSection.entries.forEach { sec ->
                        val active = sec.key in prefs.enabledSections
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sec.label, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(sec.description, color = c.textSecondary, fontSize = 11.5.sp)
                            }
                            Switch(
                                checked = active,
                                onCheckedChange = { onToggleSection(sec.key, it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSectionsDialog = false }) { Text("Tamam", color = c.gold) }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = c.cardBg,
            title = { Text("Müstakim Hakkında", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_tevhid_sunnet),
                            contentDescription = "Tevhid ve Sünnet Logosu",
                            modifier = Modifier.size(56.dp).clip(CircleShape).border(1.5.dp, c.gold, CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Müstakim (v${com.haydinamaza.app.BuildConfig.VERSION_NAME})", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Tevhid ve Sünnet İlimlerini Yayma Derneği", color = c.textSecondary, fontSize = 12.sp)
                        }
                    }
                    HorizontalDivider(color = c.divider)
                    Text("Web Sitelerimiz ve Kanalımız:", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    listOf(
                        "www.tevhidvesunnet.com" to "https://www.tevhidvesunnet.com",
                        "www.imanmescidi.com" to "https://www.imanmescidi.com",
                        "www.youtube.com/ilimder" to "https://www.youtube.com/ilimder"
                    ).forEach { (label, url) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(label, color = c.goldLight, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    HorizontalDivider(color = c.divider)
                    Text("Veri Kaynakları:", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("• Namaz Vakitleri: Astronomik güneş açısı hesaplama motoru (Diyanet, MWL, ISNA, Ümmü'l-Kura, Mısır).", color = c.textSecondary, fontSize = 12.sp)
                    Text("• Zikir ve Hadis Kaynakları: Sahîh-i Buhârî, Sahîh-i Müslim, Sünen-i Ebû Dâvûd, Tirmizî ve Nesâî sahih rivayetleri.", color = c.textSecondary, fontSize = 12.sp)
                    Text("İkonlar: Icons by SalahIcons.com — CC BY 4.0.", color = c.textSecondary, fontSize = 12.sp)
                    Text("Gizlilik: Konum bilgisi yalnızca namaz vakitleri ve kıble açısını cihazınızda hesaplamak için kullanılır.", color = c.textSecondary, fontSize = 12.sp)
                    HorizontalDivider(color = c.divider)
                    Text("Telif Hakları ve Yasal Bilgilendirme (FSEK / DMCA):", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = "• Bu uygulama tamamen ücretsiz, reklamsız ve kâr amacı gütmeyen bir hizmettir.\n" +
                            "• Harici Kur'an Mushaf/Meal PDF dosyaları uygulama paketinde yer almaz; yalnızca kullanıcının kendi talebiyle kişisel ibadet ve eğitim amacıyla cihazına indirilir.\n" +
                            "• 5846 sayılı FSEK ve DMCA uyarınca hak sahiplerinin bildirimi halinde ilgili bağlantı derhal kaldırılır.",
                        color = c.textSecondary,
                        fontSize = 11.5.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Kapat", color = c.gold) }
            }
        )
    }

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            BrandTitleHeader(title = com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage).settingsTitle, showBack = true, onBack = onBack)

            Text(
                text = "Uygulama tercihlerinizi yönetin.",
                color = c.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            Spacer(Modifier.height(10.dp))

            val s = com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage)


            Text(s.secNotificationsAudio, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
            TwoColumnIconGrid(
                items = listOf(
                    GridTileItem("Vakit Bildirimleri", icon = Icons.Filled.Notifications) { onOpenNotifications() },
                    GridTileItem("Ses Ayarları", icon = Icons.Filled.VolumeUp) { showAudioDialog = true },
                    GridTileItem("Hatırlatıcılar", icon = Icons.Filled.NotificationsActive) { showZikirReminderDialog = true },
                    GridTileItem("Son Alarm Kayıtları", icon = Icons.Filled.History) { showAlarmDiagDialog = true }
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(10.dp))
            Text(s.secWidgetAppearance, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
            TwoColumnIconGrid(
                items = listOf(
                    GridTileItem("Widget & Bildirim Stili", icon = Icons.Filled.Widgets) { onOpenWidgets() },
                    GridTileItem("Görünüm & Tema", icon = Icons.Filled.Palette) { showAppearanceDialog = true },
                    GridTileItem("Görünür Sekmeler", icon = Icons.Filled.ViewModule) { showSectionsDialog = true },
                    GridTileItem("Zikirmatik Temaları", icon = Icons.Filled.AutoAwesome) { showZikirmatikStyleDialog = true }
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(10.dp))
            Text(s.secLocationTimes, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
            TwoColumnIconGrid(
                items = listOf(
                    GridTileItem("Şehir & İlçe", icon = Icons.Filled.LocationOn) { showCityDialog = true },
                    GridTileItem("Namaz Vakitleri", icon = Icons.Filled.Mosque) { showPrayerCalcDialog = true }
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(10.dp))
            Text(s.secLanguageApp, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
            TwoColumnIconGrid(
                items = listOf(
                    GridTileItem("Nasıl Kullanılır?", icon = Icons.Filled.Lightbulb) { onShowTips() },
                    GridTileItem("Kurulum Sihirbazı", icon = Icons.Filled.Tune) { onRestartOnboarding() },
                    GridTileItem("Güncelleme Kontrol", icon = Icons.Filled.SystemUpdate) { onCheckUpdate() },
                    GridTileItem("Yardım & Görüş", icon = Icons.Filled.HelpOutline) { onOpenHelp() },
                    GridTileItem("Hakkında", icon = Icons.Filled.Info) { showAboutDialog = true }
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(10.dp))
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.OndemandVideo, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Günlük Sohbet ve Ders Önerisi", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        Text("Tevhid ve Sünnet kanalından günlük ders bildirimi", color = c.textSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = prefs.dailyLectureSuggestionEnabled,
                        onCheckedChange = onSetDailyLecture,
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(s.obFridayQuestion, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                        Text(s.obFridaySubtitle, color = c.textSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = prefs.fridaySunnahReminderEnabled,
                        onCheckedChange = onToggleFridaySunnah,
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingValue: String? = null,
    onClick: () -> Unit
) {
    val c = LocalHaydiColors.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.cardBg)
            .border(1.dp, c.goldBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
            Text(subtitle, color = c.textSecondary, fontSize = 11.5.sp)
        }
        if (trailingValue != null) {
            Text(trailingValue, color = c.gold, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(end = 4.dp))
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SettingsInnerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val c = LocalHaydiColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
            Text(subtitle, color = c.textSecondary, fontSize = 11.sp)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
    }
}
