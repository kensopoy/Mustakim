# Müstakim — v0.06 İçin Alınan Notlar

- **Cuma Sünnetleri Kartı Vakit Penceresi (`HomeScreen.kt`):** Kart yalnızca takvim Cuması'na göre değil, **Perşembe Akşam ezanından Cuma Akşam ezanına kadar** görünecek ve Cuma akşamı kaybolacak şekilde düzeltilecek.
- **Kilit Ekranı Bildirimi Aktif Vakit Kutu Hizalaması (`notif_ongoing_collapsed.xml`, `1001742012.jpg`):** `Yatsı / 19:02` gibi aktif vakit kutusunun içindeki yazılar sağa veya alta kaymayacak; tüm sütunlar `gravity="center"` ve dengeli iç boşlukla kutunun tam ortasında (üstten, alttan, sağdan, soldan ortalı) duracak.

4. **Masaüstü Widget Üst Satır / Kenar Boşlukları (`widget_4x1.xml` / `PrayerWidgets.kt`)**:
   - Üstteki geri sayım yazısı (`İmsaka: 6 sa 38 dk`) yuvarlatılmış kenarlığa çok sola dayanmış durumda; üst satıra ve kenarlara yeterli yatay iç boşluk (`paddingStart`/`paddingEnd`) eklenerek yazı biraz sağa alınacak, ayrıca sağdaki konum ve alttaki aktif vakit kutusu (`Yatsı / 19:02`) da kenarlıkla çakışmayacak şekilde dengeli ortalanacak.

5. **Masaüstü Uygulama İkonu (`mipmap-anydpi-v26` / `ic_launcher`)**:
   - Masaüstündeki uygulama ikonu hâlâ eski ikon olarak görünüyor; `mipmap-anydpi-v26`, `drawable` ve tüm `mipmap-*` klasörlerindeki adaptive icon / foreground / round icon tanımları kontrol edilip yeni amblem ikonuyla tamamen değiştirilecek.

6. **Sohbetler Ekranı — Sekmeler, Son 10 Video, Rastgele Video ve Hata 152-4 Düzeltmesi (`LecturesScreen.kt`, `1001742016.jpg`)**:
   - **YouTube Oynatıcı `Hata kodu: 152 - 4` Düzeltmesi:** Ekran görüntüsünde görülen `Bu video kullanılamıyor (Hata kodu: 152 - 4)` hatası WebView Referer/embed yapılandırmasından kaynaklanıyor; WebView embed `Referer` / `origin` / `youtube.com` yükleme yöntemi düzeltilerek videoların uygulama içinde sorunsuz açılması sağlanacak.
   - **4 Anlık Buton / Sekme:** Üst kısımda **VİDEOLAR**, **SHORTS**, **OYNATMA LİSTESİ** ve **RASGELE VİDEO GÖSTER** butonları yer alacak.
   - **VİDEOLAR:** Kanalın (`@tevhidsunnet`) güncel son 10 videosunu anlık çekecek ve listeleyecek.
   - **SHORTS:** Kanalın (`@tevhidsunnet/shorts`) Shorts videolarını anlık çekecek.
   - **OYNATMA LİSTESİ:** Kanalın (`@tevhidsunnet/playlists`) oynatma listelerini anlık çekecek ve seçilen listenin videolarını gösterecek.
   - **RASGELE VİDEO GÖSTER:** Kanaldan anlık çekilen videolar arasından rastgele birini seçip doğrudan oynatıcıda açacak.

7. **Zikirler Ekranı — "Sadece seçtiklerim" Kaldırılması (`ZikirScreen.kt`)**:
   - Zikirler bölümü altındaki **"Sadece seçtiklerim"** seçeneği/butonu kaldırılacak.

8. **Mushaf "Göster" Bildirimi & Sayfa İçi Kaydırma (`MainActivity.kt`, `MainViewModel.kt`, `QuranScreen.kt`)**:
   - **Doğrudan İndirilen Mushafı Açma:** Mushaf indirildikten sonra gelen uyarıda **"Göster"** butonuna basıldığında yalnızca Kur'an sekmesini değil, **doğrudan indirilen Mushaf dosyasını / okuyucusunu** açacak.
   - **Sayfa İçi Çevirme (Parmakla Kaydırma):** Mushaf okuyucusunda ileri/geri butonları çalışıyor ancak parmakla sayfa çevirme çalışmıyor; dokunma/kaydırma hareketi (`pointerInput` / zoom çakışması) düzeltilerek sayfa içinde sağa/sola kaydırmayla sayfa çevirme sorunsuz çalışacak.

9. **Ana Sayfa Kısayol Kartları & Kur'ân-ı Kerîm Alt Kategorileri (`HomeScreen.kt`, `1001742027.jpg`)**:
   - Sol baştaki **"Kur'an"** kartının adı **"Kur'ân-ı Kerîm"** olacak.
   - **"Kur'ân-ı Kerîm"**e tıklayınca içinde başlıklarına uygun ikonlarla **3 kategori** yer alacak:
     1. **Kur'ân Oku** (Mushaf / Kur'an okuma ekranı)
     2. **Kur'ân Dinle** (Kârîler / sesli Kur'an ekranı)
     3. **Meal & Tefsîr** (Türkçe Meal & Tefsîr okuma bölümü)
   - `Diğer` bölümündeki **Kitaplık** ana sayfadaki kısayol ızgarasının **alt orta** konumuna (`Zikirmatik` | `Kitaplık` | `Dini Takvim`) taşınacak (böylece 6 kart 3+3 tam iki satır olacak).

10. **Vakitler (Aylık Namaz Vakitleri Çizelgesi) Responsive Düzen (`1001742028.jpg`)**:
    - Tablodaki `Akşam` ve `Yatsı` sütunları sağdan taşıyor; tüm sütunlar (`Gün`, `H/M`, `İmsak`, `Güneş`, `Öğle`, `İkindi`, `Akşam`, `Yatsı`) `weight` ve ekran genişliğine göre ölçeklenen yazı boyutuyla her ekrana sağdan ve soldan tam oturacak, taşma olmayacak.

11. **Eski İsmin Her Yerden Temizlenmesi ("Müstakim")**:
    - `README.md`, `strings.xml`, uygulama içi metinler, bildirim başlıkları, PDF çıktıları, widget metinleri ve APK dosya adı dahil tüm görünür yerlerde eski uygulama adı temizlenip **"Müstakim"** yapılacak (yalnızca `google-services.json` Firebase uyumu için teknik paket kimliği korunur).

12. **Namaz Vakitleri PDF Export — Alt Orta Filigran (Watermark)**:
    - Aylık namaz vakitleri çizelgesi PDF olarak dışa aktarılırken sayfanın **alt orta** kısmına şık bir tasarımla **"Müstakim Uygulamasından alınmıştır"** filigranı/imzası eklenecek.

13. **Zikirler Ekranı — "Zikir ve Dualar" Görünümü ve Arama Çubuğu (`ZikirScreen.kt`)**:
    - **"Zikir Kategorileri"** başlığı **"Zikir ve Dualar"** olarak değiştirilecek.
    - Tıklayınca aşağı doğru açılan akordeon yerine **doğrudan içine girilen (geri tuşlu) ayrı bir sayfa/ekran** olarak açılacak.
    - Arama çubuğu da bu **"Zikir ve Dualar"** ekranının içine taşınıp **en üstüne** yerleştirilecek.

14. **Kur'an Ekranı — Seri / Motive Et Kartının Kaldırılması (`QuranScreen.kt`, `1001742030.jpg`)**:
    - Kur'an ekranındaki **"Kur'an Serisi / Motive Et & Uyar / Okundu"** kartı kaldırılacak (motivasyon uyarısı Ayarlar -> Hatırlatıcılar üzerinden zaten yönetiliyor ve bildirim olarak gelecek).


15. **Diğer Bölümü Sadelestirilmesi (`MoreAndSettingsScreen.kt`)**:
    - Ana sayfada zaten yer aldığı için `Diğer` bölümünden şu öğeler kaldırılacak: **Kur'an-ı Kerim**, **Kur'an Dinle**, **Kıble Bulma**, **Kadınlar İçin**, **Dini Takvim** (ve ana sayfaya taşınan **Kitaplık**).
