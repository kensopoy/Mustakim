package com.haydinamaza.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.haydinamaza.app.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "haydi_namaza_prefs")

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val USE_AUTO_LOCATION = booleanPreferencesKey("use_auto_location")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_JURISTIC = stringPreferencesKey("asr_juristic")
        val HIGH_LAT_RULE = stringPreferencesKey("high_lat_rule")
        val MASTER_NOTIF = booleanPreferencesKey("master_notif")
        val IMSAK_NOTIF = booleanPreferencesKey("imsak_notif")
        val OGLE_NOTIF = booleanPreferencesKey("ogle_notif")
        val IKINDI_NOTIF = booleanPreferencesKey("ikindi_notif")
        val AKSAM_NOTIF = booleanPreferencesKey("aksam_notif")
        val YATSI_NOTIF = booleanPreferencesKey("yatsi_notif")
        val SUNRISE_REMINDER = booleanPreferencesKey("sunrise_reminder")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        val NOTIF_SOUND_MODE = stringPreferencesKey("notif_sound_mode")
        val RINGTONE_URI = stringPreferencesKey("ringtone_uri")
        val RINGTONE_NAME = stringPreferencesKey("ringtone_name")
        val CUSTOM_AUDIO_URI = stringPreferencesKey("custom_audio_uri")
        val CUSTOM_AUDIO_NAME = stringPreferencesKey("custom_audio_name")
        val SILENT_BEHAVIOR = stringPreferencesKey("silent_behavior")
        val MORNING_ZIKIR_REM = booleanPreferencesKey("morning_zikir_rem")
        val MORNING_ZIKIR_H = intPreferencesKey("morning_zikir_h")
        val MORNING_ZIKIR_M = intPreferencesKey("morning_zikir_m")
        val EVENING_ZIKIR_REM = booleanPreferencesKey("evening_zikir_rem")
        val EVENING_ZIKIR_H = intPreferencesKey("evening_zikir_h")
        val EVENING_ZIKIR_M = intPreferencesKey("evening_zikir_m")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val UI_FONT_SCALE = floatPreferencesKey("ui_font_scale")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val AUDIO_VOLUME = floatPreferencesKey("audio_volume")
        val LANGUAGE = stringPreferencesKey("language")
        val ZIKIR_DATE = stringPreferencesKey("zikir_date")
        val ZIKIR_COUNTS_JSON = stringPreferencesKey("zikir_counts_json")
        val ZIKIRMATIK_COUNT = intPreferencesKey("zikirmatik_count")
        val ZIKIRMATIK_TARGET = intPreferencesKey("zikirmatik_target")
        val ZIKIRMATIK_LABEL = stringPreferencesKey("zikirmatik_label")
        val ZIKIRMATIK_DAILY_DATE = stringPreferencesKey("zikirmatik_daily_date")
        val ZIKIRMATIK_DAILY_TOTAL = intPreferencesKey("zikirmatik_daily_total")
        val ZIKIRMATIK_SOUND = booleanPreferencesKey("zikirmatik_sound")
        val ZIKIR_VIRTUE_ENABLED = booleanPreferencesKey("zikir_virtue_enabled")
        val ZIKIR_VIRTUE_HOURS = intPreferencesKey("zikir_virtue_hours")
        val ZIKIR_VIRTUE_DISPLAY_MODE = stringPreferencesKey("zikir_virtue_display_mode")
        val ZIKIR_VIRTUE_AUTO_SPEAK = booleanPreferencesKey("zikir_virtue_auto_speak")
        val ZIKIR_SHOW_ARABIC = booleanPreferencesKey("zikir_show_arabic")
        val ZIKIR_SHOW_LATIN = booleanPreferencesKey("zikir_show_latin")
        val ZIKIR_VIBRATION = booleanPreferencesKey("zikir_vibration")
        val ZIKIR_KEEP_SCREEN_ON = booleanPreferencesKey("zikir_keep_screen_on")
        val ZIKIR_AUTO_SEC = intPreferencesKey("zikir_auto_sec")
        val ZIKIR_TOTAL_ALL_TIME = intPreferencesKey("zikir_total_all_time")
        val ZIKIR_ARCHIVE_JSON = stringPreferencesKey("zikir_archive_json")
        val SELECTED_ZIKIR_IDS_JSON = stringPreferencesKey("selected_zikir_ids_json")
        val WIDGET_OPACITY = floatPreferencesKey("widget_opacity")
        val WIDGET_FONT_SCALE = floatPreferencesKey("widget_font_scale")
        val PERIODIC_VOICE_ZIKIR_ENABLED = booleanPreferencesKey("periodic_voice_zikir_enabled")
        val PERIODIC_VOICE_ZIKIR_MINUTES = intPreferencesKey("periodic_voice_zikir_minutes")
        val DAILY_LECTURE_ENABLED = booleanPreferencesKey("daily_lecture_enabled")
        val LAST_SEEN_VERSION_CODE = intPreferencesKey("last_seen_version_code")
        val SEEN_NEW_BADGES_JSON = stringPreferencesKey("seen_new_badges_json")
        val ONGOING_PRAYER_NOTIF = booleanPreferencesKey("ongoing_prayer_notif")
        val ENABLED_SECTIONS_JSON = stringPreferencesKey("enabled_sections_json")
        val SELECTED_ADHAN_INDEX = intPreferencesKey("selected_adhan_index")
        val QURAN_LAST_READ_DATE = stringPreferencesKey("quran_last_read_date")
        val QURAN_STREAK_DAYS = intPreferencesKey("quran_streak_days")
        val QURAN_REMINDER_ENABLED = booleanPreferencesKey("quran_reminder_enabled")
        val FRIDAY_SUNNAH_REMINDER = booleanPreferencesKey("friday_sunnah_reminder")
        val QURAN_OPEN_COUNT = intPreferencesKey("quran_open_count")
        val QURAN_LAST_MUSHAF_TYPE = stringPreferencesKey("quran_last_mushaf_type")
        val QURAN_LAST_PAGE = intPreferencesKey("quran_last_page")
        val QURAN_BOOKMARKS_JSON = stringPreferencesKey("quran_bookmarks_json")
        val QURAN_READING_THEME = stringPreferencesKey("quran_reading_theme")
        val QURAN_KEEP_SCREEN_ON = booleanPreferencesKey("quran_keep_screen_on")
        val APP_SOUND_QUICK_MODE = stringPreferencesKey("app_sound_quick_mode")
        val LIBRARY_FONT_SIZE_SP = intPreferencesKey("library_font_size_sp")
        val LIBRARY_LAST_BOOK_ID = stringPreferencesKey("library_last_book_id")
        val LIBRARY_LAST_PAGE_IDX = intPreferencesKey("library_last_page_idx")
        val ACCENT_COLOR_HEX = longPreferencesKey("accent_color_hex")
        val WIDGET_NOTIF_STYLE = stringPreferencesKey("widget_notif_style")
        val NOTIFIED_UPDATE_VERSION = intPreferencesKey("notified_update_version")
        val DISMISSED_UPDATE_VERSION_CODE = intPreferencesKey("dismissed_update_version_code")
        val ZIKIRMATIK_STYLE = stringPreferencesKey("zikirmatik_style")
        val TIME_ZONE_ID = stringPreferencesKey("time_zone_id")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { p ->
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val storedDate = p[Keys.ZIKIR_DATE] ?: todayKey
            val persistentDuaIds = ZikirCatalog.categories
                .firstOrNull { it.id == "kuran_hadis_dualar" }
                ?.items?.map { it.id }?.toSet() ?: emptySet()
            val rawZikirMap = parseCountsJson(p[Keys.ZIKIR_COUNTS_JSON] ?: "{}")
            val zikirMap = if (storedDate == todayKey) {
                rawZikirMap
            } else {
                rawZikirMap.filterKeys { it in persistentDuaIds }
            }

            AppPreferences(
                onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
                appLanguage = "tr",
                useAutoLocation = p[Keys.USE_AUTO_LOCATION] ?: false,
                cityName = p[Keys.CITY_NAME] ?: "Bursa",
                latitude = p[Keys.LATITUDE] ?: 40.1885,
                longitude = p[Keys.LONGITUDE] ?: 29.0610,
                calculationMethod = p[Keys.CALC_METHOD]?.let { runCatching { CalculationMethod.valueOf(it) }.getOrNull() }?.let { if (it == CalculationMethod.AZERBAIJAN_QMI) CalculationMethod.DIYANET else it } ?: CalculationMethod.DIYANET,
                asrJuristic = p[Keys.ASR_JURISTIC]?.let { runCatching { AsrJuristic.valueOf(it) }.getOrNull() } ?: AsrJuristic.STANDARD,
                highLatitudeRule = p[Keys.HIGH_LAT_RULE]?.let { runCatching { HighLatitudeRule.valueOf(it) }.getOrNull() } ?: HighLatitudeRule.MIDDLE_OF_NIGHT,
                masterNotificationsEnabled = p[Keys.MASTER_NOTIF] ?: true,
                imsakNotification = p[Keys.IMSAK_NOTIF] ?: true,
                ogleNotification = p[Keys.OGLE_NOTIF] ?: true,
                ikindiNotification = p[Keys.IKINDI_NOTIF] ?: true,
                aksamNotification = p[Keys.AKSAM_NOTIF] ?: true,
                yatsiNotification = p[Keys.YATSI_NOTIF] ?: true,
                sunriseReminderEnabled = p[Keys.SUNRISE_REMINDER] ?: false,
                reminderMinutesBefore = p[Keys.REMINDER_MINUTES] ?: 5,
                notificationSoundMode = p[Keys.NOTIF_SOUND_MODE]?.let { runCatching { NotificationSoundMode.valueOf(it) }.getOrNull() } ?: NotificationSoundMode.VOICE_COUNTDOWN,
                selectedRingtoneUri = p[Keys.RINGTONE_URI] ?: "",
                selectedRingtoneName = p[Keys.RINGTONE_NAME] ?: "Varsayılan Zil Sesi",
                customAudioUri = p[Keys.CUSTOM_AUDIO_URI] ?: "",
                customAudioName = p[Keys.CUSTOM_AUDIO_NAME] ?: "Seçilmedi",
                silentModeBehavior = p[Keys.SILENT_BEHAVIOR]?.let { runCatching { SilentModeBehavior.valueOf(it) }.getOrNull() } ?: SilentModeBehavior.RESPECT_SYSTEM,
                morningZikirReminderEnabled = p[Keys.MORNING_ZIKIR_REM] ?: false,
                morningZikirHour = p[Keys.MORNING_ZIKIR_H] ?: 7,
                morningZikirMinute = p[Keys.MORNING_ZIKIR_M] ?: 0,
                eveningZikirReminderEnabled = p[Keys.EVENING_ZIKIR_REM] ?: false,
                eveningZikirHour = p[Keys.EVENING_ZIKIR_H] ?: 18,
                eveningZikirMinute = p[Keys.EVENING_ZIKIR_M] ?: 0,
                themeMode = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK_NAVY,
                uiFontScale = p[Keys.UI_FONT_SCALE] ?: 1.0f,
                highContrastEnabled = p[Keys.HIGH_CONTRAST] ?: false,
                appAudioVolume = p[Keys.AUDIO_VOLUME] ?: 0.85f,
                language = p[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.TURKISH,
                zikirProgressDate = storedDate,
                zikirCounts = zikirMap,
                zikirmatikCount = p[Keys.ZIKIRMATIK_COUNT] ?: 0,
                zikirmatikTarget = p[Keys.ZIKIRMATIK_TARGET] ?: 33,
                zikirmatikLabel = p[Keys.ZIKIRMATIK_LABEL] ?: "Subhanallah",
                zikirmatikDailyDate = p[Keys.ZIKIRMATIK_DAILY_DATE] ?: todayKey,
                zikirmatikDailyTotal = if ((p[Keys.ZIKIRMATIK_DAILY_DATE] ?: todayKey) == todayKey) (p[Keys.ZIKIRMATIK_DAILY_TOTAL] ?: 0) else 0,
                zikirmatikSoundEnabled = p[Keys.ZIKIRMATIK_SOUND] ?: true,
                zikirVirtueEnabled = p[Keys.ZIKIR_VIRTUE_ENABLED] ?: true,
                zikirVirtueIntervalHours = p[Keys.ZIKIR_VIRTUE_HOURS] ?: 3,
                zikirVirtueDisplayMode = p[Keys.ZIKIR_VIRTUE_DISPLAY_MODE]?.let { runCatching { ZikirNotificationDisplayMode.valueOf(it) }.getOrNull() } ?: ZikirNotificationDisplayMode.TOP_BANNER,
                zikirVirtueAutoSpeak = p[Keys.ZIKIR_VIRTUE_AUTO_SPEAK] ?: false,
                zikirShowArabic = p[Keys.ZIKIR_SHOW_ARABIC] ?: true,
                zikirShowTransliteration = p[Keys.ZIKIR_SHOW_LATIN] ?: true,
                zikirVibrationEnabled = p[Keys.ZIKIR_VIBRATION] ?: true,
                zikirKeepScreenOn = p[Keys.ZIKIR_KEEP_SCREEN_ON] ?: true,
                zikirAutoIntervalSec = p[Keys.ZIKIR_AUTO_SEC] ?: 3,
                zikirTotalAllTime = p[Keys.ZIKIR_TOTAL_ALL_TIME] ?: 0,
                zikirArchive = parseArchiveJson(p[Keys.ZIKIR_ARCHIVE_JSON] ?: "{}"),
                selectedZikirIds = parseStringSetJson(p[Keys.SELECTED_ZIKIR_IDS_JSON] ?: "[]"),
                widgetOpacity = (p[Keys.WIDGET_OPACITY] ?: 0.90f).coerceIn(0.15f, 1.0f),
                widgetFontScale = (p[Keys.WIDGET_FONT_SCALE] ?: 0.90f).coerceIn(0.80f, 1.50f),
                periodicVoiceZikirEnabled = p[Keys.PERIODIC_VOICE_ZIKIR_ENABLED] ?: false,
                periodicVoiceZikirMinutes = p[Keys.PERIODIC_VOICE_ZIKIR_MINUTES] ?: 30,
                dailyLectureSuggestionEnabled = p[Keys.DAILY_LECTURE_ENABLED] ?: false,
                lastSeenVersionCode = p[Keys.LAST_SEEN_VERSION_CODE] ?: 0,
                seenNewBadges = parseStringSetJson(p[Keys.SEEN_NEW_BADGES_JSON] ?: "[]"),
                ongoingPrayerNotificationEnabled = p[Keys.ONGOING_PRAYER_NOTIF] ?: false,
                enabledSections = p[Keys.ENABLED_SECTIONS_JSON]?.let { parseStringSetJson(it) } ?: AppSection.defaultKeys,
                selectedAdhanIndex = (p[Keys.SELECTED_ADHAN_INDEX] ?: 1).coerceIn(1, 6),
                quranLastReadDate = p[Keys.QURAN_LAST_READ_DATE] ?: "",
                quranStreakDays = p[Keys.QURAN_STREAK_DAYS] ?: 0,
                quranReminderEnabled = p[Keys.QURAN_REMINDER_ENABLED] ?: true,
                fridaySunnahReminderEnabled = p[Keys.FRIDAY_SUNNAH_REMINDER] ?: true,
                quranOpenCount = p[Keys.QURAN_OPEN_COUNT] ?: 0,
                quranLastMushafType = p[Keys.QURAN_LAST_MUSHAF_TYPE] ?: "KELIME_MEALI",
                quranLastPage = (p[Keys.QURAN_LAST_PAGE] ?: 1).coerceAtLeast(1),
                quranBookmarks = parseQuranBookmarksJson(p[Keys.QURAN_BOOKMARKS_JSON] ?: "[]"),
                quranReadingTheme = p[Keys.QURAN_READING_THEME] ?: "LIGHT",
                quranKeepScreenOn = p[Keys.QURAN_KEEP_SCREEN_ON] ?: true,
                appSoundQuickMode = p[Keys.APP_SOUND_QUICK_MODE]?.let { runCatching { AppSoundQuickMode.valueOf(it) }.getOrNull() } ?: AppSoundQuickMode.NORMAL,
                libraryFontSizeSp = (p[Keys.LIBRARY_FONT_SIZE_SP] ?: 16).coerceIn(12, 26),
                libraryLastBookId = p[Keys.LIBRARY_LAST_BOOK_ID] ?: "",
                libraryLastPageIndex = p[Keys.LIBRARY_LAST_PAGE_IDX] ?: 0,
                accentColorHex = p[Keys.ACCENT_COLOR_HEX] ?: 0xFFE9B83F,
                widgetNotificationStyle = p[Keys.WIDGET_NOTIF_STYLE]?.let { runCatching { WidgetNotificationStyle.valueOf(it) }.getOrNull() } ?: WidgetNotificationStyle.DARK_GOLD,
                notifiedUpdateVersionCode = p[Keys.NOTIFIED_UPDATE_VERSION] ?: 0,
                dismissedUpdateVersionCode = p[Keys.DISMISSED_UPDATE_VERSION_CODE] ?: 0,
                zikirmatikStyle = p[Keys.ZIKIRMATIK_STYLE]?.let { runCatching { ZikirmatikStyle.valueOf(it) }.getOrNull() } ?: ZikirmatikStyle.ALTIN_KANDIL,
                timeZoneId = p[Keys.TIME_ZONE_ID] ?: ""
            )
        }

    suspend fun setAppLanguage(lang: String) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = if (lang == "az") "az" else "tr" }
    }

    suspend fun setDismissedUpdateVersionCode(code: Int) {
        context.dataStore.edit { it[Keys.DISMISSED_UPDATE_VERSION_CODE] = code }
    }

    suspend fun setZikirmatikStyle(style: ZikirmatikStyle) {
        context.dataStore.edit { it[Keys.ZIKIRMATIK_STYLE] = style.name }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun updateLocation(cityName: String, lat: Double, lon: Double, isAuto: Boolean, timeZoneId: String = "") {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = cityName
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.USE_AUTO_LOCATION] = isAuto
            it[Keys.TIME_ZONE_ID] = timeZoneId
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setAsrJuristic(juristic: AsrJuristic) {
        context.dataStore.edit { it[Keys.ASR_JURISTIC] = juristic.name }
    }

    suspend fun setHighLatitudeRule(rule: HighLatitudeRule) {
        context.dataStore.edit { it[Keys.HIGH_LAT_RULE] = rule.name }
    }

    suspend fun setMasterNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_NOTIF] = enabled }
    }

    suspend fun setPrayerNotification(prayer: PrayerName, enabled: Boolean) {
        context.dataStore.edit {
            when (prayer) {
                PrayerName.IMSAK -> it[Keys.IMSAK_NOTIF] = enabled
                PrayerName.GUNES -> it[Keys.SUNRISE_REMINDER] = enabled
                PrayerName.OGLE -> it[Keys.OGLE_NOTIF] = enabled
                PrayerName.IKINDI -> it[Keys.IKINDI_NOTIF] = enabled
                PrayerName.AKSAM -> it[Keys.AKSAM_NOTIF] = enabled
                PrayerName.YATSI -> it[Keys.YATSI_NOTIF] = enabled
            }
        }
    }

    suspend fun setReminderMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.REMINDER_MINUTES] = minutes }
    }

    suspend fun setNotificationSoundMode(mode: NotificationSoundMode) {
        context.dataStore.edit { it[Keys.NOTIF_SOUND_MODE] = mode.name }
    }

    suspend fun setRingtone(uri: String, title: String) {
        context.dataStore.edit {
            it[Keys.RINGTONE_URI] = uri
            it[Keys.RINGTONE_NAME] = title
            it[Keys.NOTIF_SOUND_MODE] = NotificationSoundMode.VOICE_COUNTDOWN.name
        }
    }

    suspend fun setCustomAudio(uri: String, displayName: String) {
        context.dataStore.edit {
            it[Keys.CUSTOM_AUDIO_URI] = uri
            it[Keys.CUSTOM_AUDIO_NAME] = displayName
            it[Keys.NOTIF_SOUND_MODE] = NotificationSoundMode.VOICE_COUNTDOWN.name
        }
    }

    suspend fun setSilentModeBehavior(behavior: SilentModeBehavior) {
        context.dataStore.edit { it[Keys.SILENT_BEHAVIOR] = behavior.name }
    }

    suspend fun setZikirReminder(period: ZikirPeriod, enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            if (period == ZikirPeriod.MORNING) {
                it[Keys.MORNING_ZIKIR_REM] = enabled
                it[Keys.MORNING_ZIKIR_H] = hour
                it[Keys.MORNING_ZIKIR_M] = minute
            } else {
                it[Keys.EVENING_ZIKIR_REM] = enabled
                it[Keys.EVENING_ZIKIR_H] = hour
                it[Keys.EVENING_ZIKIR_M] = minute
            }
        }
    }

    suspend fun updateZikirCount(zikirId: String, count: Int) {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        context.dataStore.edit { prefs ->
            val currentDate = prefs[Keys.ZIKIR_DATE] ?: todayKey
            val persistentDuaIds = ZikirCatalog.categories
                .firstOrNull { it.id == "kuran_hadis_dualar" }
                ?.items?.map { it.id }?.toSet() ?: emptySet()
            val rawMap = parseCountsJson(prefs[Keys.ZIKIR_COUNTS_JSON] ?: "{}")
            val map = if (currentDate == todayKey) {
                rawMap.toMutableMap()
            } else {
                rawMap.filterKeys { it in persistentDuaIds }.toMutableMap()
            }
            val prevCount = map[zikirId] ?: 0
            val delta = (count - prevCount).coerceAtLeast(0)
            map[zikirId] = count
            prefs[Keys.ZIKIR_DATE] = todayKey
            prefs[Keys.ZIKIR_COUNTS_JSON] = JSONObject(map as Map<*, *>).toString()

            if (delta > 0) {
                val label = ZikirCatalog.categories.flatMap { it.items }.firstOrNull { it.id == zikirId }?.title ?: "Zikir"
                prefs[Keys.ZIKIR_TOTAL_ALL_TIME] = (prefs[Keys.ZIKIR_TOTAL_ALL_TIME] ?: 0) + delta
                prefs[Keys.ZIKIR_ARCHIVE_JSON] = updateArchiveJson(
                    prefs[Keys.ZIKIR_ARCHIVE_JSON] ?: "{}",
                    todayKey,
                    label,
                    delta
                )
            }
        }
    }

    suspend fun resetZikirPeriod(period: ZikirPeriod) {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val idsToReset = ZikirCatalog.forPeriod(period).map { it.id }.toSet()
        context.dataStore.edit { prefs ->
            val map = parseCountsJson(prefs[Keys.ZIKIR_COUNTS_JSON] ?: "{}").toMutableMap()
            idsToReset.forEach { map.remove(it) }
            prefs[Keys.ZIKIR_DATE] = todayKey
            prefs[Keys.ZIKIR_COUNTS_JSON] = JSONObject(map as Map<*, *>).toString()
        }
    }

    suspend fun incrementZikirmatik() {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ZIKIRMATIK_COUNT] ?: 0
            val label = prefs[Keys.ZIKIRMATIK_LABEL] ?: "Subhanallah"
            val savedDate = prefs[Keys.ZIKIRMATIK_DAILY_DATE] ?: todayKey
            val dailyTotal = if (savedDate == todayKey) (prefs[Keys.ZIKIRMATIK_DAILY_TOTAL] ?: 0) else 0
            prefs[Keys.ZIKIRMATIK_COUNT] = current + 1
            prefs[Keys.ZIKIRMATIK_DAILY_DATE] = todayKey
            prefs[Keys.ZIKIRMATIK_DAILY_TOTAL] = dailyTotal + 1
            prefs[Keys.ZIKIR_TOTAL_ALL_TIME] = (prefs[Keys.ZIKIR_TOTAL_ALL_TIME] ?: 0) + 1
            prefs[Keys.ZIKIR_ARCHIVE_JSON] = updateArchiveJson(
                prefs[Keys.ZIKIR_ARCHIVE_JSON] ?: "{}",
                todayKey,
                label,
                1
            )
        }
    }

    suspend fun decrementZikirmatik() {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ZIKIRMATIK_COUNT] ?: 0
            if (current > 0) {
                prefs[Keys.ZIKIRMATIK_COUNT] = current - 1
                val label = prefs[Keys.ZIKIRMATIK_LABEL] ?: "Subhanallah"
                val savedDate = prefs[Keys.ZIKIRMATIK_DAILY_DATE] ?: todayKey
                if (savedDate == todayKey) {
                    val dailyTotal = prefs[Keys.ZIKIRMATIK_DAILY_TOTAL] ?: 0
                    if (dailyTotal > 0) prefs[Keys.ZIKIRMATIK_DAILY_TOTAL] = dailyTotal - 1
                }
                val allTime = prefs[Keys.ZIKIR_TOTAL_ALL_TIME] ?: 0
                if (allTime > 0) prefs[Keys.ZIKIR_TOTAL_ALL_TIME] = allTime - 1
                prefs[Keys.ZIKIR_ARCHIVE_JSON] = updateArchiveJson(
                    prefs[Keys.ZIKIR_ARCHIVE_JSON] ?: "{}",
                    todayKey,
                    label,
                    -1
                )
            }
        }
    }

    suspend fun resetZikirmatikSession() {
        context.dataStore.edit { prefs -> prefs[Keys.ZIKIRMATIK_COUNT] = 0 }
    }

    suspend fun setZikirmatikConfig(label: String, target: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ZIKIRMATIK_LABEL] = label
            prefs[Keys.ZIKIRMATIK_TARGET] = target
        }
    }

    suspend fun setZikirVirtueReminder(
        enabled: Boolean,
        intervalHours: Int,
        displayMode: ZikirNotificationDisplayMode = ZikirNotificationDisplayMode.TOP_BANNER,
        autoSpeak: Boolean = false
    ) {
        context.dataStore.edit {
            it[Keys.ZIKIR_VIRTUE_ENABLED] = enabled
            it[Keys.ZIKIR_VIRTUE_HOURS] = intervalHours.coerceIn(1, 12)
            it[Keys.ZIKIR_VIRTUE_DISPLAY_MODE] = displayMode.name
            it[Keys.ZIKIR_VIRTUE_AUTO_SPEAK] = autoSpeak
        }
    }

    suspend fun setZikirLocalSettings(
        showArabic: Boolean,
        showLatin: Boolean,
        vibration: Boolean,
        keepScreenOn: Boolean,
        soundEnabled: Boolean,
        autoSec: Int
    ) {
        context.dataStore.edit {
            it[Keys.ZIKIR_SHOW_ARABIC] = showArabic
            it[Keys.ZIKIR_SHOW_LATIN] = showLatin
            it[Keys.ZIKIR_VIBRATION] = vibration
            it[Keys.ZIKIR_KEEP_SCREEN_ON] = keepScreenOn
            it[Keys.ZIKIRMATIK_SOUND] = soundEnabled
            it[Keys.ZIKIR_AUTO_SEC] = autoSec.coerceIn(1, 15)
        }
    }

    suspend fun resetAllZikirStats() {
        context.dataStore.edit {
            it[Keys.ZIKIRMATIK_COUNT] = 0
            it[Keys.ZIKIRMATIK_DAILY_TOTAL] = 0
            it[Keys.ZIKIR_TOTAL_ALL_TIME] = 0
            it[Keys.ZIKIR_COUNTS_JSON] = "{}"
            it[Keys.ZIKIR_ARCHIVE_JSON] = "{}"
        }
    }

    suspend fun setZikirmatikSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.ZIKIRMATIK_SOUND] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUiAppearance(fontScale: Float, highContrast: Boolean) {
        context.dataStore.edit {
            it[Keys.UI_FONT_SCALE] = fontScale.coerceIn(0.85f, 1.3f)
            it[Keys.HIGH_CONTRAST] = highContrast
        }
    }

    suspend fun setPeriodicVoiceZikir(enabled: Boolean, minutes: Int) {
        context.dataStore.edit {
            it[Keys.PERIODIC_VOICE_ZIKIR_ENABLED] = enabled
            it[Keys.PERIODIC_VOICE_ZIKIR_MINUTES] = minutes.coerceIn(1, 43200)
        }
    }

    suspend fun setLastSeenVersionCode(code: Int) {
        context.dataStore.edit { it[Keys.LAST_SEEN_VERSION_CODE] = code }
    }

    suspend fun markNewBadgeSeen(key: String) {
        context.dataStore.edit { prefs ->
            val cur = parseStringSetJson(prefs[Keys.SEEN_NEW_BADGES_JSON] ?: "[]").toMutableSet()
            if (cur.add(key)) {
                prefs[Keys.SEEN_NEW_BADGES_JSON] = org.json.JSONArray(cur.toList()).toString()
            }
        }
    }

    suspend fun setDailyLectureSuggestion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_LECTURE_ENABLED] = enabled }
    }

    suspend fun setOngoingPrayerNotification(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ONGOING_PRAYER_NOTIF] = enabled }
    }

    suspend fun setSectionEnabled(key: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_SECTIONS_JSON]?.let { parseStringSetJson(it) }?.toMutableSet()
                ?: AppSection.defaultKeys.toMutableSet()
            if (enabled) current.add(key) else current.remove(key)
            prefs[Keys.ENABLED_SECTIONS_JSON] = org.json.JSONArray(current.toList()).toString()
        }
    }


    suspend fun markQuranReadToday(): Int {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = java.util.Calendar.getInstance()
        val today = fmt.format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_MONTH, -1)
        val yesterday = fmt.format(cal.time)
        var newStreak = 1
        context.dataStore.edit { p ->
            val last = p[Keys.QURAN_LAST_READ_DATE] ?: ""
            val curStreak = p[Keys.QURAN_STREAK_DAYS] ?: 0
            newStreak = when (last) {
                today -> curStreak.coerceAtLeast(1)
                yesterday -> curStreak + 1
                else -> 1
            }
            p[Keys.QURAN_LAST_READ_DATE] = today
            p[Keys.QURAN_STREAK_DAYS] = newStreak
        }
        return newStreak
    }


    suspend fun setAppSoundQuickMode(mode: AppSoundQuickMode) {
        context.dataStore.edit { it[Keys.APP_SOUND_QUICK_MODE] = mode.name }
    }

    suspend fun setLibraryFontSize(sp: Int) {
        context.dataStore.edit { it[Keys.LIBRARY_FONT_SIZE_SP] = sp.coerceIn(12, 26) }
    }


    suspend fun setAccentColorHex(argb: Long) {
        context.dataStore.edit { it[Keys.ACCENT_COLOR_HEX] = argb }
    }

    suspend fun setWidgetNotificationStyle(style: WidgetNotificationStyle) {
        context.dataStore.edit { it[Keys.WIDGET_NOTIF_STYLE] = style.name }
    }

    suspend fun setNotifiedUpdateVersionCode(code: Int) {
        context.dataStore.edit { it[Keys.NOTIFIED_UPDATE_VERSION] = code }
    }

    suspend fun setLibraryProgress(bookId: String, pageNum: Int) {
        context.dataStore.edit {
            it[Keys.LIBRARY_LAST_BOOK_ID] = bookId
            it[Keys.LIBRARY_LAST_PAGE_IDX] = pageNum.coerceAtLeast(0)
        }
    }

    suspend fun setSelectedAdhanIndex(index: Int) {
        context.dataStore.edit { it[Keys.SELECTED_ADHAN_INDEX] = index.coerceIn(1, 6) }
    }

    suspend fun setQuranReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QURAN_REMINDER_ENABLED] = enabled }
    }

    suspend fun setFridaySunnahReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FRIDAY_SUNNAH_REMINDER] = enabled }
    }

    suspend fun incrementQuranOpenCount() {
        context.dataStore.edit {
            it[Keys.QURAN_OPEN_COUNT] = (it[Keys.QURAN_OPEN_COUNT] ?: 0) + 1
        }
    }

    suspend fun completeOnboardingAtomic(versionCode: Int) {
        context.dataStore.edit {
            it[Keys.LAST_SEEN_VERSION_CODE] = versionCode
            it[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setQuranProgress(mushafType: String, page: Int) {
        context.dataStore.edit {
            it[Keys.QURAN_LAST_MUSHAF_TYPE] = mushafType
            it[Keys.QURAN_LAST_PAGE] = page.coerceAtLeast(1)
        }
    }

    suspend fun setQuranReadingTheme(theme: String) {
        context.dataStore.edit { it[Keys.QURAN_READING_THEME] = theme }
    }

    suspend fun setQuranKeepScreenOn(keep: Boolean) {
        context.dataStore.edit { it[Keys.QURAN_KEEP_SCREEN_ON] = keep }
    }

    suspend fun addQuranBookmark(bookmark: QuranBookmark) {
        context.dataStore.edit { prefs ->
            val list = parseQuranBookmarksJson(prefs[Keys.QURAN_BOOKMARKS_JSON] ?: "[]")
                .filterNot { it.mushafType == bookmark.mushafType && it.page == bookmark.page }
                .toMutableList()
            list.add(0, bookmark)
            prefs[Keys.QURAN_BOOKMARKS_JSON] = encodeQuranBookmarksJson(list)
        }
    }

    suspend fun removeQuranBookmark(id: String) {
        context.dataStore.edit { prefs ->
            val list = parseQuranBookmarksJson(prefs[Keys.QURAN_BOOKMARKS_JSON] ?: "[]")
                .filterNot { it.id == id }
            prefs[Keys.QURAN_BOOKMARKS_JSON] = encodeQuranBookmarksJson(list)
        }
    }

    suspend fun setEnabledSections(keys: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ENABLED_SECTIONS_JSON] = org.json.JSONArray(keys.toList()).toString()
        }
    }

    suspend fun setWidgetOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.WIDGET_OPACITY] = opacity.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setWidgetFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.WIDGET_FONT_SCALE] = scale.coerceIn(0.80f, 1.50f) }
    }

    suspend fun setAppAudioVolume(volume: Float) {
        context.dataStore.edit { it[Keys.AUDIO_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun toggleSelectedZikirId(id: String) {
        context.dataStore.edit { prefs ->
            val cur = parseStringSetJson(prefs[Keys.SELECTED_ZIKIR_IDS_JSON] ?: "[]").toMutableSet()
            if (cur.contains(id)) cur.remove(id) else cur.add(id)
            prefs[Keys.SELECTED_ZIKIR_IDS_JSON] = org.json.JSONArray(cur.toList()).toString()
        }
    }

    suspend fun toggleSelectedCategoryIds(ids: List<String>, selectAll: Boolean) {
        context.dataStore.edit { prefs ->
            val cur = parseStringSetJson(prefs[Keys.SELECTED_ZIKIR_IDS_JSON] ?: "[]").toMutableSet()
            if (selectAll) cur.addAll(ids) else cur.removeAll(ids.toSet())
            prefs[Keys.SELECTED_ZIKIR_IDS_JSON] = org.json.JSONArray(cur.toList()).toString()
        }
    }

    suspend fun exportZikirBackupJson(): String {
        val prefs = preferencesFlow.first()
        val raw = context.dataStore.data.first()
        val root = JSONObject()
        root.put("app", "HaydiNamaza")
        root.put("version", 1)
        root.put("exportedAt", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
        root.put("zikirmatikCount", prefs.zikirmatikCount)
        root.put("zikirmatikTarget", prefs.zikirmatikTarget)
        root.put("zikirmatikLabel", prefs.zikirmatikLabel)
        root.put("zikirmatikDailyDate", prefs.zikirmatikDailyDate)
        root.put("zikirmatikDailyTotal", prefs.zikirmatikDailyTotal)
        root.put("zikirTotalAllTime", prefs.zikirTotalAllTime)
        root.put("zikirDate", raw[Keys.ZIKIR_DATE] ?: "")
        root.put("zikirCountsJson", raw[Keys.ZIKIR_COUNTS_JSON] ?: "{}")
        root.put("zikirArchiveJson", raw[Keys.ZIKIR_ARCHIVE_JSON] ?: "{}")
        root.put("selectedZikirIdsJson", raw[Keys.SELECTED_ZIKIR_IDS_JSON] ?: "[]")
        return root.toString(2)
    }

    suspend fun importZikirBackupJson(rawText: String): Boolean {
        return runCatching {
            val root = JSONObject(rawText.trim())
            if (root.optString("app") != "HaydiNamaza") return false
            context.dataStore.edit { p ->
                p[Keys.ZIKIRMATIK_COUNT] = root.optInt("zikirmatikCount", 0)
                p[Keys.ZIKIRMATIK_TARGET] = root.optInt("zikirmatikTarget", 33).coerceAtLeast(1)
                p[Keys.ZIKIRMATIK_LABEL] = root.optString("zikirmatikLabel", "Subhanallah").ifBlank { "Subhanallah" }
                val dailyDate = root.optString("zikirmatikDailyDate", "")
                if (dailyDate.isNotBlank()) p[Keys.ZIKIRMATIK_DAILY_DATE] = dailyDate
                p[Keys.ZIKIRMATIK_DAILY_TOTAL] = root.optInt("zikirmatikDailyTotal", 0)
                p[Keys.ZIKIR_TOTAL_ALL_TIME] = root.optInt("zikirTotalAllTime", 0)
                val zDate = root.optString("zikirDate", "")
                if (zDate.isNotBlank()) p[Keys.ZIKIR_DATE] = zDate
                p[Keys.ZIKIR_COUNTS_JSON] = root.optString("zikirCountsJson", "{}")
                p[Keys.ZIKIR_ARCHIVE_JSON] = root.optString("zikirArchiveJson", "{}")
                p[Keys.SELECTED_ZIKIR_IDS_JSON] = root.optString("selectedZikirIdsJson", "[]")
            }
            true
        }.getOrDefault(false)
    }

    private fun parseStringSetJson(json: String): Set<String> {
        val set = mutableSetOf<String>()
        runCatching {
            val arr = org.json.JSONArray(json)
            for (i in 0 until arr.length()) {
                val v = arr.optString(i, "")
                if (v.isNotBlank()) set.add(v)
            }
        }
        return set
    }

    private fun parseCountsJson(json: String): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        runCatching {
            val obj = JSONObject(json)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.optInt(k, 0)
            }
        }
        return result
    }

    private fun updateArchiveJson(json: String, dateKey: String, label: String, delta: Int): String {
        return runCatching {
            val root = if (json.isBlank()) JSONObject() else JSONObject(json)
            val dayObj = root.optJSONObject(dateKey) ?: JSONObject()
            val curTotal = dayObj.optInt("total", 0)
            val nextTotal = (curTotal + delta).coerceAtLeast(0)
            dayObj.put("total", nextTotal)
            val itemsObj = dayObj.optJSONObject("items") ?: JSONObject()
            val curLabelCount = itemsObj.optInt(label, 0)
            val nextLabelCount = (curLabelCount + delta).coerceAtLeast(0)
            if (nextLabelCount > 0) {
                itemsObj.put(label, nextLabelCount)
            } else {
                itemsObj.remove(label)
            }
            dayObj.put("items", itemsObj)
            root.put(dateKey, dayObj)
            root.toString()
        }.getOrDefault(json)
    }

    private fun parseArchiveJson(json: String): List<ZikirArchiveEntry> {
        val list = mutableListOf<ZikirArchiveEntry>()
        val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outFmt = SimpleDateFormat("d MMMM yyyy, EEEE", Locale("tr", "TR"))
        runCatching {
            val root = JSONObject(json)
            val keys = root.keys()
            while (keys.hasNext()) {
                val dateKey = keys.next()
                val dayObj = root.optJSONObject(dateKey) ?: continue
                val total = dayObj.optInt("total", 0)
                if (total <= 0) continue
                val itemsObj = dayObj.optJSONObject("items")
                val breakdown = mutableMapOf<String, Int>()
                if (itemsObj != null) {
                    val itemKeys = itemsObj.keys()
                    while (itemKeys.hasNext()) {
                        val k = itemKeys.next()
                        val v = itemsObj.optInt(k, 0)
                        if (v > 0) breakdown[k] = v
                    }
                }
                val parsedDate = runCatching { inFmt.parse(dateKey) }.getOrNull()
                val display = if (parsedDate != null) outFmt.format(parsedDate) else dateKey
                list.add(
                    ZikirArchiveEntry(
                        dateKey = dateKey,
                        dayDisplay = display,
                        totalCount = total,
                        breakdown = breakdown
                    )
                )
            }
        }
        return list.sortedByDescending { it.dateKey }
    }

    private fun parseQuranBookmarksJson(raw: String): List<QuranBookmark> = runCatching {
        val arr = org.json.JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    QuranBookmark(
                        id = obj.optString("id"),
                        mushafType = obj.optString("mushafType", "KELIME_MEALI"),
                        page = obj.optInt("page", 1),
                        surahName = obj.optString("surahName", ""),
                        note = obj.optString("note", ""),
                        createdAt = obj.optString("createdAt", "")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun encodeQuranBookmarksJson(list: List<QuranBookmark>): String {
        val arr = org.json.JSONArray()
        list.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.id)
                put("mushafType", b.mushafType)
                put("page", b.page)
                put("surahName", b.surahName)
                put("note", b.note)
                put("createdAt", b.createdAt)
            })
        }
        return arr.toString()
    }
}
