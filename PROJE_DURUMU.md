# Müstakim — Proje Durumu ve Hafıza Özeti

Bu dosya, uzun bir aradan sonra veya yeni bir sohbette projeye kaldığı yerden birebir devam edilebilmesi için hazırlanmış kalıcı proje özetidir.

## 1. Temel Kimlik ve Teknik Bilgiler
- **Uygulama Adı:** Müstakim
- **Paket / Application ID:** `com.haydinamaza.app`
- **GitHub Deposu:** `kensopoy/Mustakim`
- **Teknoloji:** Android, Kotlin, Jetpack Compose (Material 3)
- **Mevcut Tamamlanan Sürüm:** `v0.24` (`versionCode = 24`, `versionName = "0.24"`)
- **Not Alma Kuralı:** Kullanıcı açıkça **"yap"** veya **"başla"** demeden yeni sürüm kod değişikliği/derleme yapılmaz

## 2. Görsel Tasarım ve Tema Kuralları
- **Ana Renk Paleti:** Koyu Lacivert (`#0B192E` / Navy) ve Sıcak Altın (`#E5B84B` / Gold); tamamlanan öğelerde Yeşil, okunmayan/sıfırlanan öğelerde Sarı vurgular.
- **Mushaf & Dijital Kur'ân-ı Kerîm:** Müstakim Lacivert & Altın temasına uyumlu (`themeMigratedToNavyV22`); yatay tam ekran Mushaf modunda sistem barları gizlenebilir.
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
