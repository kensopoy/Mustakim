# Mustakim — Proje Durumu ve Hafıza Özeti

Bu dosya, uzun bir aradan sonra veya yeni bir sohbette projeye kaldığı yerden birebir devam edilebilmesi için hazırlanmış kalıcı proje özetidir.

## 1. Temel Kimlik ve Teknik Bilgiler
- **Uygulama Adı:** Mustakim
- **Paket / Application ID:** `com.haydinamaza.app`
- **GitHub Deposu:** `kensopoy/Mustakim`
- **Teknoloji:** Android, Kotlin, Jetpack Compose (Material 3)
- **Mevcut Tamamlanan Sürüm:** `v0.24` (`versionCode = 24`, `versionName = "0.24"`)
- **Not Alma Kuralı:** Kullanıcı açıkça **"yap"** veya **"başla"** demeden yeni sürüm kod değişikliği/derleme yapılmaz

## 2. Görsel Tasarım ve Tema Kuralları
- **Ana Renk Paleti:** Koyu Lacivert (`#0B192E` / Navy) ve Sıcak Altın (`#E5B84B` / Gold); tamamlanan öğelerde Yeşil, okunmayan/sıfırlanan öğelerde Sarı vurgular.
- **Mushaf & Dijital Kur'ân-ı Kerîm:** Mustakim Lacivert & Altın temasına uyumlu (`themeMigratedToNavyV22`); yatay tam ekran Mushaf modunda sistem barları gizlenebilir.
- **Zikirmatik Tam Ekran Stilleri:** 5 İslâmî stil (*Tesbîh-i Kebîr* dahil).
- **Sesli Kalan Süre:** Kesinlikle TTS kullanılmaz; `Orus` sesli `res/raw/*.mp3` kayıtları kullanılır.

## 3. Kullanıcı Çalışma Kuralları
- **Dil:** Her zaman Türkçe yanıt verilir.
- **Not Alma Modu:** Kullanıcı açıkça **"yap"** veya **"başla"** demedikçe Kotlin dosyalarında değişiklik yapılmaz ve yeni sürüm derlenmez/paketlenmez; yalnızca not dosyasına eklenir.
- **GitHub & APK Yayınlama:**
  - `.github/workflows/build-apk.yml` her `main` push'unda `Mustakim.apk` dosyasını otomatik Release olarak yayınlar.
  - Teslim edilen `.zip` arşivi **25 MB** altında tutulur; `local.properties` ve geçici çalışma notları (`NOTLAR-*.md`) hariç tutulur, `PROJE_DURUMU.md` dahil edilir.

## 4. Öne Çıkan Sürüm Geçmişi (Özet)
- **v0.20:** 171 `ZikirItem` metin/transliteration düzeltmeleri, güncelleme banner'ı kapatma/hatırlatma, Türkçe sadeleştirme, Onboarding 1–5 adım etiketleri.
- **v0.21:** `VoiceCountdownAnnouncer.kt` (`Orus` MP3'leri, sıfır TTS), `HisnulMuslimSection.kt` (`hisnul_muslim.json`, 328 dua), 60 günlük zikir fazileti (30 Ayet + 30 Hadis), zikir sayacı ilerleme halkası.
- **v0.22:** `FullscreenZikirmatikOverlay.kt`, `WorldCities.kt` (100+ dünya şehri & `timeZoneId`), `QuranPro` lacivert-altın uyumu, gerçek widget önizleme PNG'leri, otomatik GitHub Release.
- **v0.23:** Sabah ve Akşam Zikirleri (`sabah_zikirleri.json` / `aksam_zikirleri.json`, kalıcı Yeşil ↔ Sarı durumu), Zikir Faziletleri tam sayfa + filtre, Dokunarak Zikret büyük alt buton, ikon-only kompakt alt bar, kenarsız yatay Mushaf, Aşure Günü kaldırma & yaklaşan dini gün Toast bildirimi (1–5 gün önce, Hicri + Miladi).
- **v0.24 (Bekleyen Notlar — `NOTLAR-v0.24.md`):** Mushaf sağ/sol eşit kenar boşluğu, Zikirmatik Arşiv sadeleştirmesi, Kur'an Ayarlar geri dönüş & kesilmeme, Meal/Tefsîr ve Kur'an Oku sadeleştirmeleri, Kur'an & Sabah/Akşam alt bar isimleri, 2 bağımsız otomatik gizlenen yüzen buton (`↑` ve `↻`) + kaldığı satır hafızası, Namaz Sonrası Tesbihat üst alan/kaynak temizliği + geniş alt buton + 3 gün ayet/hadis tekrar engeli, Dokunarak Zikret kaldırma, Zikirmatik yatay kare alt buton & tam ekran palet ikonu, *Şirk Nedir Müşrik Kimdir?* PDF kitabı, Tevhid zikri kaldırma, tüm widget'larda hafif radius + büyük orantılı yazı, Onboarding 4. adım düzenlemesi & 2 önizleme görseli, Ezber Modu kaldırmaları, Zikrin Faziletleri Dinle butonları kaldırma & tüm zikir ayetleri, Sesli kalan süre tam cümle düzeltmesi, uygulama ikonu kısayolları (Dikey/Yatay widget) ve logo büyütme.

## v0.25 Güncellemeleri (`versionCode = 25`, `versionName = "0.25"`)
- **Uygulama Adı (`Mustakim`)**: Tüm XML, manifest, bildirim, karşılama, ayarlar, paylaşım, Kur'an PDF/ayar metinlerinde `Müstakim` → `Mustakim` olarak güncellendi.
- **Dijital Kur'ân ve Meal (Gelişmiş) (`Routes.QURAN_PRO`)**: En alttaki `FixedBottomNavBar` yalnızca ikon (`iconsOnly = true`) yapıldı; üstündeki orta navigasyon (*Ana Sayfa, Sureler, Yer İmleri, Ayarlar*) `52.dp` kompakt satırla ikon + yazı korunarak alt bara sıfır yaslandı.
- **Mushaf Modu Sesli Takip & Ayet Vurgusu (`QuranProScreen.kt`)**: Oynatıcı aktif ayetin bulunduğu Mushaf sayfasına otomatik kaydırır ve okunan ayeti doğrudan Mushaf metni içinde vurgular.
- **Kitaplar Dahili PDF Okuyucu (`LibraryScreen.kt`)**: PDF bağlantılı kitaplar (*Şirk Nedir Müşrik Kimdir?*) harici tarayıcı yerine uygulama içine önbelleğe indirilip dahili `PdfRenderer` okuyucusunda yakınlaştırma desteğiyle açılır.
- **Sabah/Akşam Zikirleri & Dualar (`ZikirScreen.kt` & `AppPreferencesRepository.kt`)**: Yüzen butonlar 1 saniyede gizlenir, varsayılan opaklık `%65`, yenileme (`↻`) çubuğu yukarı kaydırılıp `40x32dp` yapıldı; `kuran_hadis_dualar` içindeki "Okudum" yeşil durumu gün değişiminde sıfırlanmaz, kullanıcı `↻` ile sıfırlayana kadar kalıcıdır.
- **Kur'an ve Hadislerde Geçen Dualar Ayet/Meal Düzeltmeleri (`ExtraZikirCollections.kt`)**: `khd_1`, `khd_7`, `khd_8`, `khd_15`, `khd_30`, `khd_35`, `khd_43`, `khd_44`, `khd_46`, `khd_49`, `khd_71` eksik Arapça/okunuşları tamamlandı ve `turkce_meal_entegre.sqlite` ile birebir güncellendi.
- **Sohbetler ve İlmî Dersler (`LecturesScreen.kt`)**: Yalnızca Shorts videoları için tam ekran `SCREEN_ORIENTATION_PORTRAIT` kilitlendi ve `fullscreenView` overlay'e alınarak `YouTubePlayerView` yok edilmesinden kaynaklı beyaz ekran/donma giderildi.
- **Kilit Ekranı Daraltılmış Bildirim (`notif_ongoing_collapsed.xml` & `AdhanScheduler.kt`)**: Üst Hicri tarih/konum satırı kaldırıldı, yalnızca 6 namaz vakti ve saatleri büyük fontlarla (`12dp`/`14.5dp`) daraltılmış alanı dolduracak şekilde büyütüldü.
- **Ezan/Zikir Bildirimi & Donanım Tuşlarıyla Susturma (`AdhanAlarmReceiver.kt`, `PeriodicVoiceZikirReceiver.kt`, `AlertSilenceManager.kt`, `MainActivity.kt`)**: Çalma anındaki "Sustur" butonlu bildirim kaldırıldı; `VOLUME_UP`, `VOLUME_DOWN`, `POWER` (`ACTION_SCREEN_OFF`/`ACTION_SCREEN_ON`) ve `dispatchKeyEvent` ile anında susturma güçlendirildi.
- **Sesli Kalan Süre (`VoiceCountdownAnnouncer.kt`)**: `59` dakika ve altında yalnızca dakika, `60` dakika ve üzeri saat+dakika söylenir (yalnızca `Orus` `res/raw` MP3'leri, sıfır TTS).
