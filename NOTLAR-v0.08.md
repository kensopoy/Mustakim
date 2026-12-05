# Müstakim — v0.08 İçin Alınan Notlar

1. **Yatay Widget "Araç Yüklenmiyor" Hatası (`widget_wide.xml`)**:
   - `widget_wide.xml` içine dikey ayırıcı çizgi olarak konulan `<View ... />` etiketi Android `RemoteViews` tarafından desteklenmediği için widget şişirilirken `InflateException` ("Araç yüklenmiyor") veriyordu.
   - Tüm `<View ... />` ayırıcılar `RemoteViews` destekli `<ImageView android:layout_width="1dp" android:layout_height="24dp" android:background="#33FFFFFF" />` ile değiştirilecek.

2. **Sohbetler ve İlmî Dersler Yüklenmeme Sorunu (`LecturesScreen.kt`, `build-apk.yml`)**:
   - Google Cloud Console'da API anahtarına **Android apps** (`com.haydinamaza.app` + SHA-1) kısıtlaması eklendiği için `HttpURLConnection` isteklerinde `X-Android-Package` ve `X-Android-Cert` (SHA-1) başlıkları gönderilmezse YouTube API HTTP 403 hatası döndürür.
   - `LecturesScreen.kt` içindeki `httpGet` fonksiyonuna otomatik `X-Android-Package` ve imza SHA-1 (`X-Android-Cert`) başlıkları eklenecek; ayrıca olası kota/anahtar sorunlarında yedek RSS/önbellek koruması ve açıklayıcı hata mesajı bulunacak.

3. **Klasik Krem Widget Stili Kaldırılması (`Models.kt`, `PrayerWidgets.kt`, `AdhanScheduler.kt`, `WidgetsSetupScreen.kt`)**:
   - `KLASIK_KREM` ("Klasik Krem") stili ve `widget_bg_krem.xml` tamamen kaldırılacak.

4. **Kilit Ekranı Bildirimi — Alt Saatlerin Yukarı Alınması ve Kalın Yazı (`notif_ongoing_collapsed.xml`, `1001742306.jpg`)**:
   - Kilit ekranındaki sürekli bildirimde alt vakit saatlerinin (`06:28`, `07:59`, ...) alt kısmı taşma/yükseklik sınırı nedeniyle kesiliyor.
   - Dış dikey boşluk (`paddingVertical`) ve üst satırla olan boşluk azaltılarak 6 vakit satırı biraz **yukarı** alınacak; ayrıca alttaki hem vakit isimleri (`İmsak..Yatsı`) hem saatler (`android:textStyle="bold"`) **kalın** yapılacak.

5. **Kur'an ve Hadislerde Geçen Dualar (138 İçerik) — Eksik Erkek Sesleri (`res/raw/z_khd_*.mp3`)**:
   - `khd_1..khd_138` arasındaki tüm 138 dua için karar kılınan **erkek sesi** (`Orus`, cihaz TTS'i olmadan) ile Arapça (`_ar`) ve Türkçe (`_tr`) MP3 ses dosyaları üretilip `res/raw/` içine eklenecek (25 MB GitHub sınırını aşmayacak sıkıştırma ile).

6. **Meclisten Kalkarken Duası (`council_1`, `1001742317.jpg`)**:
   - `z_council_1_ar.mp3` ve `z_council_1_tr.mp3` dosyaları tek başına yeniden üretilerek *"Subhânekellâhumme ve bihamdik..."* duasının birebir kendi sesiyle çalması sağlanacak.

7. **Sesli Kalan Süre — Saat ve Dakika Söyleme (`VoiceCountdownAnnouncer.kt`, `res/raw/`)**:
   - Şu an `1 sa 57 dk` gibi durumlarda sadece *"Öğle namazına..."* deyip dakika söylemiyor.
   - TTS olmadan karar kılınan erkek sesiyle (`Orus`) `1..59`, `saat` ve `dakika kaldı` ses parçaları (`res/raw`) üretilerek her saat ve dakika değerinin eksiksiz sesli söylenmesi sağlanacak.

8. **Namaz Bildirimi Popup & "Kapat" ile Anında Susturma (`PrayerSilentPromptActivity.kt`, `AdhanAlarmReceiver.kt`)**:
   - Namaz vakti/hatırlatma bildirimi geldiğinde ekrana **"Uygulamayı Sustur"** popup penceresi açılacak; **"Kapat"** butonuna basıldığında da uygulamadaki tüm ses o an kesilecek.

9. **Açılış Ekranı (Splash) Alt Yazısı Kaldırılması (`MainActivity.kt`)**:
   - Açılışta logonun altında yazan **"Tevhid ve Sünnet İlimlerini Yayma Derneği"** yazısı silinecek.

10. **Bildirim Paneli (Yukarıdan Aşağı) Vakit Düzeni (`notif_ongoing_expanded.xml`, `notif_ongoing_collapsed.xml`)**:
    - Masaüstü açıkken bildirim panelini yukarıdan aşağı çekince de alt saatlerin kesilmemesi için hem `notif_ongoing_collapsed.xml` hem `notif_ongoing_expanded.xml` içindeki dikey boşluklar daraltılıp saatler yukarı alınacak.

11. **Varsayılan Ses Seçimi & Test Kontrolü (`Models.kt`, `AppPreferencesRepository.kt`, `MainViewModel.kt`)**:
    - İlk kurulumda varsayılan ses modu **`NotificationSoundMode.VOICE_COUNTDOWN` (Sesli Kalan Süre)** olacak.
    - Kurulumda veya Ayarlar'dan kullanıcı yine değiştirebilecek; **"Ezan / Uyarıyı Test Et"** fonksiyonu tüm modlarda eksiksiz doğrulanacak.

12. **Tuşlar ve Telefonu Ters Çevirme (Face-Down) ile Susturma (`AlertSilenceManager.kt`, `AdhanAlarmReceiver.kt`)**:
    - Ezan veya sesli bildirim çalarken **Ses Açma**, **Ses Kısma**, **Güç Tuşu** veya **telefonun ekranı aşağı çevrildiğinde** (`Sensor.TYPE_ACCELEROMETER` ile yüzüstü algılama) ses anında susturulacak.
    - Susturulduktan sonra **bir dahaki namaz vaktine az kalana (sıradaki hatırlatmaya) kadar** tekrar sesli uyarı verilmeyecek.

13. **Güncelleme Butonu Konumu — Yatay Gradient Şerit (`HomeScreen.kt`)**:
    - Sağ üstteki kırmızı güncelleme ikonu kaldırılacak.
    - Orta kısayol ızgarası ile alt navigasyon arasına, yalnızca güncelleme varken görünen, **yatay gradient** tasarımlı ve içinde güncelleme simgesi bulunan **"Güncelleme Geldi! | Hayırlı Olsun!"** butonu eklenecek.

14. **Kur'ân Yatay Okuma Görünümü (`QuranScreen.kt`, `MainActivity.kt`, `1001742334.jpg`)**:
    - Ekran yatay çevrildiğinde üst/alt çubuklar ve alt navigasyon menüsü sayfayı küçültüp dar bir şeride sıkıştırıyor.
    - Yatay modda alt navigasyon barı ve üst/alt çubuklar gizlenerek sayfa **tam genişlikte (`ContentScale.FillWidth`) ve dikey kaydırmalı** büyük, net bir görünümde açılacak (köşede küçük şeffaf Geri / Önceki / Sonraki / Dikey Dönüş kontrolüyle).
