# Müstakim — v0.07 İçin Alınan Notlar

1. **Yatay Widget Yeniden Tasarımı (`widget_wide.xml`, `PrayerWidgets.kt`)**:
   - Onaylanan ön izlemedeki gibi üst satırdan **Hicri takvim kaldırılacak** (solda tam `İmsaka: X sa Y dk`, sağda `İlçe, İl`).
   - 6 vakit sütunu birbirine yaklaştırılıp aralarına **ince dikey ayırıcı çizgiler** eklenecek.
   - Sağ/sol kenar boşlukları artırılacak ve dikey yükseklik/font dengesi ayarlanarak alttaki saatlerin darlıktan kesilmesi tamamen giderilecek.

2. **Bildirim Stili Seçimi — Açılır Menü / ComboBox (`WidgetsSetupScreen.kt`)**:
   - Bildirim/widget stillerini seçmek için alt alta butonlar yerine **açılır ComboBox (Dropdown)** kullanılacak.

3. **5 Yeni Bildirim / Widget Stili Tasarımı (`Models.kt`, `PrayerWidgets.kt`, `AdhanScheduler.kt`, `drawable/`)**:
   - Mevcut 5 stile ek olarak **5 yeni farklı stil** tasarlanacak (toplam 10 stil ComboBox'ta seçilebilecek):
     - Örneğin: **Klasik Krem**, **Osmanlı Bordo**, **Derin Turkuaz**, **Gece Altın Çerçeve**, **Şeffaf Minimal Buz**.

4. **Dokunarak Zikret — "Serbest Zikret (İsimsiz / Sınırsız)" Kaldırılması (`ZikirScreen.kt`)**:
   - **Dokunarak Zikret** sekmesi altındaki **Hedef** seçici içinden **"Serbest Zikret (İsimsiz / Sınırsız)"** butonu kaldırılacak.

5. **Sohbetler — YouTube Data API v3 & `androidyoutubeplayer` Geçişi (`LecturesScreen.kt`, `app/build.gradle.kts`, `AndroidManifest.xml`)**:
   - **10 Video Sınırı Kaldırma & Sonsuz Kaydırma:** `videos.take(10)` ve 15 video ile sınırlı RSS yerine kanalın `uploads` oynatma listesi (`UC...` -> `UU...`) üzerinden `playlistItems.list` (`maxResults=50`) + `nextPageToken` ile aşağı kaydırdıkça tüm videolar yüklenecek.
   - **Shorts & Videolar Ayrımı:** `videos.list` (`part=contentDetails,snippet`) ile `contentDetails.duration` kontrol edilip `<= 60 sn` olanlar **Shorts** sekmesine, diğerleri **Videolar** sekmesine ayrılacak.
   - **Oynatma Listesi:** `playlists.list` ile kanalın tüm oynatma listeleri getirilecek, birine tıklanınca `playlistItems.list` ile içindeki videolar listelenecek.
   - **Uygulama İçi Oynatıcı (`Hata 152-4` Çözümü):** `com.pierfrancescosoffritti.androidyoutubeplayer:core:12.1.1` ile uygulama içi oynatma, tam ekran, ekran döndürme ve geri tuşu desteği sağlanacak.
   - **Güvenlik & Önbellek:** API anahtarı `local.properties` (`YOUTUBE_API_KEY`) -> `BuildConfig.YOUTUBE_API_KEY` üzerinden okunacak (GitHub Actions için `secrets.YOUTUBE_API_KEY` desteğiyle); sonuçlar önbelleğe alınıp çevrimdışı durumda önbellekten gösterilecek. Mevcut arama, yenile ve **Rasgele Video Göster** (tüm videolar üzerinden) korunacak.

8. **Diğer Sekmesi — Ayarlar ve Görüş Bildir İkon/Tema Rengi (`MoreAndSettingsScreen.kt`)**:
   - `Ayarlar` ve `Yardım & Görüş Bildir` butonlarının ikon ve çerçeve renkleri koyu mavi yerine temaya uyumlu **altın sarısı (`c.gold`)** yapılacak.

9. **Uygulama İçi Sol Üst Köşe Logosu (`HomeScreen.kt`, `drawable/logo_tevhid_sunnet.png`)**:
   - Ana sayfanın sol üst köşesindeki (ve varsa açılış/hakkında ekranındaki) eski yuvarlak logo yerine **yeni Müstakim amblemi** konulacak.

10. **Kadınlar İçin Bölümü — 20 Kategori, Her Kategoride En Az 30 İçerik (`WomenSectionScreen.kt`, `WomenCatalog.kt`)**:
    - Selef-i Sâlihîn menheci üzere Tevhid, Akaid, Aile İlişkileri, Çocuk Terbiyesi, Evlilik, İbadet, Tesettür/Hayâ, İlim, Ahlâk ve Sabır gibi **20 kategori** oluşturulacak.
    - Her kategoride **en az 30 adet** (toplam 600+) ayet, sahih hadis, kısa tefsir/şerh ve **Şeyh İbn Bâz, Şeyh Fevzân, Şeyh Elbânî, Şeyh Mukbil, Şeyh İbn Useymîn** gibi âlimlerin fetva, nasihat ve yönlendirmeleri akıcı, özenli bir Türkçe üslupla yer alacak (kategori listesi + arama + okuma ekranı ile).

11. **Uygulama İçi Sessiz Mod & Kısa Ezan İndeksi & Ses Şiddeti Düzeltmeleri (`AdhanAlarmReceiver.kt`, `AdhanAudioPlayer.kt`, `VoiceCountdownAnnouncer.kt`)**:
    - Uygulama içinden **Sessize** (`SILENT_ALL` / `VIBRATE_ONLY`) alındığında hiçbir şekilde kısa ezan veya sesli uyarı çalmayacak.
    - **Kısa Ezan 4** seçildiğinde 1 numara değil, **gerçekten seçilen 4. ezan (`adan4`)** çalacak (`selectedAdhanIndex` akışı ve Intent ekstra eşleşmesi düzeltilecek).
    - **Ses Şiddeti** düşük seçildiğinde `MediaPlayer.setVolume(vol, vol)` tüm ses oynatıcılara (ezan, zikir, fazilet, vakit uyarısı) doğru uygulanacak.

12. **Ezan/Uyarı Çalarken "Uygulamayı Sustur" Popup Penceresi & Donanım Tuşuyla Susturma (`AlertSilenceManager.kt`, `PrayerSilentPromptActivity.kt`, `MainActivity.kt`)**:
    - Ezan veya sesli uyarı başladığında ekranda mutlaka **"Uygulamayı Sustur"** popup penceresi açılacak.
    - Güç tuşu veya ses açma/kısma tuşuna basıldığında o an çalan ezan/uyarı kesin olarak susacak.

13. **Sesli Vakit Bildirimleri — TTS Kaldırılması, Erkek Sesi ve "Güneşin Doğmasına" Düzeltmesi (`VoiceCountdownAnnouncer.kt`)**:
    - `VoiceCountdownAnnouncer` içindeki **TTS tamamen kaldırılacak**; vakit yaklaştığında ve kalan süre söylenirken yalnızca önceden karar kılınan **erkek sesi (`res/raw` ses dosyaları)** konuşacak (ör. *"Öğle namazının çıkmasına 15 dk kaldı"*).
    - *"Güneş namazına 1 saat kaldı"* yerine **"Güneşin doğmasına ... kaldı"** ifadesi kullanılacak.

14. **Tüm Buton ve Başlıkların İşlev Kontrolü**:
    - Ayarlar ve tüm ekranlardaki başlıklar ile butonların gerçekten belirtilen işlevi eksiksiz yerine getirdiği tek tek doğrulanacak.

15. **Kur'ân Oku Ekranı Sadeleştirme & Yatay Ekran Döndürme (`QuranScreen.kt`)**:
    - **Kur'ân Oku** bölümünde **Mushaf & Meal Seçenekleri** altındaki (`Sûreler / Cüzler / Yer İmleri`) kısım kaldırılacak, yalnızca Kur'ân okuma / Mushaf alanı kalacak.
    - Kur'ân okuma ekranının üst çubuğuna **Ekran Döndürme (Yatay / Dikey)** butonu eklenecek ve telefon yatay çevrildiğinde de Kur'ân yatay olarak rahatça okunabilecek.

16. **Görünür Sekmeler — Dini Takvim ve Kıble (`Models.kt`, `MoreAndSettingsScreen.kt`)**:
    - Ayarlar altındaki **Görünür Sekmeler** listesinde **Dini Takvim** ve **Kıble** seçeneklerinin eksiksiz görünmesi ve açılıp kapatılabilmesi sağlanacak.

17. **Zikirler Ana Ekranı — Namaz Sonrası Tesbihat ve Kur'an/Hadis Duaları (`ZikirScreen.kt`)**:
    - **"Zikir ve Dualar"** içindeki **Namaz Sonrası Tesbihat** ile **Kur'an ve Hadislerde Geçen Dualar** kategorileri doğrudan **Zikirler** ana bölümünün içine taşınacak (ve `Zikir ve Dualar` listesinden çıkarılacak).

18. **Zikir ve Dualar — Sabah/Akşam Birleştirme, 2 Grup (Zikirler / Dualar) ve Arama Kaldırma (`ZikirCatalog.kt`, `ExtraZikirCollections.kt`, `ZikirScreen.kt`)**:
    - 2 ayrı **Sabah Zikirleri** kategorisi tek **Sabah Zikirleri** altında; 2 ayrı **Akşam Zikirleri** kategorisi tek **Akşam Zikirleri** altında birleştirilecek (cem edilecek).
    - **Zikir ve Dualar** içine girildiğinde içerikler **Zikirler** (zikir başlıklı kategoriler) ve **Dualar** (dua başlıklı kategoriler) olmak üzere 2 ana kategori altında gruplanacak.
    - **Zikir ve Dualar** içindeki arama çubuğu kaldırılacak.

19. **Zikir ve Dualar — Eksik Erkek Ses Dosyalarının Tamamlanması (`ZikirAudioPlayer.kt`, `res/raw/`)**:
    - Yapılan kontrolde 169 zikir/dua öğesinden 162'sinde (`elbise giyme duası` dahil) `z_<id>_ar / _la / _tr` ses dosyasının eksik olduğu tespit edildi.
    - Tüm eksik zikir ve dualar için karar kılınan **erkek sesiyle** eksiksiz ses dosyaları (`res/raw/`, 25 MB GitHub sınırını aşmayacak sıkıştırılmış MP3 boyutunda) üretilip eklenecek.
