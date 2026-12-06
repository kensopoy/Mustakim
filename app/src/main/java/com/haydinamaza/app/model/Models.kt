package com.haydinamaza.app.model

data class City(
    val plateCode: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = ""
)

enum class PrayerName(val displayName: String, val shortName: String, val isFard: Boolean = true) {
    IMSAK("Sabah Namazı", "Sabah", true),
    GUNES("Güneş", "Güneş", false),
    OGLE("Öğle", "Öğle", true),
    IKINDI("İkindi", "İkindi", true),
    AKSAM("Akşam", "Akşam", true),
    YATSI("Yatsı", "Yatsı", true)
}

data class PrayerTimeItem(
    val prayer: PrayerName,
    val hour: Int,
    val minute: Int,
    val timestampMillis: Long
) {
    val formatted: String
        get() = String.format("%02d:%02d", hour, minute)
}

data class DailyPrayerTimes(
    val dateMillis: Long,
    val imsak: PrayerTimeItem,
    val gunes: PrayerTimeItem,
    val ogle: PrayerTimeItem,
    val ikindi: PrayerTimeItem,
    val aksam: PrayerTimeItem,
    val yatsi: PrayerTimeItem
) {
    val allItems: List<PrayerTimeItem>
        get() = listOf(imsak, gunes, ogle, ikindi, aksam, yatsi)

    val fardItems: List<PrayerTimeItem>
        get() = listOf(imsak, ogle, ikindi, aksam, yatsi)
}

data class NextPrayerInfo(
    val prayer: PrayerName,
    val targetMillis: Long,
    val formattedTime: String,
    val remainingMillis: Long
)

enum class CalculationMethod(
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    DIYANET("Diyanet İşleri Başkanlığı", 18.0, 17.0),
    MWL("Müslüman Dünya Birliği (MWL)", 18.0, 17.0),
    ISNA("Kuzey Amerika (ISNA)", 15.0, 15.0),
    UMM_AL_QURA("Ümmü'l-Kura (Mekke)", 18.5, 0.0, 90),
    EGYPTIAN("Mısır Genel Kurumu", 19.5, 17.5),
    AZERBAIJAN_QMI("Azərbaycan (Qafqaz Müsəlmanları İdarəsi)", 18.0, 17.0)
}

enum class AsrJuristic(val displayName: String, val shadowFactor: Int) {
    STANDARD("Şafii / Standart (1x)", 1),
    HANAFI("Hanefi (2x)", 2)
}

enum class HighLatitudeRule(val displayName: String) {
    MIDDLE_OF_NIGHT("Gecenin Yarısı"),
    ONE_SEVENTH("Gecenin Yedide Biri"),
    ANGLE_BASED("Açı Tabanlı"),
    NONE("Kapalı")
}

enum class NotificationSoundMode(val displayName: String) {
    SHORT_ADHAN("Kısa Ezan"),
    VOICE_COUNTDOWN("Sesli Kalan Süre")
}

enum class QuranMushafType(
    val key: String,
    val title: String,
    val subtitle: String,
    val approxSizeLabel: String,
    val assetFileName: String,
    val defaultDownloadUrl: String
) {
    MEDINE_MUSHAFI(
        key = "MEDINE_MUSHAFI",
        title = "Medine Mushafı",
        subtitle = "15 Satırlı Klasik Medine Baskısı",
        approxSizeLabel = "127 MB",
        assetFileName = "medine_mushafi.pdf",
        defaultDownloadUrl = "https://tevhidvesunnet.net/dosya/medine-mushafi.pdf"
    ),
    HAFIZ_OSMAN(
        key = "HAFIZ_OSMAN",
        title = "Hafız Osman Hattı",
        subtitle = "Klasik Osmanlı Hattı Mushaf-ı Şerif",
        approxSizeLabel = "96 MB",
        assetFileName = "hafizosman.pdf",
        defaultDownloadUrl = "https://webdosya.diyanet.gov.tr/kuran/kuranikerim/dosyalar/document/kuran.pdf"
    ),
    TECVIDLI_MEDINE(
        key = "TECVIDLI_MEDINE",
        title = "Tecvidli Medine Mushafı",
        subtitle = "Renkli Tecvid Kurallı Medine Mushafı",
        approxSizeLabel = "192 MB",
        assetFileName = "tecvidli_medine_mushafi.pdf",
        defaultDownloadUrl = "https://tevhidvesunnet.net/dosya/Tecvidli-Medine-Mushafi.pdf"
    ),
    TURKCE_MUSHAF(
        key = "TURKCE_MUSHAF",
        title = "Türkçe Mushaf ve Meali",
        subtitle = "Kur'an-ı Kerim ve Türkçe Meali",
        approxSizeLabel = "177 MB",
        assetFileName = "turkce_mushaf_ve_meali.pdf",
        defaultDownloadUrl = "https://tevhidvesunnet.net/dosya/turkce-Mushaf-ve-Kurani-Kerim.pdf"
    ),
    KELIME_MEALI(
        key = "KELIME_MEALI",
        title = "Türkçe ve Kelime Meali",
        subtitle = "605 Sayfa • Kelime Kelime Türkçe Meal",
        approxSizeLabel = "38 MB",
        assetFileName = "kuran_kelime_meali.pdf",
        defaultDownloadUrl = "https://tevhidvesunnet.net/dosya/kuran-Kelime-Meali.pdf"
    )
}

enum class QuranReadingTheme(val key: String, val label: String) {
    LIGHT("LIGHT", "Gündüz"),
    SEPIA("SEPIA", "Sepya"),
    DARK("DARK", "Gece")
}

data class QuranBookmark(
    val id: String,
    val mushafType: String,
    val page: Int,
    val surahName: String,
    val note: String = "",
    val createdAt: String = ""
)

enum class SilentModeBehavior(val displayName: String, val description: String) {
    RESPECT_SYSTEM("Sistem Sessiz Moduna Uy", "Telefon sessizdeyken ses çalmaz, yalnızca sessiz bildirim gösterilir."),
    VIBRATE_ONLY("Yalnızca Titreşim", "Sessiz modda ses çalmaz, cihaz titreşir."),
    ALARM_STREAM_IF_ALLOWED("Alarm Kanalını Kullan (İzin Varsa)", "Android Rahatsız Etmeyin kurallarına uygun olarak alarm ses kanalını kullanır.")
}

enum class ThemeMode(val displayName: String) {
    DARK_NAVY("Koyu (Lacivert)"),
    LIGHT("Açık"),
    SYSTEM("Sistem")
}

enum class AppLanguage(val code: String, val displayName: String) {
    TURKISH("tr", "Türkçe")
}

enum class ZikirPeriod(val displayName: String, val subtitle: String) {
    MORNING("Sabah Zikirleri", "Güne sahih sünnet zikirleriyle başla"),
    EVENING("Akşam Zikirleri", "Günü sahih sünnet zikirleriyle tamamla")
}

enum class ZikirNotificationDisplayMode(val label: String) {
    TOP_BANNER("Yukarıdan Aşağı Bildirim"),
    CENTER_POPUP("Ekranın Ortasında Göster")
}

enum class ZikirListenLanguage(val label: String) {
    ARABIC("Arapça"),
    LATIN("Latince"),
    TURKISH("Türkçe")
}

data class ZikirArchiveEntry(
    val dateKey: String,
    val dayDisplay: String,
    val totalCount: Int,
    val breakdown: Map<String, Int> = emptyMap()
)

data class ZikirPopupData(
    val title: String,
    val message: String,
    val source: String = "",
    val displayMode: ZikirNotificationDisplayMode = ZikirNotificationDisplayMode.TOP_BANNER,
    val audioResName: String = ""
)

data class ZikirItem(
    val id: String,
    val title: String,
    val arabicText: String,
    val transliteration: String,
    val turkishMeaning: String,
    val targetCount: Int,
    val sourceCitation: String,
    val period: ZikirPeriod? = null
)


enum class ZikirmatikStyle(val displayName: String, val subtitle: String) {
    TESBIH_KEBIR("Tesbîh-i Kebîr", "Geniş tesbih taneleriyle çevrili büyük dokunma alanı"),
    ALTIN_KANDIL("Altın Kandil", "Tam ekran aşağıdan yukarıya sıvı altın dolgu"),
    SIDRE_HALKASI("Sidre Çerçevesi", "Koyu cam yüzey ve kenar boyunca akan ışık"),
    MIHRAB_INCI("Mihrâb-ı Tesbîh", "Mihrap kemerinde parlayan tesbih taneleri"),
    FECR_DALGASI("Fecr Dalgası", "Çerçevesiz gün doğumu dalgası ve halkalar")
}

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val appLanguage: String = "tr",
    val useAutoLocation: Boolean = false,
    val cityName: String = "Bursa",
    val latitude: Double = 40.1885,
    val longitude: Double = 29.0610,
    val calculationMethod: CalculationMethod = CalculationMethod.DIYANET,
    val asrJuristic: AsrJuristic = AsrJuristic.STANDARD,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    val masterNotificationsEnabled: Boolean = true,
    val imsakNotification: Boolean = true,
    val ogleNotification: Boolean = true,
    val ikindiNotification: Boolean = true,
    val aksamNotification: Boolean = true,
    val yatsiNotification: Boolean = true,
    val sunriseReminderEnabled: Boolean = false,
    val reminderMinutesBefore: Int = 5,
    val notificationSoundMode: NotificationSoundMode = NotificationSoundMode.VOICE_COUNTDOWN,
    val selectedRingtoneUri: String = "",
    val selectedRingtoneName: String = "Varsayılan Zil Sesi",
    val customAudioUri: String = "",
    val customAudioName: String = "Seçilmedi",
    val silentModeBehavior: SilentModeBehavior = SilentModeBehavior.RESPECT_SYSTEM,
    val morningZikirReminderEnabled: Boolean = false,
    val morningZikirHour: Int = 7,
    val morningZikirMinute: Int = 0,
    val eveningZikirReminderEnabled: Boolean = false,
    val eveningZikirHour: Int = 18,
    val eveningZikirMinute: Int = 0,
    val themeMode: ThemeMode = ThemeMode.DARK_NAVY,
    val uiFontScale: Float = 1.0f,
    val highContrastEnabled: Boolean = false,
    val appAudioVolume: Float = 0.85f,
    val language: AppLanguage = AppLanguage.TURKISH,
    val zikirProgressDate: String = "",
    val zikirCounts: Map<String, Int> = emptyMap(),
    val zikirmatikCount: Int = 0,
    val zikirmatikTarget: Int = 33,
    val zikirmatikLabel: String = "Subhanallah",
    val zikirmatikDailyDate: String = "",
    val zikirmatikDailyTotal: Int = 0,
    val zikirmatikSoundEnabled: Boolean = true,
    val zikirVirtueEnabled: Boolean = true,
    val zikirVirtueIntervalHours: Int = 3,
    val zikirVirtueDisplayMode: ZikirNotificationDisplayMode = ZikirNotificationDisplayMode.TOP_BANNER,
    val zikirVirtueAutoSpeak: Boolean = false,
    val zikirShowArabic: Boolean = true,
    val zikirShowTransliteration: Boolean = true,
    val zikirVibrationEnabled: Boolean = true,
    val zikirKeepScreenOn: Boolean = true,
    val zikirAutoIntervalSec: Int = 3,
    val zikirTotalAllTime: Int = 0,
    val zikirArchive: List<ZikirArchiveEntry> = emptyList(),
    val selectedZikirIds: Set<String> = emptySet(),
    val widgetOpacity: Float = 0.90f,
    val widgetFontScale: Float = 0.90f,
    val periodicVoiceZikirEnabled: Boolean = false,
    val periodicVoiceZikirMinutes: Int = 30,
    val dailyLectureSuggestionEnabled: Boolean = false,
    val lastSeenVersionCode: Int = 0,
    val seenNewBadges: Set<String> = emptySet(),
    val ongoingPrayerNotificationEnabled: Boolean = false,
    val enabledSections: Set<String> = AppSection.defaultKeys,
    val selectedAdhanIndex: Int = 1,
    val quranLastReadDate: String = "",
    val quranStreakDays: Int = 0,
    val quranReminderEnabled: Boolean = true,
    val fridaySunnahReminderEnabled: Boolean = true,
    val quranOpenCount: Int = 0,
    val quranLastMushafType: String = "KELIME_MEALI",
    val quranLastPage: Int = 1,
    val quranBookmarks: List<QuranBookmark> = emptyList(),
    val quranReadingTheme: String = "LIGHT",
    val quranKeepScreenOn: Boolean = true,
    val appSoundQuickMode: AppSoundQuickMode = AppSoundQuickMode.NORMAL,
    val libraryFontSizeSp: Int = 16,
    val libraryLastBookId: String = "",
    val libraryLastPageIndex: Int = 0,
    val accentColorHex: Long = 0xFFE9B83F,
    val widgetNotificationStyle: WidgetNotificationStyle = WidgetNotificationStyle.DARK_GOLD,
    val notifiedUpdateVersionCode: Int = 0,
    val dismissedUpdateVersionCode: Int = 0,
    val zikirmatikStyle: ZikirmatikStyle = ZikirmatikStyle.ALTIN_KANDIL,
    val timeZoneId: String = ""
) {
    fun isPrayerNotificationEnabled(prayer: PrayerName): Boolean {
        if (!masterNotificationsEnabled) return false
        return when (prayer) {
            PrayerName.IMSAK -> imsakNotification
            PrayerName.GUNES -> sunriseReminderEnabled
            PrayerName.OGLE -> ogleNotification
            PrayerName.IKINDI -> ikindiNotification
            PrayerName.AKSAM -> aksamNotification
            PrayerName.YATSI -> yatsiNotification
        }
    }
}


enum class WidgetNotificationStyle(val label: String, val description: String) {
    DARK_GOLD("Koyu Lacivert + Altın", "Klasik koyu lacivert zemin ve altın vurgular"),
    LIGHT_MATERIAL("Açık Buzlu Cam (Material)", "Ferah açık zemin, kapsül vakitler ve renkli aktif vakit"),
    EMERALD("Zümrüt Yeşil + Krem", "Huzurlu koyu yeşil zemin ve sıcak krem vurgular"),
    AMOLED_BLACK("Tam Siyah (AMOLED)", "Yüksek kontrastlı saf siyah zemin"),
    GLASS_GREEN_PILL("Yarı Saydam Cam + Yeşil Vurgu", "Yarı saydam cam zemin ve parlak yeşil aktif vakit kutusu"),
    OSMANLI_BORDO("Osmanlı Bordo", "Derin bordo kadife zemin ve altın kenar şeridi"),
    DERIN_TURKUAZ("Derin Turkuaz", "Huzurlu petrol turkuaz zemin ve parlak altın vurgular"),
    GECE_ALTIN_CERCEVE("Gece Altın Çerçeve", "Gece laciverti zemin ve ince altın çerçeve"),
    SEFFAF_MINIMAL_BUZ("Şeffaf Minimal Buz", "İnce buzlu şeffaf zemin ve sade beyaz hatlar")
}

object ThemeAccentPalette {
    val swatches: List<Pair<String, Long>> = listOf(
        "Altın (Varsayılan)" to 0xFFE9B83F,
        "Kızıl" to 0xFFDC2626,
        "Turuncu" to 0xFFD97706,
        "Bordo" to 0xFF7F1D1D,
        "Gül Kurusu" to 0xFF7A4B51,
        "Kahverengi" to 0xFF8B4527,
        "Gece Laciverti" to 0xFF1D4ED8,
        "Petrol Yeşili" to 0xFF0F4C5C,
        "Gök Mavisi" to 0xFF6488A5,
        "Turkuaz" to 0xFF4F8CA8,
        "Zümrüt Yeşili" to 0xFF1B8A6B,
        "Zeytin Yeşili" to 0xFF5D6D58,
        "Koyu Orman" to 0xFF3E4A42,
        "Kurşun Gri" to 0xFF475569,
        "Antrasit" to 0xFF4B5563,
        "Arduvaz" to 0xFF334155
    )
}

enum class AppSoundQuickMode(val label: String) {
    NORMAL("Ses ve Bildirimler Açık"),
    VIBRATE_ONLY("Sadece Titreşim (Ses Kapalı)"),
    SILENT_ALL("Tam Sessiz (Ses ve Bildirimler Kapalı)")
}

enum class AppSection(val key: String, val label: String, val description: String) {
    TIMES("times", "Vakitler", "Günlük namaz vakitleri sekmesi"),
    ZIKIR("zikir", "Zikirler", "Sahih zikirler ve Zikirmatik sekmesi"),
    LECTURES("lectures", "Sohbetler", "Tevhid ve Sünnet video sohbetleri"),
    QURAN("quran", "Kur'an-ı Kerim", "Hafız Osman Hattı, Medine Mushafı ve Kelime Meali"),
    LIBRARY("library", "Kitaplık", "Gömülü kitaplar ve metin okuyucu"),
    WOMEN("women", "Kadınlar İçin", "Hanımlara özel fıkıh ve âdâb bölümü"),
    QIBLA("qibla", "Kıble", "Canlı Kıble pusulası"),
    CALENDAR("calendar", "Dini Takvim", "Önemli gün ve geceler takvimi");

    companion object {
        val defaultKeys: Set<String> = entries.map { it.key }.toSet()
    }
}

data class ReleaseNotesInfo(
    val versionCode: Int,
    val versionName: String,
    val requiresOnboarding: Boolean,
    val notes: List<String>
)

object ReleaseNotesCatalog {
    val current = ReleaseNotesInfo(
        versionCode = 20,
        versionName = "0.20",
        requiresOnboarding = false,
        notes = listOf(
            "Zikirler ve Dualar bölümündeki tüm Arapça, Latince (okunuş) ve Türkçe (anlam) metinler birebir uyumlu olacak şekilde tashih edildi; ayet sonu işareti çakışmaları giderildi.",
            "Ana ekrandaki güncelleme uyarısının sağına kalıcı kapatma (×) butonu ve 5 saniyelik 'Ayarlardan Güncelleme Yapabilirsiniz' bilgilendirmesi eklendi.",
            "Kurulum ekranı sadeleştirildi (1. Adım..5. Adım göstergesi eklendi, Hızlı Kurulum ve tekrarlayan kilit ekranı izni kaldırıldı) ve kurulum sonrası otomatik ipuçları (Tips) kapatıldı.",
            "Ana ekran konum kapsülü uzun ilçe/şehir adlarında Hicri tarihle çakışmayacak şekilde düzenlendi; uygulama şimdilik yalnızca Türkçe olarak sadeleştirildi."
        )
    )
}
