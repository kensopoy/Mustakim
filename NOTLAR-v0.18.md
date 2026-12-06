# Müstakim — v0.18 İçin Alınan Notlar

1. **Kurulum Ekranının Tam Azerbaycan Türkçesi Çevirisi (`OnboardingScreen.kt`)**:
   - Kurulum ekranının 1. adımında **🇦🇿 Azərbaycanca** seçildiği anda tüm kurulum adımlarının başlıkları, açıklamaları, kart metinleri, izin butonları ve alt gezinme butonları (*Geri / İrəli / Bitir*) anında Azerbaycan Türkçesine dönecek.

2. **Kurulum Ekranındaki Tekrarlayan/Alt "Uygulama Dili" Bölümünün Kaldırılması (`OnboardingScreen.kt`)**:
   - Kurulumun en başında **🇹🇷 Türkçe / 🇦🇿 Azərbaycanca** zaten seçildiği için kurulum ekranının devamındaki/altındaki ayrı "Uygulama Dili" bölümü kaldırılacak.

3. **Doğal Azerbaycan Türkçesi (Azerice) Yazımı ve Üslubu (`AppStrings.kt`, Tüm Ekranlar)**:
   - Dil seçimi ve uygulama içi tüm metinler "Türkçe kelimelerin harfini değiştirme" şeklinde değil, **doğrudan Azerbaycan'da kullanılan gerçek uygulama dili/yazımına uygun doğal Azerice** olacak (*"Azərbaycan dili"*, *"Ayarlar"*, *"Namaz vaxtları"*, *"Növbəti namaz"*, *"Bildirişlər"*, *"Səs tənzimləmələri"*, *"Zikrlər və Dualar"*, *"Qiblə"*, *"Qurani-Kərim"*, *"Təqvim"* vb.).

4. **Sistem Düzeyinde Per-App Locale & %100 Azerbaycan Dili Dönüşümü (`AppCompatDelegate.setApplicationLocales`, `values-az/strings.xml`, Tüm Ekranlar & Araçlar)**:
   - Kurulumda veya Ayarlar'da **🇦🇿 Azərbaycan dili** seçildiği anda `AppCompatDelegate.setApplicationLocales` / `LocaleManager` ile uygulamanın Android sistem yerel ayarı (`az`) anında değiştirilecek; böylece **ikon üzerine basılı tutunca çıkan kısayol menüsü**, widget'lar, bildirim kanalları ve sistem metinleri dahil her şey anında Azerice olacak.
   - Uygulama içindeki tüm ekranlar (Ana Sayfa, Vakitler, Zikirler/Dualar arayüzü, Kur'an, Kıble, Zikirmatik, Kitaplık, Sohbetler, Kadınlar Bölümü, Takvim, Ayarlar, Bildirimler, Widget Kurulumu, Güncelleme/İzin diyalogları) sıfır Türkçe metin kalacak şekilde Azericeye çevrilecek.

5. **Dil Altyapısının Baştan Yenilenmesi & Kurulumda Vakit Hesaplama Yöntemi (`LocalAppStrings`, `values-az/strings.xml`, `OnboardingScreen.kt`)**:
   - Sabit Türkçe metinler yerine tüm uygulama **`LocalAppStrings` + `values/strings.xml` & `values-az/strings.xml` + sistem Locale (`attachBaseContext` / `LocaleManager`)** altyapısına geçirilecek; böylece 🇹🇷 Türkçe ↔ 🇦🇿 Azərbaycan dili arasında geçiş yapıldığında tüm menüler, kurulum, ayarlar, bildirimler, widgetlar ve uygulama kısayolları eksiksiz ve anında çift yönlü değişecek.
   - Kurulum ekranının 1. adımına (şehir seçiminin hemen altına) ve Ayarlar'a görünür **Hesaplama Yöntemi** kartı eklenecek (**Diyanet İşleri Başkanlığı** / **Azərbaycan — Qafqaz Müsəlmanları İdarəsi** / diğerleri; dil değişince otomatik seçilecek ve kullanıcı tarafından görülebilecek).

6. **Bluetooth Açma / Şart Koşma Olmaması (`LocationHelper.kt`, `OnboardingScreen.kt`, `AndroidManifest.xml`)**:
   - Uygulamada Bluetooth izni bulunmamaktadır; ayrıca `LocationHelper.kt` içindeki `LocationSettingsRequest.Builder()` için `.setNeedBle(false)` açıkça belirtilecek ve kurulumda konum/Bluetooth açma zorunluluğu olmadan şehir/ilçe seçimiyle doğrudan ilerlenebilecek.

7. **Cuma Sünnetleri Onayı & Kurulum-Ayarlar Eşitliği (`OnboardingScreen.kt`, `MoreAndSettingsScreen.kt`)**:
   - Kurulum ekranında Cuma sünnetleri yalnızca aktif/pasif onay anahtarı olarak yer alacak (doğrudan bilgi kartı/butonu olmayacak).
   - Kurulum ekranında açılıp kapanan veya izin istenen her ayar mutlaka Ayarlar ekranında da yer alacak.

8. **Anlık Dil Değişimi + Widget Güncelleme + Şehir Seçim Uyarısı (`MainActivity.kt`, `PrayerWidgets.kt`)**:
   - Dil değiştiğinde (`tr` ↔ `az`) tüm uygulama, widgetlar ve ek bileşenler anında yeni dile güncellenecek (`WidgetUpdater.updateAll` + `AdhanScheduler.rescheduleAll`).
   - Dil değişince kullanıcıya kendi dilinde uyarı çıkacak:
     - Türkçe'ye geçince: *"Dilinizi değiştirdiniz. Lütfen tekrar şehir ve ilçe seçiniz."* + şehir seçici açma butonu.
     - Azerice'ye geçince: *"Dilinizi dəyişdiniz. Zəhmət olmasa yenidən ölkə və şəhər seçin."* + şehir seçici açma butonu.

9. **Ana Zikirmatik Dairesel Progress Bar (`ZikirmatikScreen.kt`)**:
   - Zikirmatik ekranındaki yuvarlak zikir sayacının/butonunun etrafında hedefe göre dolan **dairesel progress bar** eklenecek.

10. **Namaz Sonrası Tesbihatta Geri Getir Butonu & 30 Günlük Zikir Fazileti Ayet/Hadis Arşivi (`ZikirScreen.kt`, `ZikirCatalog.kt`)**:
    - Namaz Sonrası Tesbihat tamamlandığında da ortada **"Elhamdulillah zikirler tamamlandı, tekrar geri getir"** sarı butonu çıkacak ve basılınca tüm adımlar geri gelecek.
    - Tamamlandı butonunun/kartının içinde zikir etmenin fazileti hakkında **30 maddelik ayet ve hadis arşivi** yer alacak; her gün/tamamlamada sıradaki ayet/hadis gösterilip 30 gün sonunda tekrar 1.'den başlayacak.
