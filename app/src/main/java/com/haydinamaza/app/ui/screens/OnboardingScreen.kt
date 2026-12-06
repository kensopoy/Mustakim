package com.haydinamaza.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import com.haydinamaza.app.R
import com.haydinamaza.app.model.*
import com.haydinamaza.app.service.QiblaSensorManager
import com.haydinamaza.app.ui.components.CityPickerDialog
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    prefs: AppPreferences,
    onSelectCityDistrict: (City, String) -> Unit,
    onRequestGps: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLanguage: (String) -> Unit = {},
    onToggleMasterNotif: (Boolean) -> Unit = {},
    onSelectReminderMinutes: (Int) -> Unit = {},
    onSetCalculationMethod: (CalculationMethod) -> Unit = {},
    onSetSoundMode: (NotificationSoundMode) -> Unit = {},
    onSelectAdhanIndex: (Int) -> Unit = {},
    onToggleQuranReminder: (Boolean) -> Unit = {},
    onToggleFridaySunnah: (Boolean) -> Unit = {},
    onPickCustomAudio: (String, String) -> Unit = { _, _ -> },
    onSetVolume: (Float) -> Unit = {},
    onSetAppearance: (Float, Boolean) -> Unit = { _, _ -> },
    onSetZikirReminder: (ZikirPeriod, Boolean, Int, Int) -> Unit = { _, _, _, _ -> },
    onSetZikirLocalSettings: (Boolean, Boolean, Boolean, Boolean, Boolean, Int) -> Unit = { _, _, _, _, _, _ -> },
    onSetVirtueReminder: (Boolean, Int, ZikirNotificationDisplayMode, Boolean) -> Unit = { _, _, _, _ -> },
    onSetPeriodicVoiceZikir: (Boolean, Int) -> Unit = { _, _ -> },
    onSetDailyLecture: (Boolean) -> Unit = {},
    isTestingAudio: Boolean = false,
    onTestAudio: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    onSetWidgetOpacity: (Float) -> Unit = {},
    onSetAccentColor: (Long) -> Unit = {},
    onSetWidgetNotifStyle: (WidgetNotificationStyle) -> Unit = {},
    onOpenWidgetsAfterFinish: () -> Unit = {},
    onToggleSection: (String, Boolean) -> Unit = { _, _ -> },
    onSetEnabledSections: (Set<String>) -> Unit = {},
    canSkip: Boolean = false,
    onFinish: () -> Unit
) {
    val c = LocalHaydiColors.current
    val s = com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage)
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var acceptedLegalTerms by remember { mutableStateOf(prefs.onboardingCompleted) }
    val scope = rememberCoroutineScope()
    var showCityPicker by remember { mutableStateOf(false) }
    var showFridayDialog by remember { mutableStateOf(false) }
    var showOverlayGuideDialog by remember { mutableStateOf(false) }
    var permGuideTitle by remember { mutableStateOf<String?>(null) }
    var permGuideBody by remember { mutableStateOf("") }
    var permGuideAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val displayName = runCatching {
                context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
            }.getOrNull() ?: uri.lastPathSegment ?: "Özel Ses"
            onPickCustomAudio(uri.toString(), displayName)
            Toast.makeText(context, "Seçilen ses: $displayName", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    if (showOverlayGuideDialog) {
        val appName = stringResource(id = R.string.app_name)
        AlertDialog(
            onDismissRequest = { showOverlayGuideDialog = false },
            containerColor = c.cardBg,
            title = { Text("Üstte Gösterme İzni", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Açılan listeden sadece $appName seçmeniz yeterlidir.",
                    color = c.textPrimary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showOverlayGuideDialog = false
                        val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                        runCatching { context.startActivity(i) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Ayara Git") }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayGuideDialog = false }) { Text("Kapat", color = c.textSecondary) }
            }
        )
    }

    var hasNotifPerm by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }
    var hasLocPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var ignoringBattery by remember {
        mutableStateOf(
            context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == true
        )
    }
    var hasOverlayPerm by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else true
                hasLocPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                ignoringBattery = context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == true
                hasOverlayPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val allPermsGranted = hasNotifPerm && hasLocPerm && ignoringBattery && hasOverlayPerm

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasNotifPerm = it
    }
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
        hasLocPerm = map.values.any { it }
        if (hasLocPerm) onRequestGps()
    }

    val sensorManager = remember { QiblaSensorManager(context) }
    val compassState by sensorManager.state.collectAsState()
    DisposableEffect(step) {
        if (step == 4) sensorManager.start()
        onDispose { sensorManager.stop() }
    }

    if (permGuideTitle != null) {
        AlertDialog(
            onDismissRequest = { permGuideTitle = null },
            containerColor = c.cardBg,
            title = { Text(permGuideTitle!!, color = c.gold, fontWeight = FontWeight.Bold) },
            text = { Text(permGuideBody, color = c.textPrimary, fontSize = 14.sp, lineHeight = 20.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        val act = permGuideAction
                        permGuideTitle = null
                        act?.invoke()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Tamam", fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showFridayDialog) {
        FridaySunnahDialog(onDismiss = { showFridayDialog = false })
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = prefs.cityName,
            onDismiss = { showCityPicker = false },
            onSelectCityDistrict = onSelectCityDistrict,
            onUseGps = {
                if (hasLocPerm) onRequestGps()
                else locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }
        )
    }

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_tevhid_sunnet),
                contentDescription = "Tevhid ve Sünnet Logosu",
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .border(2.dp, c.gold, CircleShape)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Müstakim Kurulum",
                color = c.textPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))

            // 5 adımlı gösterge
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..4) {
                    Box(
                        modifier = Modifier
                            .width(if (i == step) 26.dp else 10.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (i <= step) c.gold else c.cardElevated)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (step) {
                    0 -> {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Dil Seçimi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    Triple("tr", "🇹🇷", "Türkçe"),
                                    Triple("az", "🇦🇿", "Azərbaycan dili")
                                ).forEach { (code, flag, label) ->
                                    val sel = prefs.appLanguage == code
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (sel) c.gold else c.cardElevated)
                                            .border(1.2.dp, if (sel) c.gold else c.goldBorder, RoundedCornerShape(12.dp))
                                            .clickable { onSelectLanguage(code) }
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(flag, fontSize = 18.sp)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            color = if (sel) c.onGold else c.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = c.gold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(s.obStep1Title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = s.obStep1Desc,
                                color = c.textSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.cardElevated)
                                    .border(1.dp, c.gold, RoundedCornerShape(12.dp))
                                    .clickable { showCityPicker = true }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Place, contentDescription = null, tint = c.gold)
                                Spacer(Modifier.width(10.dp))
                                Text(prefs.cityName, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, modifier = Modifier.weight(1f))
                                Text("Değiştir", color = c.gold, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    if (hasLocPerm) onRequestGps()
                                    else locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, c.goldBorder)
                            ) {
                                Icon(Icons.Filled.MyLocation, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Konumumu GPS ile Bul", color = c.gold)
                            }
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Hızlı Kurulum", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Diyanet vakitleri, sesli kalan süre ve tüm temel bölümleri otomatik seçerek kurulumu hızla tamamlayın.",
                                color = c.textSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onSetCalculationMethod(CalculationMethod.DIYANET)
                                    onSetSoundMode(NotificationSoundMode.VOICE_COUNTDOWN)
                                    onSelectReminderMinutes(10)
                                    onToggleMasterNotif(true)
                                    onSetEnabledSections(AppSection.defaultKeys)
                                    if (allPermsGranted || canSkip) {
                                        onFinish()
                                    } else {
                                        Toast.makeText(context, "Zorunlu izinler için 2. adıma geçildi.", Toast.LENGTH_SHORT).show()
                                        step = 1
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Benim İçin Seç (Hızlı Kurulum)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                        }
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text(s.obCalcMethodTitle, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(6.dp))
                            CalculationMethod.entries.forEach { m ->
                                val sel = prefs.calculationMethod == m
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) c.gold.copy(alpha = 0.16f) else Color.Transparent)
                                        .clickable { onSetCalculationMethod(m) }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = sel,
                                        onClick = { onSetCalculationMethod(m) },
                                        colors = RadioButtonDefaults.colors(selectedColor = c.gold, unselectedColor = c.textSecondary)
                                    )
                                    Text(m.displayName, color = if (sel) c.gold else c.textPrimary, fontSize = 12.5.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }

                    1 -> {
                        // Kilit ekranı izni dahil
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = c.gold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(s.obStep2Title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(Modifier.height(6.dp))
                            PermissionStepButton(
                                title = "Bildirim İzni",
                                granted = hasNotifPerm,
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            PermissionStepButton(
                                title = "Konum İzni (Kıble ve GPS)",
                                granted = hasLocPerm,
                                onClick = {
                                    locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            PermissionStepButton(
                                title = "Arka Plan Bildirim Uyumluluğu",
                                granted = ignoringBattery,
                                onClick = {
                                    permGuideTitle = "Arka Plan Bildirim İzni"
                                    permGuideBody = "Açılan ekranda lütfen KISITLAMA YOK SEÇİN."
                                    permGuideAction = {
                                        runCatching {
                                            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        }
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            PermissionStepButton(
                                title = "Tüm Uygulamaların Üzerinde Göster",
                                granted = hasOverlayPerm,
                                onClick = {
                                    permGuideTitle = "Üzerinde Gösterme İzni"
                                    permGuideBody = "Açılan listeden SADECE MÜSTAKİM UYGULAMASINI SEÇİN."
                                    permGuideAction = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                            runCatching {
                                                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                                context.startActivity(intent)
                                            }
                                        }
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            PermissionStepButton(
                                title = "Kilit Ekranında Gösterme İzni",
                                granted = false,
                                onClick = {
                                    permGuideTitle = "Kilit Ekranı & Diğer İzinler"
                                    permGuideBody = "Diğer İzinler > Kilit Ekranında Görüntüleme, Açılır Pencereleri Gösterme, Ana Ekran Kısa Yolları ve diğer her şeye izin verebilirsiniz."
                                    permGuideAction = {
                                        val opened = runCatching {
                                            val miui = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                                                setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
                                                putExtra("extra_pkgname", context.packageName)
                                            }
                                            context.startActivity(miui)
                                        }.isSuccess
                                        if (!opened) {
                                            runCatching {
                                                val fallback = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                }
                                                context.startActivity(fallback)
                                            }
                                        }
                                    }
                                }
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Not: Zikir ve fazilet hatırlatıcılarının diğer uygulamaların altında kalmadan en önde açılabilmesi için tüm izinlerin onaylanması zorunludur.",
                                color = if (allPermsGranted) Color(0xFF4ADE80) else c.goldLight,
                                fontSize = 11.5.sp
                            )
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Namaz Vakitleri & Bildirim Ayarları", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Vakit Bildirimleri Açık", color = c.textPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = prefs.masterNotificationsEnabled,
                                    onCheckedChange = onToggleMasterNotif,
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Vakit Öncesi Hatırlatma", color = c.textSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(5, 10, 15, 20, 30).forEach { min ->
                                    val sel = prefs.reminderMinutesBefore == min
                                    OutlinedButton(
                                        onClick = { onSelectReminderMinutes(min) },
                                        border = BorderStroke(1.dp, if (sel) c.gold else c.goldBorder),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) { Text("${min}dk", color = if (sel) c.gold else c.textPrimary, fontSize = 11.sp) }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Hesaplama Yöntemi", color = c.textSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(4.dp))
                            CalculationMethod.entries.forEach { method ->
                                OnboardingRadioRow(
                                    label = method.displayName,
                                    selected = prefs.calculationMethod == method,
                                    onClick = { onSetCalculationMethod(method) }
                                )
                            }
                        }
                        GoldCard(modifier = Modifier.fillMaxWidth()) {

                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Kilit Ekranında Gösterme İzni", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                    Text("Kilit ekranında vakitlerin ve bildirimlerin görünmesi için 'Kilit ekranında göster' iznini açın.", color = c.textSecondary, fontSize = 11.5.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        val opened = runCatching {
                                            val miui = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                                                setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
                                                putExtra("extra_pkgname", context.packageName)
                                            }
                                            context.startActivity(miui)
                                        }.isSuccess
                                        if (!opened) {
                                            runCatching {
                                                val fallback = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                }
                                                context.startActivity(fallback)
                                            }
                                        }
                                    },
                                    border = BorderStroke(1.dp, c.goldBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("İzin Ver", color = c.gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Kur'an Okuma Motivasyonu", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Beni motive et, takip et ve ara verdiğimde uyar",
                                        color = c.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Düzenli okuduğunda serini tebrik eder; birkaç gün ara verdiğinde 'Şu kadar gündür Kur'an okumadın' hatırlatmasıyla teşvik eder.",
                                        color = c.textSecondary,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Switch(
                                    checked = prefs.quranReminderEnabled,
                                    onCheckedChange = onToggleQuranReminder,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF10B981))
                                )
                            }
                            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (prefs.appLanguage == "az") "Cümə vaxtında Cümə namazı sünnələri haqqında məlumat görmək istəyirsiniz?" else "Cuma vaktinde Cuma namazı sünnetleri ile ilgili bilgi görmek ister misiniz?", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Perşembe akşamından Cuma akşamına kadar ana sayfada göster ve hatırlat", color = c.textSecondary, fontSize = 11.5.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                Switch(
                                    checked = prefs.fridaySunnahReminderEnabled,
                                    onCheckedChange = onToggleFridaySunnah,
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                        }
                    }

                    2 -> {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = c.gold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(s.obStep3Title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(Modifier.height(10.dp))
                            Text("Ses Düzeyi: %${(prefs.appAudioVolume * 100).roundToInt()}", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                            Slider(
                                value = prefs.appAudioVolume,
                                onValueChange = onSetVolume,
                                valueRange = 0.1f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("Ezan ve Bildirim Sesi Tercihi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            NotificationSoundMode.entries.forEach { mode ->
                                OnboardingRadioRow(
                                    label = mode.displayName,
                                    selected = prefs.notificationSoundMode == mode,
                                    onClick = { onSetSoundMode(mode) }
                                )
                            }
                            if (prefs.notificationSoundMode == NotificationSoundMode.SHORT_ADHAN) {
                                Spacer(Modifier.height(6.dp))
                                Text("Ezan Makamı Seçimi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    (1..6).forEach { idx ->
                                        val sel = prefs.selectedAdhanIndex == idx
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (sel) c.gold else c.cardElevated)
                                                .border(1.dp, if (sel) c.gold else c.goldBorder, RoundedCornerShape(8.dp))
                                                .clickable { onSelectAdhanIndex(idx) }
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("$idx", color = if (sel) c.onGold else c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onTestAudio,
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp),
                                border = BorderStroke(1.dp, c.gold)
                            ) {
                                Icon(
                                    imageVector = if (isTestingAudio) Icons.Filled.StopCircle else Icons.Filled.PlayCircle,
                                    contentDescription = null,
                                    tint = c.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isTestingAudio) "Önizlemeyi Durdur" else "Ezan/Uyarıyı Test Et",
                                    color = c.gold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 8.dp))
                            Text("Uygulama Dili", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            OnboardingRadioRow(label = "Türkçe", selected = true, onClick = {})
                        }
                    }

                    3 -> {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = c.gold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(s.obStep4Title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Tema", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            ThemeMode.entries.forEach { mode ->
                                OnboardingRadioRow(
                                    label = mode.displayName,
                                    selected = prefs.themeMode == mode,
                                    onClick = { onSelectTheme(mode) }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Yazı Ölçeği: ${(prefs.uiFontScale * 100).roundToInt()}%", color = c.textPrimary, fontSize = 13.sp)
                            Slider(
                                value = prefs.uiFontScale,
                                onValueChange = { onSetAppearance(it, prefs.highContrastEnabled) },
                                valueRange = 0.85f..1.25f,
                                colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Yüksek Kontrast", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.5.sp)
                                Switch(
                                    checked = prefs.highContrastEnabled,
                                    onCheckedChange = { onSetAppearance(prefs.uiFontScale, it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                        }


                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Ana Tema Rengi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Spacer(Modifier.height(8.dp))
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
                                                if (sel) Icon(Icons.Filled.Check, contentDescription = name, tint = Color.White, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Seçilen Tema Rengi — Bu renk uygulamanın ana temasında kullanılacak.", color = c.textSecondary, fontSize = 11.5.sp)
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Widget & Kilit Ekranı Bildirim Stili", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Spacer(Modifier.height(6.dp))
                            WidgetNotificationStyle.entries.forEach { st ->
                                OnboardingRadioRow(
                                    label = st.label,
                                    selected = prefs.widgetNotificationStyle == st,
                                    onClick = { onSetWidgetNotifStyle(st) }
                                )
                            }
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Widgets, contentDescription = null, tint = c.gold)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Widget Araçları (3 Farklı Boyut)", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("İkon Süre, Geniş Yatay ve 4x6/4x7/5x9 Elastik Dikey Vakit Listesi widget'larını ekleyebilirsiniz.", color = c.textSecondary, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF1E3A5F), Color(0xFF2D1B4E), Color(0xFF0F292E))))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.cardElevated.copy(alpha = prefs.widgetOpacity))
                                        .border(1.2.dp, c.gold, RoundedCornerShape(14.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Örnek Widget Önizleme", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Öğle namazına 1 saat 12 dk kaldı", color = c.goldLight, fontSize = 11.5.sp)
                                    }
                                    Text("12:51", color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Widget Opaklığı: %${(prefs.widgetOpacity * 100).roundToInt()}",
                                color = c.gold,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Slider(
                                value = prefs.widgetOpacity,
                                onValueChange = onSetWidgetOpacity,
                                valueRange = 0.15f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold)
                            )
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = {
                                    onFinish()
                                    onOpenWidgetsAfterFinish()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, c.gold)
                            ) {
                                Text("Kurulumu Bitir ve Widget Ekleme Ekranını Aç", color = c.gold, fontSize = 12.sp)
                            }
                        }
                    }

                    4 -> {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = c.gold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(s.obStep5Title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sabah Zikirleri Hatırlatması", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                    Text(String.format("Her gün %02d:%02d", prefs.morningZikirHour, prefs.morningZikirMinute), color = c.textSecondary, fontSize = 11.5.sp)
                                }
                                Switch(
                                    checked = prefs.morningZikirReminderEnabled,
                                    onCheckedChange = { onSetZikirReminder(ZikirPeriod.MORNING, it, prefs.morningZikirHour, prefs.morningZikirMinute) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Akşam Zikirleri Hatırlatması", color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                    Text(String.format("Her gün %02d:%02d", prefs.eveningZikirHour, prefs.eveningZikirMinute), color = c.textSecondary, fontSize = 11.5.sp)
                                }
                                Switch(
                                    checked = prefs.eveningZikirReminderEnabled,
                                    onCheckedChange = { onSetZikirReminder(ZikirPeriod.EVENING, it, prefs.eveningZikirHour, prefs.eveningZikirMinute) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Zikir & Fazilet Hatırlatıcısı ve Görünüm", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Gün İçi Fazilet Hatırlatıcısı", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Switch(
                                    checked = prefs.zikirVirtueEnabled,
                                    onCheckedChange = { onSetVirtueReminder(it, prefs.zikirVirtueIntervalHours, prefs.zikirVirtueDisplayMode, prefs.zikirVirtueAutoSpeak) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Hatırlatma Çıkınca Sesli Dinle", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Switch(
                                    checked = prefs.zikirVirtueAutoSpeak,
                                    onCheckedChange = { onSetVirtueReminder(prefs.zikirVirtueEnabled, prefs.zikirVirtueIntervalHours, prefs.zikirVirtueDisplayMode, it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Arapça Metni Göster", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Switch(
                                    checked = prefs.zikirShowArabic,
                                    onCheckedChange = { onSetZikirLocalSettings(it, prefs.zikirShowTransliteration, prefs.zikirVibrationEnabled, prefs.zikirKeepScreenOn, prefs.zikirmatikSoundEnabled, prefs.zikirAutoIntervalSec) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Okunuş (Latin) Göster", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Switch(
                                    checked = prefs.zikirShowTransliteration,
                                    onCheckedChange = { onSetZikirLocalSettings(prefs.zikirShowArabic, it, prefs.zikirVibrationEnabled, prefs.zikirKeepScreenOn, prefs.zikirmatikSoundEnabled, prefs.zikirAutoIntervalSec) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Zikirmatik Tık Sesi ve Titreşim", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Switch(
                                    checked = prefs.zikirmatikSoundEnabled,
                                    onCheckedChange = { onSetZikirLocalSettings(prefs.zikirShowArabic, prefs.zikirShowTransliteration, it, prefs.zikirKeepScreenOn, it, prefs.zikirAutoIntervalSec) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }

                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Sesli Arka Plan Zikir Hatırlatıcısı", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Subhanallah, Elhamdulillah, La ilahe illallah, Allahu Ekber ve Salavat'ı seçtiğiniz aralıkta arka planda 1 kez sesli hatırlatır.",
                                color = c.textSecondary,
                                fontSize = 11.5.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Sesli Hatırlatıcı Aktif", color = c.textPrimary, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Switch(
                                    checked = prefs.periodicVoiceZikirEnabled,
                                    onCheckedChange = { onSetPeriodicVoiceZikir(it, prefs.periodicVoiceZikirMinutes) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                            if (prefs.periodicVoiceZikirEnabled) {
                                var pvUnit by remember { mutableIntStateOf(if (prefs.periodicVoiceZikirMinutes >= 1440) 2 else if (prefs.periodicVoiceZikirMinutes >= 60) 1 else 0) }
                                var pvVal by remember { mutableStateOf(if (pvUnit == 2) (prefs.periodicVoiceZikirMinutes / 1440).toString() else if (pvUnit == 1) (prefs.periodicVoiceZikirMinutes / 60).toString() else prefs.periodicVoiceZikirMinutes.toString()) }
                                val pvUnits = listOf("Dakika", "Saat", "Gün")
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    pvUnits.forEachIndexed { idx, lbl ->
                                        val sel = pvUnit == idx
                                        OutlinedButton(
                                            onClick = { pvUnit = idx },
                                            modifier = Modifier.weight(1f),
                                            border = BorderStroke(1.dp, if (sel) c.gold else c.goldBorder),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 3.dp)
                                        ) { Text(lbl, color = if (sel) c.gold else c.textPrimary, fontSize = 11.5.sp) }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = pvVal,
                                        onValueChange = { txt ->
                                            val clean = txt.filter { it.isDigit() }.take(3)
                                            pvVal = clean
                                            val n = clean.toIntOrNull()
                                            if (n != null && n > 0) {
                                                val totalM = when (pvUnit) {
                                                    2 -> n * 1440
                                                    1 -> n * 60
                                                    else -> n.coerceAtLeast(1)
                                                }
                                                onSetPeriodicVoiceZikir(true, totalM)
                                            }
                                        },
                                        label = { Text("Süre (${pvUnits[pvUnit]})", fontSize = 11.5.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Bana Günlük Sohbet ve Ders Öner", color = c.goldLight, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    Text("Tevhid ve Sünnet YouTube kanalından günlük ders önerisi al", color = c.textSecondary, fontSize = 11.5.sp)
                                }
                                Switch(
                                    checked = prefs.dailyLectureSuggestionEnabled,
                                    onCheckedChange = onSetDailyLecture,
                                    colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                )
                            }
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Gavel, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Telif Hakları ve Yasal Bilgilendirme", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "• Müstakim tamamen ücretsiz, reklamsız ve kâr amacı gütmeyen bir hayır uygulamasıdır.\n" +
                                    "• Uygulama içinde Kur'an Mushafı, meal veya ses dosyası ticari amaçla dağıtılmaz; harici kaynaklardaki PDF dosyaları yalnızca kullanıcının kendi isteğiyle kişisel ibadet ve eğitim amacıyla cihazına indirilir.\n" +
                                    "• 5846 sayılı Fikir ve Sanat Eserleri Kanunu (FSEK) ve uluslararası telif hakları uyarınca, hak sahiplerinin bildirimi halinde ilgili bağlantılar derhal kaldırılır.\n" +
                                    "• Namaz vakitleri ve kıble yönü bilgilendirme amaçlıdır.",
                                color = c.textSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (acceptedLegalTerms) c.gold.copy(alpha = 0.14f) else c.cardElevated)
                                    .border(1.dp, if (acceptedLegalTerms) c.gold else c.goldBorder, RoundedCornerShape(10.dp))
                                    .clickable { acceptedLegalTerms = !acceptedLegalTerms }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = acceptedLegalTerms,
                                    onCheckedChange = { acceptedLegalTerms = it },
                                    colors = CheckboxDefaults.colors(checkedColor = c.gold, checkmarkColor = c.onGold)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Yukarıdaki telif hakları ve kullanım koşullarını okudum, kabul ediyorum.",
                                    color = c.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Cuma Günü Sünnetleri ve Faziletleri", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        }


                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Uygulamada Görünecek Bölümler", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "İhtiyacınız olmayan sekmeleri gizleyebilir, dilediğiniz zaman Ayarlar'dan tekrar açabilirsiniz.",
                                color = c.textSecondary,
                                fontSize = 11.5.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { onSetEnabledSections(setOf(AppSection.ZIKIR.key)) },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 40.dp),
                                border = BorderStroke(1.dp, c.goldBorder)
                            ) {
                                Text("Sadece Ana Sayfa & Zikirler Kalsın", color = c.goldLight, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            AppSection.entries.forEach { sec ->
                                val active = sec.key in prefs.enabledSections
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sec.label, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text(sec.description, color = c.textSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = active,
                                        onCheckedChange = { onToggleSection(sec.key, it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                                    )
                                }
                            }
                        }

                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Kıble Pusulası Kalibrasyonu", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Telefonunuzu havada '8' şeklinde birkaç kez çevirerek pusulayı kalibre edebilirsiniz.",
                                color = c.textSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (!compassState.hasCompassSensor) "Pusula sensörü bulunamadı" else if (compassState.needsCalibration) "Kalibrasyon Önerilir (8 çizin)" else "Sensör Hazır (${compassState.azimuthDegrees.toInt()}°)",
                                color = c.goldLight,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (canSkip) {
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            if (!acceptedLegalTerms) {
                                step = 4
                                android.widget.Toast.makeText(context, "Devam etmek için Telif Hakları onayını işaretleyin.", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                android.widget.Toast.makeText(context, "Bilgileriniz kaydedilmez veya 3. kişiler ile paylaşılmaz.", android.widget.Toast.LENGTH_LONG).show()
                                onFinish()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, c.goldBorder)
                    ) {
                        Icon(Icons.Filled.FastForward, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Kurulumu Zaten Yaptım — Bu Adımı Geç", color = c.gold, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        border = BorderStroke(1.dp, c.goldBorder)
                    ) {
                        Text(s.obBack, color = c.textPrimary)
                    }
                }
                val canAdvance = when (step) {
                    1 -> allPermsGranted || canSkip
                    4 -> allPermsGranted || canSkip
                    4 -> acceptedLegalTerms
                    else -> true
                }
                Button(
                    onClick = {
                        if (step < 4) step++ else {
                            android.widget.Toast.makeText(context, "Bilgileriniz kaydedilmez veya 3. kişiler ile paylaşılmaz.", android.widget.Toast.LENGTH_LONG).show()
                            onFinish()
                        }
                    },
                    enabled = canAdvance,
                    modifier = Modifier.weight(1.5f).defaultMinSize(minHeight = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.gold,
                        contentColor = c.onGold,
                        disabledContainerColor = c.cardElevated,
                        disabledContentColor = c.textSecondary
                    )
                ) {
                    Text(
                        text = if (step < 4) "Devam Et" else "Kurulumu Tamamla",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingRadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalHaydiColors.current
    val s = com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage)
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
private fun PermissionStepButton(title: String, granted: Boolean, onClick: () -> Unit) {
    val c = LocalHaydiColors.current
    val s = com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (granted) Color(0xFF102A24) else c.cardElevated)
            .border(1.dp, if (granted) Color(0xFF4ADE80) else c.goldBorder, RoundedCornerShape(12.dp))
            .clickable(enabled = !granted, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
            contentDescription = null,
            tint = if (granted) Color(0xFF4ADE80) else c.gold
        )
        Spacer(Modifier.width(10.dp))
        Text(title, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(
            text = if (granted) "Onaylı ✓" else "İzin Ver",
            color = if (granted) Color(0xFF4ADE80) else c.gold,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}
