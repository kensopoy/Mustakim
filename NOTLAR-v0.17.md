# Müstakim — v0.17 İçin Alınan Notlar

1. **Kur'an İndirildi Bildiriminde "Göster" Doğrudan İndirilen Mushafı Açsın (`MainActivity.kt`, `QuranScreen.kt`)**:
   - `quranDownload.completedMushaf` banner'ındaki **"Göster"** butonuna tıklandığında yalnızca Kur'an-ı Kerim ana menüsüne gitmek yerine, indirilen mushaf (`doneMushaf`, ör. `HAFIZ_OSMAN`, `MEDINE`, `KELIME_MEALI`) parametre olarak aktarılıp **doğrudan o mushafın okuyucu ekranı** açılacak.

2. **Kurulum Ekranında Cuma Sünnetleri Onay Seçeneği (`OnboardingScreen.kt`)**:
   - Kurulum ekranındaki "Cuma sünnetlerini gör" bilgi butonunun yanına/yerine **"Cuma vaktinde Cuma namazı sünnetleri ile ilgili bilgi görmek ister misiniz?"** onay anahtarı/kutusu (`fridaySunnahReminderEnabled`) eklenecek.
   - Yalnızca bu onay işaretlenirse Perşembe akşamından Cuma akşamına kadar Cuma sünnetleri uyarısı/kartı ve Cuma bildirimi gösterilecek.

3. **Tam Azerbaycan Türkçesi (`az`) Yerelleştirmesi & Otomatik Azerbaycan Vakitleri (`AppStrings.kt`, `MainViewModel.kt`, Tüm Ekranlar, Widget & Bildirimler)**:
   - Kullanıcı **🇦🇿 Azərbaycanca** dilini seçtiğinde konum otomatik olarak **Bakü (Azərbaycan)** (veya Azerbaycan şehirleri) vakitlerine geçecek.
   - Ana ekran, geri sayım, vakit isimleri (*Sübh, Günəş, Zöhr, Əsr, Məğrib, İşa*), kurulum adımları, ayarlar, bildirimler, widgetlar ve zikir/dua ekran başlıkları dahil **tüm uygulama bileşenleri** eksiksiz Azerbaycan Türkçesine çevrilecek.

4. **Tüm Yeni Özelliklerde Çift Dil Kuralı (`tr` + `az`)**:
   - Bundan sonra eklenecek her özellik ve arayüz metni eşzamanlı olarak hem Türkçe hem Azerbaycan Türkçesine eklenecek.

5. **Uygulama İkonuna Uzun Basma Kısayolları (`res/xml/shortcuts.xml`, `AndroidManifest.xml`, `MainActivity.kt`)**:
   - Uygulama ikonuna basılı tutulduğunda çıkan Android kısayol menüsünde şu 4 bölüm yer alacak: **Kur'an-ı Kerim**, **Videolar (Sohbetler)**, **Kıble** ve **Zikirmatik** (tıklanınca doğrudan ilgili ekrana açılacak).

6. **İki Ülkeli Şehir/İlçe Seçimi & Azerbaycan Vakit Hesaplama Yöntemi (`CityPickerDialog`, `DistrictCatalog.kt`, `Models.kt`, `PrayerTimeCalculator.kt`, `OnboardingScreen.kt`)**:
   - Şehir/ilçe seçicisinde **🇹🇷 Türkiye** ve **🇦🇿 Azərbaycan** olmak üzere iki ülke sekmesi bulunacak; Azerbaycan'ın tüm şehirleri ve bağlı rayon/ilçeleri eksiksiz listelenecek.
   - Kurulum ve Ayarlar'daki hesaplama yöntemlerine **Azerbaycan (Qafqaz Müsəlmanları İdarəsi / Bakü)** seçeneği de eklenecek.
