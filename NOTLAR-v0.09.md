# Müstakim — v0.09 İçin Alınan Notlar

1. **Gecikmiş Alarm Koruması & Tam Zamanlı Kurulum (`AdhanAlarmReceiver.kt`, `AdhanScheduler.kt`)**:
   - Planlanan vaktinden 3-4 dakikadan fazla geciken alarmlarda ezan/ses çalmayacak, yalnızca sessiz bildirim gösterilecek.
   - Vakit alarmlarının Doze tarafından 10 dakika geciktirilmemesi için `setAlarmClock` / tam zamanlı alarm kurulumu güvence altına alınacak.

2. **Ses Tercihlerinin Sadeleştirilmesi (`Models.kt`, `AdhanNotificationsScreen.kt`, `OnboardingScreen.kt`, `AdhanAudioPlayer.kt`)**:
   - **Uzun Ezan**, **Seçmeli Zil Sesi**, **Özel MP3 / WAV** ve **Düz Uyarı Sesi** seçenekleri her yerden kaldırılıp işlevsiz bırakılacak.
   - Yalnızca **Kısa Ezan** (`1..6` makam) ve **Sesli Kalan Süre** seçenekleri kalacak.

3. **Sesli Kalan Süre — Dakika Formatı (`VoiceCountdownAnnouncer.kt`)**:
   - Örn: *"İkindi namazına 2 dakika kaldı"* şeklinde yalnızca saat/dakika söylenecek, saniye söylenmeyecek; TTS olmadan karar kılınan erkek sesi (`res/raw`) çalacak.

4. **Widget Yazı Büyütme Varsayılanı %90 (`Models.kt`, `AppPreferencesRepository.kt`, `WidgetConfigureActivity.kt`)**:
   - Yatay widget görünüm ve yazı ayarındaki **Yazı Büyütme** varsayılan değeri **`%90` (`0.90f`)** yapılacak.

5. **Kur'ân Dinle — İndirme Butonu & Sürüklenebilir Mini Oynatıcı (`QuranAudioTestScreen.kt`, `QuranAudioViewModel.kt`, `MainActivity.kt`)**:
   - Oynatıcıya sûre **İndir** butonu eklenecek.
   - Diğer sekmelere geçildiğinde oynatıcı **en üst sağ köşede** yarı genişlikte **mini oynatıcı** olarak kalacak ve ekranda **sürüklenebilecek**.

6. **Kur'an ve Hadislerde Geçen Dualar Düzenlemesi (`ZikirScreen.kt`, `ExtraZikirCollections.kt`)**:
   - **Yalnızca bu bölümde (`kuran_hadis_dualar`)**:
     - **Dinle / 3x Ezber Dinle / 3x** satırı kaldırılacak.
     - Başlıklardaki **checkbox** kutucukları kaldırılacak.
     - **Ezber Modu** butonu iptal edilecek.
   - Bu bölümdeki **tüm ayet ve hadis dualarına Arapça metinleri** eksiksiz eklenecek.

7. **Sohbetler — Siyah Oynatıcı Ekranı & Shorts Listesi (`LecturesScreen.kt`, `1001742630.jpg`)**:
   - **Siyah Oynatıcı Çözümü:** `YouTubePlayerView` içindeki boş/siyah ekran sorunu için `layoutParams = MATCH_PARENT`, `IFramePlayerOptions` (`origin("https://www.youtube.com")`, `rel(0)`), `key(v.videoId)` ile temiz yeniden bağlama ve hata/hazır dinleyicisi düzeltilecek.
   - **Shorts Anlık Çekimi (`UUSH...`):** İlk 50 videoda uzun dersler olduğu için Shorts boş kalıyordu; doğrudan kanalın resmi Shorts listesi (`UC...` -> `UUSH...`) `playlistItems.list` ile anlık çekilerek tüm dikey Shorts videoları anında listelenecek.
