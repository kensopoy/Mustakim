# Haydi Namaza! — v25 İçin Alınan Notlar

1. **Firebase Olmadan Arka Plan Güncelleme Bildirimi & Direkt İndirme:**
   - Uygulama arka planda periyodik olarak (ör. 6 saatte bir `AlarmManager` + `UpdateCheckReceiver` ile, Firebase'e ihtiyaç duymadan) GitHub'daki `version.json` dosyasını kontrol edecek.
   - Yeni sürüm (`versionCode` daha büyük) varsa ve kullanıcıya o sürüm için daha önce bildirim gösterilmediyse, telefonun üstünden **"Yeni Güncelleme Geldi! Hayırlı Olsun!"** başlığıyla yüksek öncelikli bildirim düşecek.
   - Kullanıcı bildirime dokunduğunda doğrudan `HaydiNamaza.apk` indirmesini başlatacak.

2. **Kilit Ekranı ve Bildirim Paneli Sürekli Vakit Tasarımının Yenilenmesi (3 Seçilebilir Stil):**
   - Mevcut düz metin bildirimindeki başlık kesilmesi (`Sabah Nama..`) ve satır kayması/nokta taşması (`• İkn...`) düzeltilecek.
   - `RemoteViews` tabanlı, tüm Android sürümleri ve arayüzlerle (Xiaomi HyperOS/MIUI, Samsung OneUI, Oppo/Realme, Huawei, Pixel) tam uyumlu **3 farklı seçilebilir sürekli bildirim tasarımı** eklenecek (Bildirimler & Widget ekranından seçilebilecek):
     1. **Klasik 6 Sütun Tablo:** Üstte şehir, sıradaki vakit ve dakika bazlı kalan süre; altta 6 vakit yan yana düzenli sütunlarda (aktif/sıradaki vakit altın vurgulu).
     2. **Modern 2x3 Izgara Kart:** Üstte şehir ve büyük kalan süre göstergesi; altta taşma yapmayan 2 satır x 3 sütun düzenli vakit kartları.
     3. **Minimal Yüksek Kontrast Şerit:** Tek bakışta okunaklı sade ve net vakit satırı düzeni.

   - **Referans Görsel (`1001739564.jpg`) Detayı:** Üst satırda `Akşama: 1 sa 13 dk` (dakika bazlı net başlık), hemen altında **İmsak / Güneş / Öğle / İkindi / Akşam / Yatsı** isimleri üstte, saatleri altta **6 düzenli sütun** halinde ve içinde bulunulan vakit belirgin **kırmızı veya altın renk vurgulu** olacak.

3. **Kurulumda Kilit Ekranında Gösterme İzni Adımı:**
   - Kurulum Sihirbazı'ndaki izinler bölümüne **Kilit Ekranında Gösterme İzni** seçeneği eklenecek.
   - Kullanıcı butona bastığında doğrudan cihazın uygulama bildirim / kilit ekranı izin ekranına yönlendirilecek (Xiaomi/HyperOS/MIUI cihazlarda ilgili izin ekranı, diğer telefonlarda sistem bildirim ayarları açılarak kilit ekranı görünürlüğü kolayca aktif edilebilecek).

4. **Kitaplık Metinlerindeki Gereksiz Satır Kesilmelerinin Düzeltilmesi:**
   - Mevcut kitap (`BookCatalog.kt`) ve ileride eklenecek tüm kitap metinlerinde PDF'den kaynaklı cümle ortası boşluk/alt satıra geçme (`"Allah'tan \n\n başka..."` gibi) sorunları temizlenecek.
   - Paragraf bütünlüğü korunarak cümlelerin ekran genişliğine göre akıcı ve doğal biçimde akması sağlanacak.

5. **Zikirler Bölümünün En Üstüne "Sabah-Akşam Zikirleri (Taybe / Guraba)" Ekleme:**
   - Eklenen `sabahakşam-taybe-.pdf` (48 sayfa) içeriği temiz paragraf akışıyla (gereksiz satır kesilmeleri olmadan), Arapça metinleri, Türkçe anlamları, okunma sayıları ve hadis kaynaklarıyla **Zikirler bölümünün en üstüne** eklenecek.

6. **Zikirler Bölümünün En Üstüne "Kur'an ve Hadislerde Geçen Dualar" Ekleme:**
   - Eklenen `KURAN VE HADİSLERDE GEÇEN DUALAR.pdf` (65 sayfa) içeriği (Kur'an'da Geçen Dualar, Peygamber Duaları, Hadislerde Geçen Dualar ve Peygamberimizin Sık Sık Okuduğu Dualar) temiz paragraf akışıyla, başlıkları, okunuşları, anlamları ve hadis/sure kaynaklarıyla **Zikirler bölümünün en üstüne** (Sabah-Akşam Zikirleri ile birlikte) eklenecek.

7. **Cuma Günü Sünnetleri Kartı, Cuma Bildirimi ve Yanıp Sönme Vurgusu:**
   - Ana Sayfa'daki Cuma kartı başlığı `"Hayırlı Cumalar • Cuma Günü Sünnetleri"` yerine büyük harflerle **`"CUMA GÜNÜ SÜNNETLERİ"`** ve zemini belirgin vurgulu olacak.
   - Cuma günleri yukarıdan **Cuma Günü Sünnetleri** bildirimi gönderilecek.
   - Kullanıcı bu bildirime tıkladığında Ana Sayfa açılacak ve Cuma Günü Sünnetleri kartı birkaç kez **yanıp sönecek**, sonra durup bir daha yanıp sönmeyecek.

8. **Ana Sayfa Düzen Değişiklikleri:**
   - Ana Sayfa'nın en üst kısmındaki (şehir ile geri sayım kartı arasındaki) **Zikirmatik** kısa erişim kartı kaldırılacak.
   - **CUMA GÜNÜ SÜNNETLERİ** bölümü **Günün Namaz Vakitleri** kartının **hemen altına** taşınacak.
   - Alttaki 4'lü kısayol sırası şu şekilde güncellenecek: **`Kıble`** | **`Kadınlar İçin`** | **`Zikirmatik`** | **`Dini Takvim`** *(Zikirler yerine Kadınlar İçin, Kitaplık yerine Zikirmatik gelecek; bölüm ayarlarına göre filtrelenmeye devam edecek).*

9. **Widget Otomatik Boyut / Alan Uyumu (Manuel Boyutlandırma Gerektirmeden):**
   - Ekran görüntüsündeki (`1001740297.jpg`) 4x1 alanda alt satırın kesilmesi (`dakika kaldı` ve alt vakit çubuğunun taşması) düzeltilecek.
   - Tüm widget'lar (İkon, Geniş Yatay, Dikey Liste) yerleştirildiği hücrenin hem **genişliğine (`MIN_WIDTH`)** hem **yüksekliğine (`MIN_HEIGHT`)** göre otomatik ölçeklenecek:
     - 4x1 gibi dar yüksekliklerde (`minH < 95dp`) daha kompakt boşluk, uygun logo/yazı boyutu ve tek satır sığan net metin (`Öğle • 4 sa 43 dk`) ile alttaki vakit çubuğu kesilmeden sığacak.
     - 4x2 ve daha büyük alanlarda ise geniş görünüm otomatik uygulanacak.

10. **Ayarlar & Sekmeler Ekranında Taşma/Kayma Düzeltmesi (Ekran Genişliğine Tam Uyum):**
    - Ayarlar ekranındaki tema seçimi satırı (4 öğenin tek satıra sıkışıp kayması yerine **2x2 düzenli ızgara**), sağdaki uzun değer metinleri (`widthIn` + `Ellipsis`), `Switch` yanındaki metin boşlukları ve alt/iç sekme başlıkları (`maxLines = 1`, esnek yükseklik ve ekran genişliğine uyumlu düzen) baştan sona düzeltilecek.
    - Farklı ekran boyutları, DPI ve sistem font ölçeklerinde kayma veya taşma olmayacak.

11. **Ana Tema Rengi (4x4 Renk Paleti) Seçimi — Kurulum & Ayarlar:**
    - Ekran görüntüsündeki (`1001740301.jpg`) gibi **4x4 (16 renk kutusu)** formatında **Ana Tema Rengi** seçici eklenecek (varsayılan Altın/Sarı dahil 16 uyumlu renk).
    - Seçili kutu üzerinde onay işareti (`✓`) ve altında **"Seçilen Tema Rengi — Bu renk uygulamanın ana temasında kullanılacak"** önizleme kutusu yer alacak.
    - Hem **Kurulum Ekranı** hem **Ayarlar > Görünüm ve Tema Seçimi** bölümüne eklenecek ve seçilen renk uygulamanın ana vurgu rengi olarak kullanılacak.

12. **Sistem Font Büyüklüğünden (Punto) Bağımsız Bildirim & Widget Ölçeklemesi:**
    - Telefonun sistem yazı boyutu (punto) büyütüldüğünde bildirimlerin ve widget'ların bozulup dağılmaması için özel bildirim (`RemoteViews`) ve widget metinlerinde `sp` yerine sabit **`dp` (`COMPLEX_UNIT_DIP`)** birimi ve `maxLines = 1` kullanılacak.
    - Böylece telefonun sistem puntosu ne kadar büyük olursa olsun kilit ekranı bildirimi ve widget'lar her zaman kendi alanına tam oturacak ve dağılmayacak.

13. **Geniş Widget'tan Sağdaki Beyaz Saat Bölümünü Kaldırma:**
    - `widget_wide.xml`, `PrayerWidgets.kt` ve `WidgetsSetupScreen.kt` önizlemesindeki sağ tarafta duran büyük beyaz saat (`12:59` / `widget_wide_next_time`) tamamen kaldırılacak; böylece kalan süre yazısı tüm genişliği kullanıp rahatça sığacak.

14. **Diğer ve Ayarlar Ekranlarını 2 Sütunlu Kart Izgarası Stiline Dönüştürme:**
    - Ekran görüntüsündeki (`1001740331.jpg`) gibi **Diğer** ve **Ayarlar** bölümleri ortalanmış yuvarlak ikonlu, ferah **2 sütunlu kart ızgarası** (`chunked(2)`) tasarımına geçirilecek (mevcut koyu lacivert/altın ve seçilen tema renkleriyle uyumlu).
    - Bu sayede tüm butonlar ekrana tam sığacak ve kayma/taşma sorunu tamamen ortadan kalkacak.

15. **Seçilebilir Widget Stilleri ve Görselleri (Material / Açık Buzlu Cam Stili Dahil):**
    - Widget özelleştirme ekranına (`WidgetsSetupScreen` ve widget ekleme ayar ekranı) birden fazla seçilebilir görsel stil eklenecek:
      1. **Koyu Lacivert + Altın (Klasik)**
      2. **Açık Buzlu Cam (Material Pill — `1001740344.jpg` referansı):** Üstte Miladi + Hicri tarih, ortada yuvarlak kapsül içinde vakitler (aktif vakit renkli kapsül vurgulu), altta şehir ve kalan süre.
      3. **Zümrüt Yeşil + Krem**
      4. **Tam Siyah (AMOLED)**
    - Tüm stillerde opaklık ayarı ve `dp` tabanlı punto uyumu çalışacak.

   - **Bildirim Daraltılmış (Collapsed) Görünüm (`1001740347.jpg`):** Bildirim çekmecesi ve kilit ekranında açılmadan önceki hali (`setCustomContentView`): Üstte `Öğleye: 4 sa 16 dk`, altında `İmsak / Güneş / Öğle / İkindi / Akşam / Yatsı` 6 sütun halinde ve içinde bulunulan vakit vurgulu.
   - **Bildirim Genişletilmiş (Expanded) Görünüm (`1001740348.jpg`):** Bildirim üzerine dokunulup/genişletildikten sonraki hali (`setCustomBigContentView`): Üst solda şehir (`Akyazı`), üst sağda Hicri tarih (`25 Cemaziyelahir 1448`), ortada büyük kalan süre (`ÖĞLEYE KALAN / 4 sa 16 dk / 4 Aralık 2026`), altta ise **2 sütun x 3 satır** düzenli vakit listesi (aktif vakit kırmızı/altın vurgulu).

16. **Bildirim ve Widget'larda Kısaltmasız Tam Vakit İsimleri + Altında Saati:**
    - `İms`, `Güş`, `Öğl`, `İkn`, `Akş`, `Yat` gibi kısaltmalar tamamen kaldırılacak.
    - Hem kilit ekranı sürekli bildiriminde hem tüm widget'larda vakit isimleri tam olarak (**`İmsak`**, **`Güneş`**, **`Öğle`**, **`İkindi`**, **`Akşam`**, **`Yatsı`**) üstte, saatleri ise hemen altında (`06:27` vb.) gösterilecek.

17. **Widget ve Sürekli Bildirim İçin Ortak Stil Seçimi (Kurulum & Ayarlar):**
    - Kurulum ekranında ve Ayarlar'da tek bir **Widget & Kilit Ekranı Bildirim Stili** seçim ekranı olacak.
    - Seçilen stil (Koyu Lacivert+Altın, Açık Buzlu Cam/Material, Zümrüt Yeşil, Tam Siyah AMOLED) **hem ana ekran/kilit ekranı widget'larına hem de bildirim çekmecesindeki sürekli vakit bildirimine aynı anda ve aynı tarzda** uygulanacak.
