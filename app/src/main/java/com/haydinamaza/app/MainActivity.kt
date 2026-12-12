package com.haydinamaza.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import android.os.Build
import com.haydinamaza.app.model.ZikirNotificationDisplayMode
import com.haydinamaza.app.model.ReleaseNotesCatalog
import com.haydinamaza.app.model.ZikirPopupData
import com.google.firebase.messaging.FirebaseMessaging
import com.haydinamaza.app.service.AdhanScheduler
import com.haydinamaza.app.service.AlertSilenceManager
import com.haydinamaza.app.service.AppUpdateChecker
import com.haydinamaza.app.service.AppUpdateInfo
import com.haydinamaza.app.service.HaydiFirebaseMessagingService
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.screens.*
import com.haydinamaza.app.ui.theme.HaydiNamazaTheme
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.viewmodel.MainViewModel
import com.haydinamaza.app.viewmodel.QuranAudioViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val TIMES = "times"
    const val ZIKIR = "zikir"
    const val QURAN = "quran"
    const val QURAN_PRO = "quran_pro"
    const val QURAN_AUDIO_TEST = "quran_audio_test"
    const val LIBRARY = "library"
    const val MORE = "more"
    const val NOTIFICATIONS = "notifications"
    const val CALENDAR = "calendar"
    const val QIBLA = "qibla"
    const val ZIKIRMATIK = "zikirmatik"
    const val WIDGETS = "widgets"
    const val SETTINGS = "settings"
    const val LECTURES = "lectures"
    const val WOMEN = "women"
    const val HELP = "help"
}

private data class BottomTab(val route: String, val label: String, val icon: ImageVector? = null, @androidx.annotation.DrawableRes val iconRes: Int? = null, val badgeKey: String? = null)

class MainActivity : ComponentActivity() {

    private val pendingPopupFlow = MutableStateFlow<ZikirPopupData?>(null)
    private val pendingTabFlow = MutableStateFlow<String?>(null)
    private val pendingVideoIdFlow = MutableStateFlow<String?>(null)

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (AlertSilenceManager.isPlayingFlow.value &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_MUTE || keyCode == KeyEvent.KEYCODE_POWER)
        ) {
            AlertSilenceManager.silenceAll(applicationContext)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && AlertSilenceManager.isPlayingFlow.value &&
            (event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_MUTE || event.keyCode == KeyEvent.KEYCODE_POWER)
        ) {
            AlertSilenceManager.silenceAll(applicationContext)
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        HaydiFirebaseMessagingService.ensureChannel(applicationContext)
        runCatching { FirebaseMessaging.getInstance().subscribeToTopic("genel") }
        handleIncomingIntent(intent)

        setContent {
            val vm: MainViewModel = viewModel()
            val prefs by vm.preferences.collectAsState()
            var showLangCityDialog by remember { mutableStateOf(false) }
            var showLangCityPicker by remember { mutableStateOf(false) }
            val homeState by vm.homeState.collectAsState()
            val zikirPlayback by vm.zikirAudioPlayer.state.collectAsState()
            val locationStatus by vm.locationStatus.collectAsState()
            val gpsResolutionReq by vm.gpsResolutionRequest.collectAsState()
            val isTestingAdhan by vm.isTestingAdhan.collectAsState()
            val popupData by pendingPopupFlow.collectAsState()
            val initialTab by pendingTabFlow.collectAsState()
            val initialVideoId by pendingVideoIdFlow.collectAsState()
            val quranDownload by vm.quranDownload.collectAsState()
            val scope = rememberCoroutineScope()

            var reopenOnboarding by remember { mutableStateOf(false) }
                        val tipsSp = remember { getSharedPreferences("mustakim_tips", MODE_PRIVATE) }
                        var showTipsOverlay by remember { mutableStateOf(false) }
            var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
            var showUpdateDialog by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                availableUpdate = AppUpdateChecker.checkForUpdate(BuildConfig.VERSION_CODE)
            }
            val showUpdateNotes = false
            var openWidgetsAfterOnboarding by remember { mutableStateOf(false) }

            val gpsResolutionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                vm.onGpsResolutionResult(result.resultCode == Activity.RESULT_OK)
            }

            LaunchedEffect(gpsResolutionReq) {
                gpsResolutionReq?.let { req ->
                    gpsResolutionLauncher.launch(req)
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val obs = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) vm.setAppForeground(true)
                    else if (event == Lifecycle.Event.ON_PAUSE) vm.setAppForeground(false)
                }
                lifecycleOwner.lifecycle.addObserver(obs)
                onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
            }

            var showSplash by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(1000L)
                showSplash = false
            }

            androidx.compose.runtime.CompositionLocalProvider(com.haydinamaza.app.model.LocalAppStrings provides com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage)) {
            HaydiNamazaTheme(
                themeMode = prefs.themeMode,
                fontScale = prefs.uiFontScale,
                highContrast = prefs.highContrastEnabled,
                accentColorHex = prefs.accentColorHex
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (popupData != null || showTipsOverlay) Modifier.blur(12.dp) else Modifier)
                    ) {
                        if (!prefs.onboardingCompleted || reopenOnboarding) {
                            OnboardingScreen(
                                prefs = prefs,
                                onSelectCityDistrict = { city, dist -> vm.selectCityAndDistrict(city, dist) },
                                onRequestGps = { vm.refreshGpsLocation() },
                                onSelectTheme = { mode -> scope.launch { vm.prefsRepo.setThemeMode(mode) } },
                                onSelectLanguage = { lang ->
                                scope.launch {
                                    val changed = prefs.appLanguage != lang
                                    vm.prefsRepo.setAppLanguage(lang)
                                    com.haydinamaza.app.service.LocaleHelper.applyAppLocale(this@MainActivity, lang)
                                    if (lang == "az") {
                                        if (!prefs.cityName.contains("Azərbaycan") && !prefs.cityName.contains("Bak")) {
                                            vm.selectCityAndDistrict(com.haydinamaza.app.model.City(101, "Bakı (Azərbaycan)", 40.4093, 49.8671), "Yasamal")
                                        }
                                        vm.prefsRepo.setCalculationMethod(com.haydinamaza.app.model.CalculationMethod.AZERBAIJAN_QMI)
                                    } else if (prefs.calculationMethod == com.haydinamaza.app.model.CalculationMethod.AZERBAIJAN_QMI) {
                                        vm.prefsRepo.setCalculationMethod(com.haydinamaza.app.model.CalculationMethod.DIYANET)
                                    }
                                    com.haydinamaza.app.widget.WidgetUpdater.updateAll(this@MainActivity)
                                    if (changed) showLangCityDialog = true
                                }
                            },
                                onToggleMasterNotif = { scope.launch { vm.prefsRepo.setMasterNotifications(it) } },
                                onSelectReminderMinutes = { scope.launch { vm.prefsRepo.setReminderMinutes(it) } },
                                onSetCalculationMethod = { scope.launch { vm.prefsRepo.setCalculationMethod(it) } },
                                onSetSoundMode = { scope.launch { vm.prefsRepo.setNotificationSoundMode(it) } },
                                onSelectAdhanIndex = { scope.launch { vm.prefsRepo.setSelectedAdhanIndex(it) } },
                                onToggleQuranReminder = { scope.launch { vm.prefsRepo.setQuranReminderEnabled(it) } },
                                onSetVolume = { scope.launch { vm.prefsRepo.setAppAudioVolume(it) } },
                                onSetAppearance = { scale, hc -> scope.launch { vm.prefsRepo.setUiAppearance(scale, hc) } },
                                onSetZikirReminder = { p, e, h, m -> scope.launch { vm.prefsRepo.setZikirReminder(p, e, h, m) } },
                                onSetZikirLocalSettings = { showAr, showLa, vib, keepOn, snd, autoSec ->
                                    scope.launch { vm.prefsRepo.setZikirLocalSettings(showAr, showLa, vib, keepOn, snd, autoSec) }
                                },
                                onSetVirtueReminder = { en, hrs, mode, speak ->
                                    scope.launch { vm.prefsRepo.setZikirVirtueReminder(en, hrs, mode, speak) }
                                },
                                isTestingAudio = isTestingAdhan,
                                onTestAudio = { vm.testNotificationSound() },
                                onStopAudio = { vm.stopAdhanPreview() },
                                onSetPeriodicVoiceZikir = { en, mins -> scope.launch { vm.prefsRepo.setPeriodicVoiceZikir(en, mins) } },
                                onSetDailyLecture = { en -> scope.launch { vm.prefsRepo.setDailyLectureSuggestion(en) } },
                    onToggleFridaySunnah = { en -> scope.launch { vm.prefsRepo.setFridaySunnahReminderEnabled(en) } },
                                onSetWidgetOpacity = { scope.launch { vm.prefsRepo.setWidgetOpacity(it) } },
                                onSetAccentColor = { scope.launch { vm.prefsRepo.setAccentColorHex(it) } },
                                onSetWidgetNotifStyle = { scope.launch { vm.prefsRepo.setWidgetNotificationStyle(it) } },
                                onToggleOngoingPrayerNotif = { scope.launch { vm.prefsRepo.setOngoingPrayerNotification(it) } },
                                onToggleSection = { k, en -> scope.launch { vm.prefsRepo.setSectionEnabled(k, en) } },
                                onSetEnabledSections = { keys -> scope.launch { vm.prefsRepo.setEnabledSections(keys) } },
                                onOpenWidgetsAfterFinish = { openWidgetsAfterOnboarding = true },
                                canSkip = prefs.onboardingCompleted,
                                onFinish = {
                                    reopenOnboarding = false
                                    scope.launch {
                                        vm.prefsRepo.setOnboardingCompleted(true)

                                        vm.prefsRepo.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
                                    }
                                }
                            )
                        } else {
                            HaydiNamazaRoot(
                                vm = vm,
                                prefs = prefs,
                                homeState = homeState,
                                zikirPlayback = zikirPlayback,
                                locationStatus = locationStatus,
                                isTestingAdhan = isTestingAdhan,
                                hasAvailableUpdate = availableUpdate != null && prefs.dismissedUpdateVersionCode != (availableUpdate?.versionCode ?: -1),
                                onClickUpdateIcon = { showUpdateDialog = true },
                                onDismissUpdateBanner = {
                                    availableUpdate?.let { upd ->
                                        scope.launch { vm.prefsRepo.setDismissedUpdateVersionCode(upd.versionCode) }
                                    }
                                },
                                quranDownload = quranDownload,
                                onStartMushafDownload = { m, u -> vm.startMushafDownload(m, u) },
                                onClearMushafNotice = { vm.clearQuranDownloadNotice() },
                                initialVideoId = initialVideoId,
                                initialTab = if (openWidgetsAfterOnboarding) "widgets" else initialTab,
                                onConsumedTabNav = {
                                    openWidgetsAfterOnboarding = false
                                    pendingTabFlow.value = null
                                    pendingVideoIdFlow.value = null
                                },
                                onCheckUpdateNow = {
                                    scope.launch {
                                        val upd = AppUpdateChecker.checkForUpdate(BuildConfig.VERSION_CODE)
                                        if (upd != null) {
                                            availableUpdate = upd
                                            showUpdateDialog = true
                                        } else {
                                            android.widget.Toast.makeText(this@MainActivity, "Uygulamanız güncel (v${BuildConfig.VERSION_NAME}).", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onSelectLanguage = { lang ->
                                scope.launch {
                                    val changed = prefs.appLanguage != lang
                                    vm.prefsRepo.setAppLanguage(lang)
                                    com.haydinamaza.app.service.LocaleHelper.applyAppLocale(this@MainActivity, lang)
                                    if (lang == "az") {
                                        if (!prefs.cityName.contains("Azərbaycan") && !prefs.cityName.contains("Bak")) {
                                            vm.selectCityAndDistrict(com.haydinamaza.app.model.City(101, "Bakı (Azərbaycan)", 40.4093, 49.8671), "Yasamal")
                                        }
                                        vm.prefsRepo.setCalculationMethod(com.haydinamaza.app.model.CalculationMethod.AZERBAIJAN_QMI)
                                    } else if (prefs.calculationMethod == com.haydinamaza.app.model.CalculationMethod.AZERBAIJAN_QMI) {
                                        vm.prefsRepo.setCalculationMethod(com.haydinamaza.app.model.CalculationMethod.DIYANET)
                                    }
                                    com.haydinamaza.app.widget.WidgetUpdater.updateAll(this@MainActivity)
                                    if (changed) showLangCityDialog = true
                                }
                            },
                                onShowTips = {},
                                onReopenOnboarding = { reopenOnboarding = true }
                            )
                        }
                    }


                    if (showUpdateDialog) availableUpdate?.let { upd ->
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        var confirmedNotes by remember(upd.versionCode) { mutableStateOf(false) }
                        AlertDialog(
                            onDismissRequest = { showUpdateDialog = false },
                            containerColor = LocalHaydiColors.current.cardBg,
                            title = {
                                Text(
                                    text = if (!confirmedNotes) "v${upd.versionName} Sürümündeki Yenilikler"
                                    else "Güncellemeyi İndir (v${upd.versionName})",
                                    color = LocalHaydiColors.current.gold,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!confirmedNotes) {
                                        Text(
                                            text = "Yeni sürümde sizi bekleyen özellikler:",
                                            color = LocalHaydiColors.current.goldLight,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Text(upd.notes, color = LocalHaydiColors.current.textPrimary, fontSize = 13.5.sp, lineHeight = 19.sp)
                                        Text(
                                            text = "Mevcut verileriniz ve zikirleriniz silinmeden üzerine güncellenecektir.",
                                            color = LocalHaydiColors.current.textSecondary,
                                            fontSize = 12.sp
                                        )
                                    } else {
                                        Text(
                                            text = "Mustakim v${upd.versionName} APK dosyası tarayıcınız üzerinden indirilecektir. İndirme tamamlandığında dokunarak kurabilirsiniz.",
                                            color = LocalHaydiColors.current.textPrimary,
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        if (!confirmedNotes) {
                                            confirmedNotes = true
                                        } else {
                                            runCatching {
                                                ctx.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(upd.apkUrl)))
                                            }
                                            showUpdateDialog = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalHaydiColors.current.gold, contentColor = LocalHaydiColors.current.onGold)
                                ) {
                                    Text(
                                        text = if (!confirmedNotes) "Tamam" else "Güncellemeyi İndir",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showUpdateDialog = false }) {
                                    Text("Sonra", color = LocalHaydiColors.current.textSecondary)
                                }
                            }
                        )
                    }

                    if (showUpdateNotes && popupData == null && availableUpdate == null) {
                        UpdateNotesDialog(
                            info = ReleaseNotesCatalog.current,
                            onOpenOnboarding = {
                                scope.launch { vm.prefsRepo.setLastSeenVersionCode(BuildConfig.VERSION_CODE) }
                                reopenOnboarding = true
                            },
                            onDismiss = {
                                scope.launch { vm.prefsRepo.setLastSeenVersionCode(BuildConfig.VERSION_CODE) }
                            }
                        )
                    }

                    if (showLangCityDialog) {
                        val s = com.haydinamaza.app.model.LocalAppStrings.current
                        AlertDialog(
                            onDismissRequest = { showLangCityDialog = false },
                            containerColor = LocalHaydiColors.current.cardBg,
                            title = { Text(s.langSwitchTitle, color = LocalHaydiColors.current.gold, fontWeight = FontWeight.Bold) },
                            text = { Text(s.langSwitchMsg, color = LocalHaydiColors.current.textPrimary, fontSize = 14.sp) },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showLangCityDialog = false
                                        showLangCityPicker = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalHaydiColors.current.gold, contentColor = LocalHaydiColors.current.onGold)
                                ) { Text(s.langSwitchChooseCity, fontWeight = FontWeight.Bold) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showLangCityDialog = false }) { Text(s.langSwitchLater, color = LocalHaydiColors.current.textSecondary) }
                            }
                        )
                    }
                    if (showLangCityPicker) {
                        com.haydinamaza.app.ui.components.CityPickerDialog(
                            currentCity = prefs.cityName,
                            onDismiss = { showLangCityPicker = false },
                            onSelectCityDistrict = { city, dist -> vm.selectCityAndDistrict(city, dist) },
                            onUseGps = { vm.refreshGpsLocation() }
                        )
                    }
                    if (false) {
                        AppCoachMarksOverlay(
                            lang = prefs.appLanguage,
                            onDismiss = { showTipsOverlay = false }
                        )
                    }

                    // Bildirimden açılan arkaplan blur'lu tam metin popup
                    if (false) popupData?.let { data ->
                        ZikirReminderBlurPopup(
                            data = data,
                            autoSpeak = prefs.zikirVirtueAutoSpeak,
                            currentIntervalHours = prefs.zikirVirtueIntervalHours,
                            onChangeIntervalHours = { hrs ->
                                scope.launch {
                                    vm.prefsRepo.setZikirVirtueReminder(
                                        prefs.zikirVirtueEnabled,
                                        hrs,
                                        prefs.zikirVirtueDisplayMode,
                                        prefs.zikirVirtueAutoSpeak
                                    )
                                }
                            },
                            onSpeak = { text -> vm.voiceAnnouncer.playRawByName(data.audioResName, prefs.appAudioVolume, text) },
                            onStopSpeak = { vm.voiceAnnouncer.stop() },
                            onDismiss = {
                                vm.voiceAnnouncer.stop()
                                pendingPopupFlow.value = null
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = showSplash,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        SplashScreenView()
                    }
                }
            }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        intent ?: return
        val tab = intent.getStringExtra(AdhanScheduler.EXTRA_OPEN_TAB)
        if (!tab.isNullOrBlank()) {
            pendingTabFlow.value = tab
        }
        val title = intent.getStringExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_TITLE)
        val message = intent.getStringExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_MESSAGE)
        val source = intent.getStringExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_SOURCE) ?: ""
        val modeName = intent.getStringExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_DISPLAY_MODE)
        val mode = runCatching { ZikirNotificationDisplayMode.valueOf(modeName ?: "") }.getOrDefault(ZikirNotificationDisplayMode.CENTER_POPUP)
        if (!title.isNullOrBlank() && !message.isNullOrBlank()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            }
            val audioRes = intent.getStringExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_AUDIO_RES) ?: ""
            pendingPopupFlow.value = ZikirPopupData(title = title, message = message, source = source, displayMode = mode, audioResName = audioRes)
        }
    }
}

@Composable
private fun ZikirReminderBlurPopup(
    data: ZikirPopupData,
    autoSpeak: Boolean = false,
    currentIntervalHours: Int = 3,
    onChangeIntervalHours: (Int) -> Unit = {},
    onSpeak: (String) -> Unit = {},
    onStopSpeak: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var showIntervalMenu by remember { mutableStateOf(false) }
    var selectedHours by remember(currentIntervalHours) { mutableIntStateOf(currentIntervalHours) }
    val c = LocalHaydiColors.current
    LaunchedEffect(data, autoSpeak) {
        if (autoSpeak) {
            onSpeak("${data.title}. ${data.message}")
        }
    }
    val isFullScreen = false
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isFullScreen) c.bgTop else Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(horizontal = if (isFullScreen) 16.dp else 22.dp, vertical = if (isFullScreen) 40.dp else 32.dp),
        contentAlignment = Alignment.Center
    ) {
        GoldCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(c.gold.copy(alpha = 0.18f))
                        .border(1.dp, c.goldBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_salah_dhikr),
                        contentDescription = null,
                        tint = c.gold,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = data.title,
                    color = c.gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = data.message,
                    color = c.textPrimary,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
                if (data.source.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Kaynak: ${data.source}",
                        color = c.goldLight,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showIntervalMenu = true },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, c.goldBorder)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = c.gold, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hatırlatma Sıklığı: Her $selectedHours Saatte Bir ▾", color = c.goldLight, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    DropdownMenu(
                        expanded = showIntervalMenu,
                        onDismissRequest = { showIntervalMenu = false }
                    ) {
                        listOf(1, 3, 5, 7).forEach { hrs ->
                            DropdownMenuItem(
                                text = { Text("Her $hrs Saatte Bir") },
                                onClick = {
                                    selectedHours = hrs
                                    showIntervalMenu = false
                                    onChangeIntervalHours(hrs)
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onSpeak("${data.title}. ${data.message}") },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, c.gold)
                ) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sesli Dinle", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onStopSpeak()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Text("Kapat", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun SplashScreenView() {
    val c = LocalHaydiColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_tevhid_sunnet),
                contentDescription = "Tevhid ve Sünnet Logosu",
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, c.gold, CircleShape)
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Mustakim",
                color = c.textPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Color.Transparent, c.gold, c.goldLight, Color.Transparent)),
                        RoundedCornerShape(2.dp)
                    )
            )

        }
    }
}

@Composable
private fun HaydiNamazaRoot(
    vm: MainViewModel,
    prefs: com.haydinamaza.app.model.AppPreferences,
    homeState: com.haydinamaza.app.viewmodel.HomeUiState,
    zikirPlayback: com.haydinamaza.app.service.ZikirPlaybackState,
    locationStatus: String?,
    isTestingAdhan: Boolean,
    hasAvailableUpdate: Boolean = false,
    onClickUpdateIcon: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    quranDownload: com.haydinamaza.app.viewmodel.QuranDownloadState = com.haydinamaza.app.viewmodel.QuranDownloadState(),
    onStartMushafDownload: (com.haydinamaza.app.model.QuranMushafType, String) -> Unit = { _, _ -> },
    onClearMushafNotice: () -> Unit = {},
    initialVideoId: String? = null,
    initialTab: String?,
    onConsumedTabNav: () -> Unit = {},
    onCheckUpdateNow: () -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onShowTips: () -> Unit = {},
    onReopenOnboarding: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    val quranAudioVm: QuranAudioViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val quranAudioState by quranAudioVm.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME

    var showVirtueDialogFromZikir by remember { mutableStateOf(false) }
    var flashFridayCard by remember { mutableStateOf(false) }
    var pendingOpenMushaf by remember { mutableStateOf<com.haydinamaza.app.model.QuranMushafType?>(null) }

    LaunchedEffect(initialTab) {
        when (initialTab) {
            "zikir" -> {
                onConsumedTabNav()
                navController.navigate(Routes.ZIKIR) {
                    popUpTo(Routes.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "widgets" -> {
                onConsumedTabNav()
                navController.navigate(Routes.WIDGETS) {
                    popUpTo(Routes.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "pin_widget_vertical" -> {
                onConsumedTabNav()
                val pinned = com.haydinamaza.app.widget.WidgetUpdater.requestPinWidget(context, com.haydinamaza.app.widget.WidgetType.VERTICAL)
                if (!pinned) {
                    navController.navigate(Routes.WIDGETS) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            }
            "pin_widget_wide" -> {
                onConsumedTabNav()
                val pinned = com.haydinamaza.app.widget.WidgetUpdater.requestPinWidget(context, com.haydinamaza.app.widget.WidgetType.WIDE)
                if (!pinned) {
                    navController.navigate(Routes.WIDGETS) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            }
            "quran" -> {
                onConsumedTabNav()
                navController.navigate(Routes.QURAN) {
                    popUpTo(Routes.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "lectures" -> {
                onConsumedTabNav()
                navController.navigate(Routes.LECTURES) {
                    popUpTo(Routes.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "qibla" -> {
                onConsumedTabNav()
                navController.navigate(Routes.QIBLA) {
                    popUpTo(Routes.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "zikirmatik" -> {
                onConsumedTabNav()
                navController.navigate(Routes.ZIKIRMATIK) {
                    popUpTo(Routes.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "lectures" -> {
                onConsumedTabNav()
                navController.navigate(Routes.LECTURES) {
                    popUpTo(Routes.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "friday_flash" -> {
                onConsumedTabNav()
                flashFridayCard = true
                val popped = navController.popBackStack(Routes.HOME, inclusive = false)
                if (!popped) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    if (showVirtueDialogFromZikir) {
        ZikirVirtueReminderDialog(
            enabled = prefs.zikirVirtueEnabled,
            intervalHours = prefs.zikirVirtueIntervalHours,
            displayMode = prefs.zikirVirtueDisplayMode,
            autoSpeak = prefs.zikirVirtueAutoSpeak,
            onDismiss = { showVirtueDialogFromZikir = false },
            onSave = { en, hrs, mode, speak ->
                scope.launch { vm.prefsRepo.setZikirVirtueReminder(en, hrs, mode, speak) }
                showVirtueDialogFromZikir = false
            }
        )
    }

    val appStr = com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage)
    val bottomTabs = remember(prefs.enabledSections, prefs.appLanguage) {
        buildList {
            add(BottomTab(Routes.HOME, appStr.tabHome, icon = Icons.Filled.Home))
            if (com.haydinamaza.app.model.AppSection.TIMES.key in prefs.enabledSections) {
                add(BottomTab(Routes.TIMES, appStr.tabTimes, iconRes = R.drawable.ic_salah_adhan))
            }
            if (com.haydinamaza.app.model.AppSection.ZIKIR.key in prefs.enabledSections) {
                add(BottomTab(Routes.ZIKIR, appStr.tabZikir, iconRes = R.drawable.ic_salah_tasbih))
            }
            if (com.haydinamaza.app.model.AppSection.LECTURES.key in prefs.enabledSections) {
                add(BottomTab(Routes.LECTURES, appStr.tabLectures, icon = Icons.Filled.OndemandVideo, badgeKey = "lectures"))
            }
            add(BottomTab(Routes.MORE, appStr.tabSettings, icon = Icons.Filled.Settings))
        }
    }

    fun navigateTopLevel(route: String) {
        if (route == Routes.HOME) {
            val popped = navController.popBackStack(Routes.HOME, inclusive = false)
            if (!popped) {
                navController.navigate(Routes.HOME) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            navController.navigate(route) {
                popUpTo(Routes.HOME) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    fun goBack() {
        val popped = navController.popBackStack()
        if (!popped) {
            navigateTopLevel(Routes.HOME)
        }
    }

    val isAlertPlaying by AlertSilenceManager.isPlayingFlow.collectAsState()

    var zikirShowNavLabels by remember { mutableStateOf(false) }
    val isLandscapeNow = androidx.compose.ui.platform.LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactNavRoute = when (currentRoute) {
        Routes.ZIKIR -> !zikirShowNavLabels
        Routes.ZIKIRMATIK, Routes.QURAN_PRO -> true
        else -> false
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LocalHaydiColors.current.bgTop,
        contentWindowInsets = if (isLandscapeNow && currentRoute == Routes.QURAN_PRO) WindowInsets(0, 0, 0, 0) else ScaffoldDefaults.contentWindowInsets,
        bottomBar = {
            if (!isLandscapeNow) {
            FixedBottomNavBar(
                tabs = bottomTabs,
                currentRoute = currentRoute,
                seenNewBadges = prefs.seenNewBadges,
                iconsOnly = isCompactNavRoute,
                onSelect = { route ->
                    bottomTabs.firstOrNull { it.route == route }?.badgeKey?.let { key ->
                        scope.launch { vm.prefsRepo.markNewBadgeSeen(key) }
                    }
                    navigateTopLevel(route)
                }
            )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    state = homeState,
                    prefs = prefs,
                    onSelectCityDistrict = { city, dist -> vm.selectCityAndDistrict(city, dist) },
                    onRequestGps = { vm.refreshGpsLocation() },
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenPrayerTimes = { navigateTopLevel(Routes.TIMES) },
                    onOpenQuran = { scope.launch { vm.prefsRepo.incrementQuranOpenCount() }; navController.navigate(Routes.QURAN) },
                    hasAvailableUpdate = hasAvailableUpdate,
                    onClickUpdateIcon = onClickUpdateIcon,
                    onDismissUpdateBanner = onDismissUpdateBanner,
                    onOpenQibla = { navController.navigate(Routes.QIBLA) },
                    onOpenLibrary = { navigateTopLevel(Routes.LIBRARY) },
                    onOpenZikir = { navigateTopLevel(Routes.ZIKIR) },
                    onOpenCalendar = { navController.navigate(Routes.CALENDAR) },
                    onOpenZikirmatik = { navController.navigate(Routes.ZIKIRMATIK) },
                    onOpenWomen = { navController.navigate(Routes.WOMEN) },
                    onMarkQuranReadToday = { scope.launch { vm.prefsRepo.markQuranReadToday() } },
                    onSetQuickSoundMode = { mode -> scope.launch { vm.prefsRepo.setAppSoundQuickMode(mode) } },
                    flashFridayCard = flashFridayCard,
                    onConsumedFridayFlash = { flashFridayCard = false }
                )
            }

            composable(Routes.TIMES) { PrayerTimesScreen(prefs = prefs) }

            composable(Routes.ZIKIR) {
                ZikirScreen(
                    prefs = prefs,
                    zikirPlayback = zikirPlayback,
                    showBack = true,
                    onBack = { goBack() },
                    onPlayZikirAudio = { item, lang, repeats ->
                        vm.zikirAudioPlayer.playZikir(
                            zikirId = item.id,
                            arabicText = item.arabicText,
                            transliterationFallback = item.transliteration,
                            turkishMeaning = item.turkishMeaning,
                            language = lang,
                            repeats = repeats,
                            volume = prefs.appAudioVolume
                        )
                    },
                    onStopZikirAudio = { vm.zikirAudioPlayer.stop() },
                    onIncrementZikirmatik = { scope.launch { vm.prefsRepo.incrementZikirmatik() } },
                    onDecrementZikirmatik = { scope.launch { vm.prefsRepo.decrementZikirmatik() } },
                    onResetZikirmatik = { scope.launch { vm.prefsRepo.resetZikirmatikSession() } },
                    onSelectZikirConfig = { label, target -> scope.launch { vm.prefsRepo.setZikirmatikConfig(label, target) } },
                    onUpdateCount = { id, count -> scope.launch { vm.prefsRepo.updateZikirCount(id, count) } },
                    onUpdateZikirSettings = { showAr, showLatin, vib, keepOn, snd, autoSec ->
                        scope.launch { vm.prefsRepo.setZikirLocalSettings(showAr, showLatin, vib, keepOn, snd, autoSec) }
                    },
                    onResetAllStats = { scope.launch { vm.prefsRepo.resetAllZikirStats() } },
                    onOpenVirtueSettings = { showVirtueDialogFromZikir = true },
                    onToggleSelectedZikir = { id -> scope.launch { vm.prefsRepo.toggleSelectedZikirId(id) } },
                    onToggleSelectedCategory = { ids, sel -> scope.launch { vm.prefsRepo.toggleSelectedCategoryIds(ids, sel) } },
                    onPlayVirtueAudio = { idx -> vm.voiceAnnouncer.playRawByName("v_rem_$idx", prefs.appAudioVolume) },
                    onStopVirtueAudio = { vm.voiceAnnouncer.stop() },
                    onSelectZikirmatikStyle = { st -> scope.launch { vm.prefsRepo.setZikirmatikStyle(st) } },
                    onShowBottomNavLabels = { show -> zikirShowNavLabels = show }
                )
            }

            composable(Routes.QURAN_AUDIO_TEST) {
                QuranAudioTestScreen(vm = quranAudioVm, onBack = { goBack() })
            }

            composable(Routes.QURAN_PRO) {
                com.haydinamaza.app.quranpro.QuranProScreen(onBackToApp = { goBack() })
            }

            composable(Routes.QURAN) {
                QuranScreen(
                    prefs = prefs,
                    downloadState = quranDownload,
                    initialOpenMushaf = pendingOpenMushaf,
                    onConsumedInitialOpen = { pendingOpenMushaf = null },
                    onStartBackgroundDownload = onStartMushafDownload,
                    onOpenQuranAudio = { navController.navigate(Routes.QURAN_AUDIO_TEST) },
                    onOpenQuranPro = { navController.navigate(Routes.QURAN_PRO) },
                    onBack = { goBack() },
                    onSaveProgress = { mushafType, page -> scope.launch { vm.prefsRepo.setQuranProgress(mushafType, page) } },
                    onMarkReadToday = { scope.launch { vm.prefsRepo.markQuranReadToday() } },
                    onAddBookmark = { bm -> scope.launch { vm.prefsRepo.addQuranBookmark(bm) } },
                    onRemoveBookmark = { id -> scope.launch { vm.prefsRepo.removeQuranBookmark(id) } },
                    onSetReadingTheme = { th -> scope.launch { vm.prefsRepo.setQuranReadingTheme(th) } },
                    onSetKeepScreenOn = { keep -> scope.launch { vm.prefsRepo.setQuranKeepScreenOn(keep) } },
                    onToggleReminder = { en -> scope.launch { vm.prefsRepo.setQuranReminderEnabled(en) } }
                )
            }

            composable(Routes.LIBRARY) {
                LibraryScreen(
                    fontSizeSp = prefs.libraryFontSizeSp,
                    lastBookId = prefs.libraryLastBookId,
                    lastPageNum = prefs.libraryLastPageIndex,
                    onChangeFontSize = { sp -> scope.launch { vm.prefsRepo.setLibraryFontSize(sp) } },
                    onSaveProgress = { bookId, pageNum -> scope.launch { vm.prefsRepo.setLibraryProgress(bookId, pageNum) } }
                )
            }

            composable(Routes.MORE) {
                SettingsScreen(
                    prefs = prefs,
                    isTestingAudio = isTestingAdhan,
                    onBack = { goBack() },
                    onSelectCityDistrict = { city, dist -> vm.selectCityAndDistrict(city, dist) },
                    onUseGps = { vm.refreshGpsLocation() },
                    onSetCalculationMethod = { scope.launch { vm.prefsRepo.setCalculationMethod(it) } },
                    onSetAsrJuristic = { scope.launch { vm.prefsRepo.setAsrJuristic(it) } },
                    onSetHighLatitude = { scope.launch { vm.prefsRepo.setHighLatitudeRule(it) } },
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenWidgets = { navController.navigate(Routes.WIDGETS) },
                    onSetZikirReminder = { p, e, h, m -> scope.launch { vm.prefsRepo.setZikirReminder(p, e, h, m) } },
                    onSetVirtueReminder = { en, hrs, mode, speak -> scope.launch { vm.prefsRepo.setZikirVirtueReminder(en, hrs, mode, speak) } },
                    onSetPeriodicVoiceZikir = { en, mins -> scope.launch { vm.prefsRepo.setPeriodicVoiceZikir(en, mins) } },
                    onSetDailyLecture = { en -> scope.launch { vm.prefsRepo.setDailyLectureSuggestion(en) } },
                    onToggleFridaySunnah = { en -> scope.launch { vm.prefsRepo.setFridaySunnahReminderEnabled(en) } },
                    onSetThemeMode = { scope.launch { vm.prefsRepo.setThemeMode(it) } },
                    onSetAppearance = { scale, hc -> scope.launch { vm.prefsRepo.setUiAppearance(scale, hc) } },
                    onSetVolume = { scope.launch { vm.prefsRepo.setAppAudioVolume(it) } },
                    onTestAudio = { vm.testNotificationSound() },
                    onStopAudio = { vm.stopAdhanPreview() },
                    onToggleSection = { k, en -> scope.launch { vm.prefsRepo.setSectionEnabled(k, en) } },
                    onOpenHelp = { navController.navigate(Routes.HELP) },
                    onSetAccentColor = { scope.launch { vm.prefsRepo.setAccentColorHex(it) } },
                    onCheckUpdate = onCheckUpdateNow,
                    onSelectLanguage = onSelectLanguage,
                    onSelectZikirmatikStyle = { st -> scope.launch { vm.prefsRepo.setZikirmatikStyle(st) } },
                    onShowTips = {
                        navigateTopLevel(Routes.HOME)
                        onShowTips()
                    },
                    onRestartOnboarding = onReopenOnboarding
                )
            }

            composable(Routes.WOMEN) {
                WomenSectionScreen(onBack = { goBack() })
            }

            composable(Routes.HELP) {
                HelpFeedbackScreen(onBack = { goBack() })
            }

            composable(Routes.LECTURES) {
                LecturesScreen(initialVideoId = initialVideoId, onBack = { goBack() })
            }

            composable(Routes.NOTIFICATIONS) {
                AdhanNotificationsScreen(
                    homeState = homeState,
                    prefs = prefs,
                    isTestingAudio = isTestingAdhan,
                    onBack = { goBack() },
                    onToggleMaster = { scope.launch { vm.prefsRepo.setMasterNotifications(it) } },
                    onTogglePrayer = { p, e -> scope.launch { vm.prefsRepo.setPrayerNotification(p, e) } },
                    onSelectSoundMode = { scope.launch { vm.prefsRepo.setNotificationSoundMode(it) } },
                    onSelectAdhanIndex = { scope.launch { vm.prefsRepo.setSelectedAdhanIndex(it) } },
                    onPickRingtone = { uri, title -> scope.launch { vm.prefsRepo.setRingtone(uri, title) } },
                    onPickCustomAudio = { uri, name -> scope.launch { vm.prefsRepo.setCustomAudio(uri, name) } },
                    onTestAudio = { vm.testNotificationSound() },
                    onStopAudio = { vm.stopAdhanPreview() },
                    onSelectReminderMinutes = { scope.launch { vm.prefsRepo.setReminderMinutes(it) } },
                    onSelectSilentBehavior = { scope.launch { vm.prefsRepo.setSilentModeBehavior(it) } },
                    onToggleOngoingPrayerNotif = { scope.launch { vm.prefsRepo.setOngoingPrayerNotification(it) } }
                )
            }

            composable(Routes.CALENDAR) {
                ReligiousCalendarScreen(onBack = { goBack() })
            }

            composable(Routes.QIBLA) {
                QiblaScreen(
                    prefs = prefs,
                    locationHelper = vm.locationHelper,
                    locationStatus = locationStatus,
                    onBack = { goBack() },
                    onRefreshGps = { vm.refreshGpsLocation() }
                )
            }

            composable(Routes.ZIKIRMATIK) {
                ZikirmatikScreen(
                    prefs = prefs,
                    onBack = { goBack() },
                    onIncrement = { scope.launch { vm.prefsRepo.incrementZikirmatik() } },
                    onDecrement = { scope.launch { vm.prefsRepo.decrementZikirmatik() } },
                    onResetSession = { scope.launch { vm.prefsRepo.resetZikirmatikSession() } },
                    onSelectConfig = { label, target -> scope.launch { vm.prefsRepo.setZikirmatikConfig(label, target) } },
                    onToggleSound = { enabled -> scope.launch { vm.prefsRepo.setZikirmatikSoundEnabled(enabled) } },
                    onSelectStyle = { st -> scope.launch { vm.prefsRepo.setZikirmatikStyle(st) } }
                )
            }

            composable(Routes.WIDGETS) {
                WidgetsSetupScreen(
                    prefs = prefs,
                    homeState = homeState,
                    onSetWidgetOpacity = { scope.launch { vm.prefsRepo.setWidgetOpacity(it) } },
                    onToggleOngoingPrayerNotif = { scope.launch { vm.prefsRepo.setOngoingPrayerNotification(it) } },
                    onSelectStyle = { scope.launch { vm.prefsRepo.setWidgetNotificationStyle(it) } },
                    onBack = { goBack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    prefs = prefs,
                    isTestingAudio = isTestingAdhan,
                    onBack = { goBack() },
                    onSelectCityDistrict = { city, dist -> vm.selectCityAndDistrict(city, dist) },
                    onUseGps = { vm.refreshGpsLocation() },
                    onSetCalculationMethod = { scope.launch { vm.prefsRepo.setCalculationMethod(it) } },
                    onSetAsrJuristic = { scope.launch { vm.prefsRepo.setAsrJuristic(it) } },
                    onSetHighLatitude = { scope.launch { vm.prefsRepo.setHighLatitudeRule(it) } },
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenWidgets = { navController.navigate(Routes.WIDGETS) },
                    onSetZikirReminder = { p, e, h, m -> scope.launch { vm.prefsRepo.setZikirReminder(p, e, h, m) } },
                    onSetVirtueReminder = { en, hrs, mode, speak -> scope.launch { vm.prefsRepo.setZikirVirtueReminder(en, hrs, mode, speak) } },
                    onSetPeriodicVoiceZikir = { en, mins -> scope.launch { vm.prefsRepo.setPeriodicVoiceZikir(en, mins) } },
                    onSetDailyLecture = { en -> scope.launch { vm.prefsRepo.setDailyLectureSuggestion(en) } },
                    onToggleFridaySunnah = { en -> scope.launch { vm.prefsRepo.setFridaySunnahReminderEnabled(en) } },
                    onSetThemeMode = { scope.launch { vm.prefsRepo.setThemeMode(it) } },
                    onSetAppearance = { scale, hc -> scope.launch { vm.prefsRepo.setUiAppearance(scale, hc) } },
                    onSetVolume = { scope.launch { vm.prefsRepo.setAppAudioVolume(it) } },
                    onTestAudio = { vm.testNotificationSound() },
                    onStopAudio = { vm.stopAdhanPreview() },
                    onToggleSection = { k, en -> scope.launch { vm.prefsRepo.setSectionEnabled(k, en) } },
                    onOpenHelp = { navController.navigate(Routes.HELP) },
                    onSetAccentColor = { scope.launch { vm.prefsRepo.setAccentColorHex(it) } },
                    onCheckUpdate = onCheckUpdateNow,
                    onSelectLanguage = onSelectLanguage,
                    onShowTips = {
                        navigateTopLevel(Routes.HOME)
                        onShowTips()
                    },
                    onRestartOnboarding = onReopenOnboarding
                )
            }
        }
        quranDownload.completedMushaf?.let { doneMushaf ->
            Surface(
                color = Color(0xFF10B981),
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${doneMushaf.title} Başarıyla İndirildi", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = {
                            pendingOpenMushaf = doneMushaf
                            onClearMushafNotice()
                            if (currentRoute != Routes.QURAN) {
                                navigateTopLevel(Routes.QURAN)
                            }
                        }
                    ) {
                        Text("Göster", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }
        if (quranAudioState.currentSure.isNotBlank() && currentRoute != Routes.QURAN_AUDIO_TEST) {
            var miniDragX by remember { mutableFloatStateOf(0f) }
            var miniDragY by remember { mutableFloatStateOf(0f) }
            Surface(
                color = LocalHaydiColors.current.cardElevated.copy(alpha = 0.96f),
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, LocalHaydiColors.current.gold),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .offset { IntOffset(miniDragX.roundToInt(), miniDragY.roundToInt()) }
                    .width(196.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            miniDragX += dragAmount.x
                            miniDragY += dragAmount.y
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate(Routes.QURAN_AUDIO_TEST) }
                    ) {
                        Text(
                            text = quranAudioState.currentSure,
                            color = LocalHaydiColors.current.gold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = quranAudioState.currentReciter,
                            color = LocalHaydiColors.current.textSecondary,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { quranAudioVm.togglePlayPause() }, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = if (quranAudioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Oynat/Duraklat",
                            tint = LocalHaydiColors.current.gold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { quranAudioVm.stopAndClear() }, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Kapat",
                            tint = LocalHaydiColors.current.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
        if (isAlertPlaying) {
            Button(
                onClick = { AlertSilenceManager.silenceAll(null) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            ) {
                Icon(Icons.Filled.VolumeOff, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ezan / Uyarıyı Sustur", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        }
    }
}

@Composable
private fun FixedBottomNavBar(
    tabs: List<BottomTab>,
    currentRoute: String,
    seenNewBadges: Set<String> = emptySet(),
    iconsOnly: Boolean = false,
    onSelect: (String) -> Unit
) {
    val c = LocalHaydiColors.current
    val activeTabRoute = when (currentRoute) {
        Routes.ZIKIRMATIK -> Routes.ZIKIR
        Routes.NOTIFICATIONS, Routes.CALENDAR, Routes.QIBLA, Routes.WIDGETS, Routes.SETTINGS, Routes.LIBRARY, Routes.WOMEN, Routes.HELP -> Routes.MORE
        else -> currentRoute
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.navBg)
            .border(0.8.dp, c.goldBorder)
            .navigationBarsPadding()
            .padding(vertical = if (iconsOnly) 3.dp else 8.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val selected = activeTabRoute == tab.route
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(tab.route) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (tab.iconRes != null) {
                    Icon(painterResource(id = tab.iconRes), contentDescription = tab.label, tint = if (selected) c.gold else c.textSecondary, modifier = Modifier.size(23.dp))
                } else if (tab.icon != null) {
                    Icon(tab.icon, contentDescription = tab.label, tint = if (selected) c.gold else c.textSecondary, modifier = Modifier.size(23.dp))
                }
                if (!iconsOnly) {
                    Spacer(Modifier.height(2.dp))
                    Text(tab.label, color = if (selected) c.gold else c.textSecondary, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun UpdateNotesDialog(
    info: com.haydinamaza.app.model.ReleaseNotesInfo,
    onOpenOnboarding: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalHaydiColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardBg,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Yenilikler", color = c.gold, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(8.dp))
                NewGreenBadge()
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Sürüm ${info.versionName} Yenilikleri:", color = c.goldLight, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                info.notes.forEach { note ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("• ", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(note, color = c.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        },
        confirmButton = {
            if (info.requiresOnboarding) {
                Button(
                    onClick = onOpenOnboarding,
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Kurulumu Güncelle", fontWeight = FontWeight.Bold) }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) { Text("Tamam", fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            if (info.requiresOnboarding) {
                TextButton(onClick = onDismiss) { Text("Sonra", color = c.textSecondary) }
            }
        }
    )
}


@Composable
private fun AppCoachMarksOverlay(
    lang: String,
    onDismiss: () -> Unit
) {
    val c = LocalHaydiColors.current
    val s = com.haydinamaza.app.model.AppStrings.forLang(lang)
    var step by remember { mutableIntStateOf(0) }

    val tips = remember(lang) {
        listOf(
            Triple(s.tip1Title, s.tip1Desc, Alignment.TopCenter),
            Triple(s.tip2Title, s.tip2Desc, Alignment.Center),
            Triple(s.tip3Title, s.tip3Desc, Alignment.BottomCenter),
            Triple(s.tip4Title, s.tip4Desc, Alignment.BottomEnd)
        )
    }
    val (title, desc, targetAlign) = tips[step]
    val isBottomTarget = targetAlign == Alignment.BottomCenter || targetAlign == Alignment.BottomEnd
    val isTopTarget = targetAlign == Alignment.TopCenter

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(enabled = true, onClick = {})
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .align(targetAlign)
                .fillMaxWidth(if (targetAlign == Alignment.BottomEnd) 0.92f else 1f)
                .padding(
                    top = if (isTopTarget) 54.dp else 0.dp,
                    bottom = if (isBottomTarget) 64.dp else 0.dp
                ),
            horizontalAlignment = when (targetAlign) {
                Alignment.BottomEnd -> Alignment.End
                else -> Alignment.CenterHorizontally
            }
        ) {
            if (isTopTarget) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = null,
                    tint = c.gold,
                    modifier = Modifier.size(38.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.cardBg)
                    .border(1.4.dp, c.gold, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Text("${step + 1} / ${tips.size}", color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(desc, color = c.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(s.tipsSkip, color = c.textSecondary, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            if (step + 1 < tips.size) step++ else onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (step + 1 < tips.size) s.tipsNext else s.tipsDone, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isBottomTarget) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = c.gold,
                    modifier = Modifier
                        .padding(end = if (targetAlign == Alignment.BottomEnd) 18.dp else 0.dp)
                        .size(38.dp)
                )
            }
        }
    }
}
