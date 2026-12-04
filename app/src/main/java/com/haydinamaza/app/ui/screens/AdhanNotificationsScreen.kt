package com.haydinamaza.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.haydinamaza.app.model.*
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.viewmodel.HomeUiState

@Composable
fun AdhanNotificationsScreen(
    homeState: HomeUiState,
    prefs: AppPreferences,
    isTestingAudio: Boolean,
    onBack: (() -> Unit)? = null,
    onToggleMaster: (Boolean) -> Unit,
    onTogglePrayer: (PrayerName, Boolean) -> Unit,
    onSelectSoundMode: (NotificationSoundMode) -> Unit,
    onSelectAdhanIndex: (Int) -> Unit = {},
    onPickRingtone: (String, String) -> Unit,
    onPickCustomAudio: (String, String) -> Unit,
    onTestAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onSelectReminderMinutes: (Int) -> Unit,
    onSelectSilentBehavior: (SilentModeBehavior) -> Unit,
    onToggleOngoingPrayerNotif: (Boolean) -> Unit = {}
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    var hasNotifPerm by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasNotifPerm = granted }

    // Sistem Zil Sesi Seçici (Telefonun tüm bildirim / zil sesleri)
    @Suppress("DEPRECATION")
    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri != null) {
                val ringtone = RingtoneManager.getRingtone(context, uri)
                val title = ringtone?.getTitle(context) ?: "Seçilen Zil Sesi"
                onPickRingtone(uri.toString(), title)
            }
        }
    }

    // Cihazdan MP3 / WAV seçici
    val audioPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            var fileName = "Özel Ses Dosyası"
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx >= 0) {
                        fileName = cursor.getString(nameIdx) ?: fileName
                    }
                }
            }
            onPickCustomAudio(uri.toString(), fileName)
        }
    }

    var showReminderMenu by remember { mutableStateOf(false) }
    var showSilentDialog by remember { mutableStateOf(false) }

    if (showSilentDialog) {
        AlertDialog(
            onDismissRequest = { showSilentDialog = false },
            containerColor = c.cardBg,
            title = { Text("Sessiz Mod Davranışı", color = c.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SilentModeBehavior.entries.forEach { b ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectSilentBehavior(b)
                                    showSilentDialog = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            RadioButton(
                                selected = prefs.silentModeBehavior == b,
                                onClick = {
                                    onSelectSilentBehavior(b)
                                    showSilentDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = c.gold)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(b.displayName, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(b.description, color = c.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSilentDialog = false }) { Text("Tamam", color = c.gold) }
            }
        )
    }

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp)
        ) {
            BrandTitleHeader(
                title = "Vakit Bildirimleri",
                showBack = onBack != null,
                onBack = onBack
            )

            Text(
                text = "Seçmeli zil sesi, sesli kalan süre ve tüm telefonlara uyumlu bildirim ayarları.",
                color = c.textSecondary,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Spacer(Modifier.height(10.dp))
                GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text("Android bildirim izni gerekli", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Namaz vakti bildirimlerinin zamanında ulaşabilmesi için bildirim izni vermeniz gerekir.", color = c.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                    ) { Text("Bildirim İzni Ver") }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 1. Namaz Vakti Bildirimleri
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Namaz Vakti Bildirimleri", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Text("Tümünü Aç", color = c.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.width(6.dp))
                    Switch(
                        checked = prefs.masterNotificationsEnabled,
                        onCheckedChange = onToggleMaster,
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                    )
                }

                HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 6.dp))

                homeState.todayTimes.fardItems.forEach { item ->
                    val enabled = prefs.isPrayerNotificationEnabled(item.prayer)
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Mosque, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(item.prayer.displayName, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text(item.formatted, color = c.textSecondary, fontSize = 14.sp, modifier = Modifier.padding(end = 12.dp))
                        Switch(
                            checked = enabled,
                            enabled = prefs.masterNotificationsEnabled,
                            onCheckedChange = { onTogglePrayer(item.prayer, it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 2. Uyarı ve Zil Sesi Seçimi (Ezan sesi yok -> Seçmeli Zil Sesi, Sesli Kalan Süre, Özel MP3/WAV, Düz Uyarı)
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ezan ve Bildirim Sesi Tercihi", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(Modifier.height(10.dp))

                // 2x2 grid for the 4 clean modes
                val modes = NotificationSoundMode.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in modes.chunked(2)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { mode ->
                                val active = prefs.notificationSoundMode == mode
                                val shape = RoundedCornerShape(14.dp)
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(shape)
                                        .background(if (active) c.gold.copy(alpha = 0.22f) else c.cardElevated)
                                        .border(BorderStroke(if (active) 1.5.dp else 0.8.dp, if (active) c.gold else c.goldBorder.copy(alpha = 0.4f)), shape)
                                        .clickable {
                                            onStopAudio()
                                            onSelectSoundMode(mode)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (mode) {
                                            NotificationSoundMode.SHORT_ADHAN -> Icons.Filled.Mosque
                                            NotificationSoundMode.LONG_ADHAN -> Icons.Filled.Campaign
                                            NotificationSoundMode.VOICE_COUNTDOWN -> Icons.Filled.RecordVoiceOver
                                            NotificationSoundMode.RINGTONE -> Icons.Filled.NotificationsActive
                                            NotificationSoundMode.CUSTOM_AUDIO -> Icons.Filled.AudioFile
                                            NotificationSoundMode.PLAIN_ALERT -> Icons.Filled.Notifications
                                        },
                                        contentDescription = null,
                                        tint = if (active) c.gold else c.textSecondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = mode.displayName,
                                        color = if (active) c.gold else c.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (prefs.notificationSoundMode == NotificationSoundMode.SHORT_ADHAN || prefs.notificationSoundMode == NotificationSoundMode.LONG_ADHAN) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (prefs.notificationSoundMode == NotificationSoundMode.SHORT_ADHAN) "Kısa Ezan Makamı Seçimi" else "Uzun Ezan Makamı Seçimi",
                        color = c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..6).forEach { idx ->
                            val sel = prefs.selectedAdhanIndex == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) c.gold else c.cardElevated)
                                    .border(1.dp, if (sel) c.gold else c.goldBorder.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        onStopAudio()
                                        onSelectAdhanIndex(idx)
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ezan $idx",
                                    color = if (sel) c.onGold else c.textPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = c.divider)

                // Seçme Zil Sesi -> Doğrudan Dosya Yöneticisi
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Bildirim Zil Sesi Seç")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                if (prefs.selectedRingtoneUri.isNotBlank()) {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(prefs.selectedRingtoneUri))
                                }
                            }
                            ringtonePickerLauncher.launch(intent)
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LibraryMusic, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Seçmeli Zil Sesi", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Seçili: ${prefs.selectedRingtoneName}", color = c.textSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }

                HorizontalDivider(color = c.divider)

                // Özel MP3 / WAV dosya seçimi
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            audioPickerLauncher.launch(arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/*"))
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Özel Dosya Seç (MP3 / WAV)", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            text = if (prefs.customAudioUri.isNotBlank()) "Seçili: ${prefs.customAudioName}" else "Cihazınızdan MP3 veya WAV seçin.",
                            color = c.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }

                HorizontalDivider(color = c.divider)

                // Test Dinleme
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onTestAudio)
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isTestingAudio) Icons.Filled.StopCircle else Icons.Filled.PlayCircle,
                        contentDescription = null,
                        tint = c.gold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTestingAudio) "Önizlemeyi Durdur" else "Ezan/Uyarıyı Test Et",
                            color = c.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = when (prefs.notificationSoundMode) {
                                NotificationSoundMode.SHORT_ADHAN -> "Seçilen Kısa Ezan (${prefs.selectedAdhanIndex}. Makam) sesini çalar."
                                NotificationSoundMode.LONG_ADHAN -> "Seçilen Uzun Ezan (${prefs.selectedAdhanIndex}. Makam) sesini çalar."
                                NotificationSoundMode.VOICE_COUNTDOWN -> "Sıradaki namaza kalan süreyi Türkçe erkek sesiyle söyler."
                                NotificationSoundMode.RINGTONE -> "Seçilen zil sesini test eder."
                                NotificationSoundMode.CUSTOM_AUDIO -> "Seçilen MP3 / WAV dosyasını test eder."
                                NotificationSoundMode.PLAIN_ALERT -> "Düz bildirim uyarı sesini test eder."
                            },
                            color = c.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3. Hatırlatma Ayarları
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Hatırlatma Ayarları", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Namazdan önce hatırlat", color = c.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Box {
                        OutlinedButton(
                            onClick = { showReminderMenu = true },
                            border = BorderStroke(1.dp, c.gold),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(if (prefs.reminderMinutesBefore == 0) "Kapalı" else "${prefs.reminderMinutesBefore} Dakika Önce", color = c.gold, fontSize = 12.sp)
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = showReminderMenu, onDismissRequest = { showReminderMenu = false }) {
                            listOf(0, 5, 10, 15, 20, 30).forEach { min ->
                                DropdownMenuItem(
                                    text = { Text(if (min == 0) "Kapalı" else "$min Dakika Önce") },
                                    onClick = {
                                        onSelectReminderMinutes(min)
                                        showReminderMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 8.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Güneş doğuşu hatırlatması", color = c.textPrimary, fontSize = 14.sp)
                        Text("Yalnızca güneş doğuşu bilgilendirmesidir.", color = c.textSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = prefs.sunriseReminderEnabled,
                        onCheckedChange = { onTogglePrayer(PrayerName.GUNES, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 4. Sessiz Mod + Tüm Telefonlarla Uyumlu Arka Plan Bildirim Ayarı
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), onClick = { showSilentDialog = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VolumeOff, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Telefon Sessiz Modundayken", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(prefs.silentModeBehavior.displayName, color = c.gold, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }


            Spacer(Modifier.height(12.dp))

            // 5. Kilit Ekranı / Bildirim Panelinde Sürekli Vakit Göster
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LockClock, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bildirimde Sürekli Vakit Göster", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "Kilit ekranında ve bildirim çekmecesinde sıradaki vakti ve 6 vakti sessizce sürekli gösterir.",
                            color = c.textSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                    Switch(
                        checked = prefs.ongoingPrayerNotificationEnabled,
                        onCheckedChange = onToggleOngoingPrayerNotif,
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Tüm Telefonlara Uyumlu Bildirimler", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Xiaomi, Samsung, Huawei, Oppo ve diğer cihazlarda pil tasarrufunun bildirimleri engellememesi için pil kısıtlamasını kapatabilirsiniz.",
                    color = c.textSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                val pm = context.getSystemService(PowerManager::class.java)
                val isUnrestricted = pm?.isIgnoringBatteryOptimizations(context.packageName) == true
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            }
                        },
                        border = BorderStroke(1.dp, c.gold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isUnrestricted) "Pil Kısıtı Yok ✓" else "Pil Kısıtını Kaldır", color = c.gold, fontSize = 11.5.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            }
                        },
                        border = BorderStroke(1.dp, c.goldBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Sistem Bildirimleri", color = c.textPrimary, fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}
