package com.haydinamaza.app.viewmodel

import android.app.Application
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.common.api.ResolvableApiException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.domain.DateUtils
import com.haydinamaza.app.domain.PrayerTimeCalculator
import com.haydinamaza.app.model.*
import com.haydinamaza.app.service.AdhanAudioPlayer
import com.haydinamaza.app.service.AdhanScheduler
import com.haydinamaza.app.service.LocationHelper
import com.haydinamaza.app.service.VoiceCountdownAnnouncer
import com.haydinamaza.app.service.ZikirAudioPlayer
import com.haydinamaza.app.widget.WidgetUpdater
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class QuranDownloadState(
    val activeMushaf: com.haydinamaza.app.model.QuranMushafType? = null,
    val progress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val isDownloading: Boolean = false,
    val completedMushaf: com.haydinamaza.app.model.QuranMushafType? = null,
    val error: String? = null
)

data class HomeUiState(
    val todayTimes: DailyPrayerTimes,
    val currentPrayer: PrayerName,
    val nextPrayer: NextPrayerInfo,
    val countdownText: String,
    val hijriDate: String,
    val gregorianDate: String
)

private data class AlarmScheduleKey(
    val lat: Double,
    val lon: Double,
    val method: CalculationMethod,
    val asr: AsrJuristic,
    val highLat: HighLatitudeRule,
    val master: Boolean,
    val imsak: Boolean,
    val ogle: Boolean,
    val ikindi: Boolean,
    val aksam: Boolean,
    val yatsi: Boolean,
    val sunrise: Boolean,
    val remMin: Int,
    val mZikir: Boolean,
    val mH: Int,
    val mM: Int,
    val eZikir: Boolean,
    val eH: Int,
    val eM: Int,
    val zikirVirtueEnabled: Boolean,
    val zikirVirtueHours: Int,
    val periodicVoiceEnabled: Boolean,
    val periodicVoiceMin: Int,
    val dailyLectureEnabled: Boolean,
    val ongoingPrayerNotif: Boolean,
    val quranRemEnabled: Boolean,
    val quickMode: AppSoundQuickMode,
    val widgetNotifStyle: WidgetNotificationStyle
)

@OptIn(FlowPreview::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    val prefsRepo = AppPreferencesRepository(application)
    val locationHelper = LocationHelper(application)
    val adhanPlayer = AdhanAudioPlayer(application)
    val voiceAnnouncer = VoiceCountdownAnnouncer(application)
    val zikirAudioPlayer = ZikirAudioPlayer(application)

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    private val _isForeground = MutableStateFlow(true)
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())

    val homeState: StateFlow<HomeUiState> = combine(preferences, _nowMillis) { prefs, now ->
        buildHomeState(prefs, now)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        buildHomeState(AppPreferences(), System.currentTimeMillis())
    )

    private val _locationStatus = MutableStateFlow<String?>(null)
    val locationStatus: StateFlow<String?> = _locationStatus.asStateFlow()

    private val _gpsResolutionRequest = MutableStateFlow<IntentSenderRequest?>(null)
    val gpsResolutionRequest: StateFlow<IntentSenderRequest?> = _gpsResolutionRequest.asStateFlow()

    private val _isTestingAdhan = MutableStateFlow(false)
    val isTestingAdhan: StateFlow<Boolean> = _isTestingAdhan.asStateFlow()

    private val _quranDownload = MutableStateFlow(QuranDownloadState())
    val quranDownload: StateFlow<QuranDownloadState> = _quranDownload.asStateFlow()

    fun startMushafDownload(mushaf: com.haydinamaza.app.model.QuranMushafType, urlStr: String) {
        if (_quranDownload.value.isDownloading) return
        _quranDownload.value = QuranDownloadState(activeMushaf = mushaf, isDownloading = true)
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val dest = java.io.File(getApplication<Application>().filesDir, mushaf.assetFileName)
            val tmp = java.io.File(dest.parentFile, dest.name + ".tmp")
            val res = runCatching {
                var currentUrl = urlStr
                var conn: java.net.HttpURLConnection
                var redirects = 0
                while (true) {
                    conn = (java.net.URL(currentUrl).openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout = 20000
                        readTimeout = 45000
                        instanceFollowRedirects = false
                        setRequestProperty("User-Agent", "Mustakim-Android")
                    }
                    val code = conn.responseCode
                    if (code in 300..399 && redirects < 5) {
                        val loc = conn.getHeaderField("Location") ?: break
                        conn.disconnect()
                        currentUrl = java.net.URL(java.net.URL(currentUrl), loc).toString()
                        redirects++
                    } else break
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    error("Sunucu hatası (HTTP $code)")
                }
                val total = conn.contentLengthLong
                conn.inputStream.use { input ->
                    tmp.outputStream().use { output ->
                        val buf = ByteArray(64 * 1024)
                        var dl = 0L
                        var read: Int
                        var lastUi = 0L
                        while (input.read(buf).also { read = it } != -1) {
                            output.write(buf, 0, read)
                            dl += read
                            val now = System.currentTimeMillis()
                            if (now - lastUi >= 150L) {
                                lastUi = now
                                val frac = if (total > 0) (dl.toFloat() / total).coerceIn(0f, 1f) else -1f
                                _quranDownload.value = _quranDownload.value.copy(
                                    progress = frac,
                                    downloadedBytes = dl,
                                    totalBytes = total
                                )
                            }
                        }
                    }
                }
                conn.disconnect()
                if (dest.exists()) dest.delete()
                if (!tmp.renameTo(dest)) {
                    tmp.copyTo(dest, overwrite = true)
                    tmp.delete()
                }
                dest
            }
            res.onSuccess {
                _quranDownload.value = QuranDownloadState(completedMushaf = mushaf)
            }.onFailure { err ->
                _quranDownload.value = QuranDownloadState(
                    activeMushaf = mushaf,
                    error = err.message ?: "İndirme başarısız oldu."
                )
            }
        }
    }

    fun clearQuranDownloadNotice() {
        _quranDownload.value = _quranDownload.value.copy(completedMushaf = null, error = null)
    }

    init {
        viewModelScope.launch {
            _isForeground.collectLatest { foreground ->
                if (foreground) {
                    while (true) {
                        _nowMillis.value = System.currentTimeMillis()
                        delay(1000L)
                    }
                }
            }
        }

        viewModelScope.launch {
            preferences
                .map { it.appAudioVolume }
                .distinctUntilChanged()
                .collect { vol ->
                    adhanPlayer.setLiveVolume(vol)
                    voiceAnnouncer.setLiveVolume(vol)
                }
        }

        viewModelScope.launch {
            preferences
                .map { it.widgetOpacity }
                .distinctUntilChanged()
                .debounce(200)
                .collect { WidgetUpdater.updateAll(getApplication()) }
        }

        viewModelScope.launch {
            preferences
                .distinctUntilChangedBy { p ->
                    AlarmScheduleKey(
                        p.latitude, p.longitude, p.calculationMethod, p.asrJuristic, p.highLatitudeRule,
                        p.masterNotificationsEnabled, p.imsakNotification, p.ogleNotification,
                        p.ikindiNotification, p.aksamNotification, p.yatsiNotification,
                        p.sunriseReminderEnabled, p.reminderMinutesBefore,
                        p.morningZikirReminderEnabled, p.morningZikirHour, p.morningZikirMinute,
                        p.eveningZikirReminderEnabled, p.eveningZikirHour, p.eveningZikirMinute,
                        p.zikirVirtueEnabled, p.zikirVirtueIntervalHours,
                        p.periodicVoiceZikirEnabled, p.periodicVoiceZikirMinutes, p.dailyLectureSuggestionEnabled, p.ongoingPrayerNotificationEnabled, p.quranReminderEnabled, p.appSoundQuickMode, p.widgetNotificationStyle
                    )
                }
                .debounce(500)
                .collect { prefs ->
                    AdhanScheduler.rescheduleAll(getApplication(), prefs)
                }
        }
    }

    private fun buildHomeState(prefs: AppPreferences, now: Long): HomeUiState {
        val todayCal = Calendar.getInstance().apply { timeInMillis = now }
        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }

        val today = PrayerTimeCalculator.calculateForDate(
            todayCal, prefs.latitude, prefs.longitude,
            prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule, prefs.timeZoneId
        )
        val tomorrow = PrayerTimeCalculator.calculateForDate(
            tomorrowCal, prefs.latitude, prefs.longitude,
            prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule, prefs.timeZoneId
        )
        val next = PrayerTimeCalculator.getNextPrayer(now, today, tomorrow)
        // Şu an içinde bulunulan vakti bul (en son girmiş olan vakit)
        val current = today.allItems.lastOrNull { it.timestampMillis <= now }?.prayer ?: PrayerName.YATSI
        return HomeUiState(
            todayTimes = today,
            currentPrayer = current,
            nextPrayer = next,
            countdownText = DateUtils.formatCountdown(next.remainingMillis),
            hijriDate = DateUtils.formatHijri(now),
            gregorianDate = DateUtils.formatGregorian(now)
        )
    }

    fun setAppForeground(inForeground: Boolean) {
        _isForeground.value = inForeground
        if (inForeground) {
            _nowMillis.value = System.currentTimeMillis()
            WidgetUpdater.updateAll(getApplication())
        } else {
            stopAdhanPreview()
        }
    }

    fun selectCityAndDistrict(city: City, district: String) {
        viewModelScope.launch {
            _locationStatus.value = "Konum ayarlanıyor..."
            if (district.isBlank()) {
                prefsRepo.updateLocation(city.name, city.latitude, city.longitude, isAuto = false, timeZoneId = city.timeZoneId)
                _locationStatus.value = "${city.name} seçildi."
            } else {
                val resolved = locationHelper.resolveDistrictCoordinates(
                    provinceName = city.name,
                    districtName = district,
                    fallbackLat = city.latitude,
                    fallbackLon = city.longitude
                )
                prefsRepo.updateLocation(resolved.cityName, resolved.latitude, resolved.longitude, isAuto = false, timeZoneId = city.timeZoneId)
                _locationStatus.value = "${resolved.cityName} seçildi."
            }
        }
    }

    fun refreshGpsLocation() {
        viewModelScope.launch {
            _locationStatus.value = "Konum kontrol ediliyor..."
            val sysCheck = locationHelper.checkSystemLocationEnabled()
            val ex = sysCheck.exceptionOrNull()
            if (ex is ResolvableApiException) {
                _gpsResolutionRequest.value = IntentSenderRequest.Builder(ex.resolution).build()
                _locationStatus.value = "Telefon konum servisinin açılması bekleniyor..."
                return@launch
            }
            fetchGpsNow()
        }
    }

    fun onGpsResolutionResult(enabled: Boolean) {
        _gpsResolutionRequest.value = null
        if (enabled) {
            fetchGpsNow()
        } else {
            _locationStatus.value = "Konum açılmadı; lütfen telefon konumunu aktif edin."
        }
    }

    private fun fetchGpsNow() {
        viewModelScope.launch {
            _locationStatus.value = "Konum alınıyor..."
            val result = locationHelper.fetchCurrentLocation()
            result.onSuccess { loc ->
                prefsRepo.updateLocation(loc.cityName, loc.latitude, loc.longitude, isAuto = true)
                _locationStatus.value = "Konum güncellendi: ${loc.cityName}"
            }.onFailure { err ->
                _locationStatus.value = err.message ?: "Konum alınamadı."
            }
        }
    }

    fun testNotificationSound() {
        if (_isTestingAdhan.value) {
            stopAdhanPreview()
            return
        }
        val p = preferences.value
        if (p.appSoundQuickMode != AppSoundQuickMode.NORMAL) {
            _isTestingAdhan.value = false
            return
        }
        if (p.notificationSoundMode == NotificationSoundMode.VOICE_COUNTDOWN) {
            _isTestingAdhan.value = true
            val next = homeState.value.nextPrayer
            voiceAnnouncer.speakRemainingTime(
                prayerName = next.prayer.displayName,
                remainingMillis = next.remainingMillis,
                volume = p.appAudioVolume,
                onComplete = { _isTestingAdhan.value = false }
            )
        } else {
            val started = adhanPlayer.playPreview(
                ringtoneUri = p.selectedRingtoneUri,
                customAudioUri = p.customAudioUri,
                mode = p.notificationSoundMode,
                volume = p.appAudioVolume,
                silentBehavior = p.silentModeBehavior,
                adhanIndex = p.selectedAdhanIndex,
                quickMode = p.appSoundQuickMode,
                onComplete = { _isTestingAdhan.value = false }
            )
            _isTestingAdhan.value = started
        }
    }

    fun stopAdhanPreview() {
        adhanPlayer.stop()
        voiceAnnouncer.stop()
        _isTestingAdhan.value = false
    }

    override fun onCleared() {
        super.onCleared()
        adhanPlayer.stop()
        voiceAnnouncer.shutdown()
        zikirAudioPlayer.shutdown()
    }
}
