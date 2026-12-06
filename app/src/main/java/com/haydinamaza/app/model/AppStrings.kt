package com.haydinamaza.app.model

data class AppStrings(
    val langCode: String,
    val tabHome: String,
    val tabTimes: String,
    val tabZikir: String,
    val tabLectures: String,
    val tabSettings: String,
    val settingsTitle: String,
    val secLocationTimes: String,
    val secNotificationsAudio: String,
    val secWidgetAppearance: String,
    val secLanguageApp: String,
    val languageTitle: String,
    val languageSubtitle: String,
    val tipsButtonTitle: String,
    val tipsButtonSubtitle: String,
    val tipsNext: String,
    val tipsDone: String,
    val tipsSkip: String,
    val tip1Title: String,
    val tip1Desc: String,
    val tip2Title: String,
    val tip2Desc: String,
    val tip3Title: String,
    val tip3Desc: String,
    val tip4Title: String,
    val tip4Desc: String
) {
    fun prayerLabel(prayer: PrayerName): String {
        if (langCode != "az") return prayer.displayName
        return when (prayer) {
            PrayerName.IMSAK -> "Sübh"
            PrayerName.GUNES -> "Günəş"
            PrayerName.OGLE -> "Zöhr"
            PrayerName.IKINDI -> "Əsr"
            PrayerName.AKSAM -> "Məğrib"
            PrayerName.YATSI -> "İşa"
        }
    }

    companion object {
        val TR = AppStrings(
            langCode = "tr",
            tabHome = "Ana Sayfa",
            tabTimes = "Vakitler",
            tabZikir = "Zikirler",
            tabLectures = "Sohbetler",
            tabSettings = "Ayarlar",
            settingsTitle = "Ayarlar",
            secLocationTimes = "Konum ve Vakit Hesaplama",
            secNotificationsAudio = "Bildirimler ve Ezan Sesleri",
            secWidgetAppearance = "Widget ve Görünüm",
            secLanguageApp = "Dil, İpuçları ve Uygulama",
            languageTitle = "Uygulama Dili",
            languageSubtitle = "Türkçe / Azərbaycanca seçimi",
            tipsButtonTitle = "Nasıl Kullanılır? (İpuçları)",
            tipsButtonSubtitle = "Ekran rehberini ve ok yönlendirmelerini tekrar göster",
            tipsNext = "İleri",
            tipsDone = "Başla",
            tipsSkip = "Atla",
            tip1Title = "Namaz Vakitleri & Geri Sayım",
            tip1Desc = "Bulunduğunuz ilçe için günlük vakitleri, sıradaki namaza kalan süreyi ve hızlı ses/sessiz modunu buradan yönetebilirsiniz.",
            tip2Title = "Kur'an, Kıble, Kitaplık & Zikirmatik",
            tip2Desc = "Ortadaki kısayol kartlarıyla Kur'an okuyup dinleyebilir, Kıble pusulasını açabilir veya Zikirmatik kullanabilirsiniz.",
            tip3Title = "Alt Menü Sekmeleri",
            tip3Desc = "Vakitler, Zikirler & Dualar ve İlmî Sohbetler bölümlerine tek dokunuşla geçiş yapın.",
            tip4Title = "Ayarlar, Bildirimler & Widget",
            tip4Desc = "Sağ alttaki Ayarlar'dan ezan sesini, bildirimleri ve ana ekran widget stilini dilediğiniz gibi özelleştirin."
        )

        val AZ = AppStrings(
            langCode = "az",
            tabHome = "Ana Səhifə",
            tabTimes = "Vaxtlar",
            tabZikir = "Zikrlər",
            tabLectures = "Söhbətlər",
            tabSettings = "Tənzimləmələr",
            settingsTitle = "Tənzimləmələr",
            secLocationTimes = "Məkan və Vaxt Hesablaması",
            secNotificationsAudio = "Bildirişlər və Azan Səsləri",
            secWidgetAppearance = "Vidcet və Görünüş",
            secLanguageApp = "Dil, İpucları və Tətbiq",
            languageTitle = "Tətbiq Dili",
            languageSubtitle = "Türkçe / Azərbaycanca seçimi",
            tipsButtonTitle = "Necə İstifadə Olunur? (İpucları)",
            tipsButtonSubtitle = "Ekran bələdçisini yenidən göstər",
            tipsNext = "İrəli",
            tipsDone = "Başla",
            tipsSkip = "Keç",
            tip1Title = "Namaz Vaxtları və Geri Sayım",
            tip1Desc = "Seçdiyiniz şəhər üçün gündəlik vaxtları, növbəti namaza qalan vaxtı və sürətli səs rejimini buradan idarə edin.",
            tip2Title = "Quran, Qiblə, Kitabxana və Zikrmatik",
            tip2Desc = "Qısa yol kartları ilə Quran oxuyub dinləyə, Qiblə kompasını aça və Zikrmatikdən istifadə edə bilərsiniz.",
            tip3Title = "Alt Menyu Bölmələri",
            tip3Desc = "Vaxtlar, Zikrlər & Dualar və Elmi Söhbətlər bölmələrinə bir toxunuşla keçid edin.",
            tip4Title = "Tənzimləmələr, Bildirişlər və Vidcet",
            tip4Desc = "Sağ altdakı Tənzimləmələrdən azan səsini, bildirişləri və vidcet üslubunu tənzimləyin."
        )

        fun forLang(code: String): AppStrings = if (code == "az") AZ else TR
    }
}
