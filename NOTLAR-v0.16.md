# Müstakim — v0.16 İçin Alınan Notlar

1. **Sağ Alt "Ayarlar" Sekmesi Doğrudan Ayarlar İçeriğini Açsın (`MainActivity.kt`)**:
   - Sağ alt köşedeki **"Ayarlar"** sekmesine tıklandığında ara kart ekranı (`MoreScreen`) açılmadan **doğrudan Ayarlar ekranı (`SettingsScreen`)** görüntülenecek.

2. **İstiğfar ve Tevbe Dualarının Sabah Zikirlerine Eklenmesi (`ZikirCatalog.kt`, `ExtraZikirCollections.kt`)**:
   - Dualar bölümündeki **İstiğfar ve Tevbe Duaları** (veya ilgili istiğfar/tevbe zikirleri) **Sabah Zikirleri** listesinin içine de eklenecek.

3. **Zikirler & Dualar — Tamamlanan Kartları Gizle & "Tekrar Geri Getir" Butonu (`ZikirScreen.kt`)**:
   - Sabah zikirleri ve dualar içindeki her kartın altındaki tamamlama butonuna tıklandığında o kart ekrandan gizlenecek/kaldırılacak.
   - Listedeki son kart da tamamlanıp gizlendiğinde ekranın ortasında tek bir sarı buton belirecek: **"Elhamdulillah zikirler tamamlandı, tekrar geri getir"**.
   - Bu butona basıldığında gizlenen tüm zikir/dua kartları tekrar geri getirilecek.

4. **Derin Uyku (Doze) Sırasında Gecikmeli Ezan Çalma Koruması (`AdhanAlarmReceiver.kt`)**:
   - `AdhanAlarmReceiver` içinde `goAsync()` süresince CPU'nun derin uykuya geçip ses çalmayı 6–7 dakika sonraya sarkıtmasını önlemek için `PowerManager.PARTIAL_WAKE_LOCK` (35 sn timeout ile `finally` bloğunda `release()`) eklenecek.
   - `isDelayed` (`> 2 dk`) kontrolü yalnızca `onReceive` başında değil, ses çalmadan **hemen önce** de tekrar kontrol edilecek.

5. **Azerbaycan Dili (`az` / Azərbaycanca) Desteği (`AppPreferences`, `SettingsScreen`, UI Metinleri)**:
   - Ayarlar ekranına **Uygulama Dili** seçimi eklenecek (**Türkçe** / **Azərbaycanca**).
   - Ana ekran, vakit isimleri (İmsak/Sübh, Günəş, Zöhr, Əsr, Məğrib, İşa), alt menü, ayarlar, zikir/dua ekran başlıkları ve bildirim metinleri Azerbaycan Türkçesine uyarlanacak.
   - **Kurulum Ekranı (`OnboardingScreen.kt`) & Bayraklar:** İlk kurulum (Onboarding) ekranının en başına/dil adımına ve Ayarlar ekranına **🇹🇷 Türkçe** ve **🇦🇿 Azərbaycanca** bayraklı dil seçim kartları eklenecek.
