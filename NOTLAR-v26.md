# Haydi Namaza! — v26 İçin Alınan Notlar

1. **Widget'lardaki Logoyu Kaldırma:**
   - Tüm widget tasarımlarından (`widget_compact.xml`, `widget_wide.xml` ve `WidgetsSetupScreen.kt` önizlemeleri) `logo_tevhid_sunnet` logosu kaldırılacak; böylece kalan süre ve vakit yazıları için daha fazla alan açılacak.

2. **Kurulum Ekranında "Seçili Sesi Dinle / Test Et" Yazısı ve Konumu:**
   - `OnboardingScreen.kt` 3. adım (*Ses Ayarları ve Dil Seçimi*) içinde buton metni `"Seçili Sesi Önizle / Test Et"` yerine **`"Seçili Sesi Dinle / Test Et"`** yapılacak.
   - Buton, **Bildirim Sesi Modu** listesindeki **`"Düz Uyarı Sesi"`** seçeneğinin **hemen altına** (Uygulama Dili bölümünün üstüne) taşınacak.

3. **Widget ve Bildirimlerde Sol/Sağ Kenar Hizalaması + Logo Kaldırma:**
   - `widget_wide.xml` ve `widget_compact.xml` içindeki logo tamamen kaldırılacak.
   - Hem `notif_ongoing_collapsed.xml` hem `widget_wide.xml` içinde en soldaki sütun (`İmsak / 06:27`) **sola yaslı (`gravity="start"`)**, en sağdaki sütun (`Yatsı / 19:03`) **sağa yaslı (`gravity="end"`)** olacak; böylece üstteki `Öğleye: ...` yazısının baş harfi ile `İmsak` ve sağdaki `Akyazı, Sakarya` ile `Yatsı` birbirini aşmadan milimetrik aynı hizada duracak.

4. **Vakitler Bölümünü "Aylık Namaz Vakitleri Çizelgesi" Stiline Dönüştürme (`1001740382.jpg`):**
   - `PrayerTimesScreen.kt` içeriği gönderilen görseldeki gibi **Aylık Namaz Vakitleri Çizelgesi** tablosuna geçirilecek:
     - Üstte başlık + seçili şehir.
     - Sütunlar: **`Gün`** | **`H/M`** (Hicri/Miladi) | **`İmsak`** | **`Güneş`** | **`Öğle`** | **`İkindi`** | **`Akşam`** | **`Yatsı`**.
     - Bugünün satırı belirgin renk ve kalın yazı ile vurgulanacak; 30 günlük imsakiye/çizelge temiz tablo halinde listelenecek.
     - En altta **`Paylaş`**, **`PDF`** (gerçek aylık PDF çizelge oluşturup kaydetme/paylaşma) ve **`Yazdır`** (Android `PrintManager` desteği) butonları yer alacak.

5. **Bildirim ve Widget Yazı Boyutlarının Büyütülmesi (`1001740561.jpg`):**
   - Genişletilmiş bildirimde (`notif_ongoing_expanded.xml`): Şehir/Hicri `13dp`, `ÖĞLEYE KALAN` `13dp`, kalan süre `26dp`, Miladi tarih `12dp`, vakit isimleri ve saatleri `14dp` olacak.
   - Daraltılmış bildirimde (`notif_ongoing_collapsed.xml`): Üst başlık `14.5dp`, şehir `12dp`, vakit isimleri `10.8dp`, vakit saatleri `12dp` olacak.
   - Geniş widget (`PrayerWidgets.kt`) temel yazı boyutları da alan uyumu korunarak büyütülecek.

6. **Yeni Widget & Bildirim Stili: Yarı Saydam Cam + Yeşil Vurgu (`1001740596.jpg`) & Material Kapsül (`1001740344.jpg`):**
   - Widget & Bildirim stillerine **`Yarı Saydam Cam + Yeşil Vurgu`** (`GLASS_GREEN_PILL`) stili eklenecek: Yarı saydam koyu cam zemin, üst solda kalan süre, üst sağda Hicri tarih + şehir, altta 6 sütun (aktif vakit parlak yeşil yuvarlak kutu içinde beyaz yazılı).
   - Ayrıca **`Açık Buzlu Cam (Material Kapsül)`** stilinde üstte Miladi + Hicri tarih, ortada kapsül içinde vakitler (aktif vakit renkli kapsül), altta şehir + kalan süre düzeni tam uygulanacak.

7. **Yatay Widget ve Bildirimde Aktif Vakit Zemini Vurgusu:**
   - Yatay widget (`widget_wide`) ve daraltılmış bildirimde (`notif_ongoing_collapsed`) içinde bulunulan vakit sütununa yalnızca yazı rengi değil, dikey widget'ta olduğu gibi **belirgin zemin kutusu/çerçevesi** (`widget_row_active` / stil uyumlu kapsül zemin) uygulanacak.
