package com.haydinamaza.app.model

import androidx.compose.runtime.staticCompositionLocalOf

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
    val tip4Desc: String,
    val nextLabel: String,
    val todayTimesTitle: String,
    val obStep1Title: String,
    val obStep1Desc: String,
    val obStep2Title: String,
    val obStep3Title: String,
    val obStep4Title: String,
    val obStep5Title: String,
    val obBack: String,
    val obNext: String,
    val obFinish: String,
    val obCalcMethodTitle: String,
    val obFridayQuestion: String,
    val obFridaySubtitle: String,
    val langSwitchTitle: String,
    val langSwitchMsg: String,
    val langSwitchChooseCity: String,
    val langSwitchLater: String,
    val restoreZikirBtn: String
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
            languageSubtitle = "Türkçe / Azərbaycan dili",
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
            tip4Desc = "Sağ alttaki Ayarlar'dan ezan sesini, bildirimleri ve ana ekran widget stilini dilediğiniz gibi özelleştirin.",
            nextLabel = "Sıradaki: ",
            todayTimesTitle = "Günün Namaz Vakitleri",
            obStep1Title = "1. Şehir ve İlçe Seçimi",
            obStep1Desc = "Namaz vakitlerinin ve kıble açısının doğru hesaplanması için bulunduğunuz il ve ilçeyi seçin.",
            obStep2Title = "2. İzinler ve Vakit Bildirimleri",
            obStep3Title = "3. Ezan ve Ses Tercihi",
            obStep4Title = "4. Görünüm ve Widget Araçları",
            obStep5Title = "5. Zikir ve Kur'an Hatırlatıcıları",
            obBack = "Geri",
            obNext = "İleri",
            obFinish = "Kurulumu Tamamla",
            obCalcMethodTitle = "Vakit Hesaplama Yöntemi",
            obFridayQuestion = "Cuma vaktinde Cuma namazı sünnetleri ile ilgili bilgi görmek ister misiniz?",
            obFridaySubtitle = "Yalnızca aktif edilirse Perşembe akşamından Cuma akşamına kadar gösterilir",
            langSwitchTitle = "Dil Değiştirildi",
            langSwitchMsg = "Dilinizi değiştirdiniz. Lütfen tekrar şehir ve ilçe seçiniz.",
            langSwitchChooseCity = "Şehir ve İlçe Seç",
            langSwitchLater = "Sonra",
            restoreZikirBtn = "Elhamdulillah zikirler tamamlandı, tekrar geri getir"
        )

        val AZ = AppStrings(
            langCode = "az",
            tabHome = "Ana səhifə",
            tabTimes = "Namaz vaxtları",
            tabZikir = "Zikrlər",
            tabLectures = "Söhbətlər",
            tabSettings = "Ayarlar",
            settingsTitle = "Ayarlar",
            secLocationTimes = "Məkan və Vaxt Hesablaması",
            secNotificationsAudio = "Bildirişlər və Azan Səsləri",
            secWidgetAppearance = "Vidcet və Görünüş",
            secLanguageApp = "Dil, Bələdçi və Tətbiq",
            languageTitle = "Tətbiq dili",
            languageSubtitle = "Türkçe / Azərbaycan dili",
            tipsButtonTitle = "Necə istifadə olunur?",
            tipsButtonSubtitle = "Ekran bələdçisini yenidən göstər",
            tipsNext = "İrəli",
            tipsDone = "Başla",
            tipsSkip = "Keç",
            tip1Title = "Namaz Vaxtları və Geri Sayım",
            tip1Desc = "Seçdiyiniz şəhər üçün gündəlik namaz vaxtlarını, növbəti namaza qalan vaxtı və səs rejimini buradan idarə edin.",
            tip2Title = "Qurani-Kərim, Qiblə, Kitabxana və Zikrmatik",
            tip2Desc = "Qısa yollarla Quran oxuyub dinləyə, Qiblə kompasını aça və Zikrmatikdən istifadə edə bilərsiniz.",
            tip3Title = "Alt Menyu Bölmələri",
            tip3Desc = "Namaz vaxtları, Zikrlər və Dualar, Elmi Söhbətlər bölmələrinə bir toxunuşla keçid edin.",
            tip4Title = "Ayarlar, Bildirişlər və Vidcet",
            tip4Desc = "Sağ altdakı Ayarlardan azan səsini, bildirişləri və vidcet üslubunu tənzimləyin.",
            nextLabel = "Növbəti namaz: ",
            todayTimesTitle = "Günün Namaz Vaxtları",
            obStep1Title = "1. Ölkə və Şəhər Seçimi",
            obStep1Desc = "Namaz vaxtlarının və qiblə istiqamətinin dəqiq hesablanması üçün şəhər və rayonunuzu seçin.",
            obStep2Title = "2. İcazələr və Namaz Bildirişləri",
            obStep3Title = "3. Azan və Səs Tənzimləmələri",
            obStep4Title = "4. Görünüş və Vidcetlər",
            obStep5Title = "5. Zikr və Quran Xatırlatmaları",
            obBack = "Geriyə",
            obNext = "İrəli",
            obFinish = "Quraşdırmanı tamamla",
            obCalcMethodTitle = "Vaxt Hesablama Üsulu",
            obFridayQuestion = "Cümə vaxtında Cümə namazı sünnələri haqqında məlumat görmək istəyirsiniz?",
            obFridaySubtitle = "Yalnız aktiv edilərsə Cümə axşamından Cümə günü axşama qədər göstərilir",
            langSwitchTitle = "Dil Dəyişdirildi",
            langSwitchMsg = "Dilinizi dəyişdiniz. Zəhmət olmasa yenidən ölkə və şəhər seçin.",
            langSwitchChooseCity = "Ölkə və Şəhər Seç",
            langSwitchLater = "Sonra",
            restoreZikirBtn = "Əlhəmdülillah zikrlər tamamlandı, yenidən geri gətir"
        )

        fun forLang(code: String): AppStrings = if (code == "az") AZ else TR
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings.TR }
