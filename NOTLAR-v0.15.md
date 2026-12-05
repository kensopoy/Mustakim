# Müstakim — v0.15 İçin Alınan Notlar

1. **Namaz Sonrası Tesbihat — Mini Zikirmatik & Dairesel İlerleme Halkası (`ZikirScreen.kt`)**:
   - Önceki "butonları kaldır" fikri yerine **büyük, yuvarlak bir mini-zikirmatik tıklama butonu** yapılacak (ortada büyük yuvarlak buton, yanında/köşesinde `Sıfırla`).
   - Butona her tıklandığında etrafındaki **dairesel progress bar (çubuk/halka)** dolacak.
   - Aktif adım (ör. `Subhanallah` 33/33, `Elhamdulillah` 33/33, `Allahu Ekber` 33/33, `Tehlil` 1/1 — veya seçili `10-10-10` / `25-25-25-25` moduna göre) tamamlandığında halka **yeşil** olup bir sonraki zikre otomatik geçecek.
   - Tüm tesbihat adımları tamamlandığında ise kartın çerçevesi ve zemini **tamamen yeşil tonuna** (mevcut tamamlanmış kart yeşili) dönecek.

2. **Zikir / Tesbihat Okunuşlarında `ü` Harfinin Kaldırılması (`ZikirCatalog.kt`, `ExtraZikirCollections.kt`)**:
   - *"Sübhanallah"* → **"Subhanallah"**, *"Elhamdülillah"* → **"Elhamdulillah"** olacak şekilde zikir/tesbihat okunuşlarındaki benzer kelimelerde `ü` harfi kaldırılacak (`u` olarak yazılacak).

3. **Hafız Osman Hattı PDF Adresi Güncellemesi (`Models.kt`)**:
   - Hafız Osman Hattı PDF indirme adresi `https://webdosya.diyanet.gov.tr/kuran/kuranikerim/dosyalar/document/kuran.pdf` olarak değiştirilecek.

4. **Kur'an-ı Kerim Mushaf Sayfa Çevirme Yönü — Sağdan Sola (RTL) (`QuranScreen.kt`)**:
   - Arapça Mushaf düzenine uygun olarak sayfa çevirme yönü **sağdan sola (RTL)** yapılacak (`HorizontalPager` ve yatay kaydırma yönü).
   - Soldan sağa kaydırınca (veya sol kenardan çevirince) bir sonraki sayfaya ilerleyecek, sağdan sola kaydırınca önceki sayfaya dönecek; kitap gerçek Mushaf gibi sağdan sola doğru ilerleyip tamamlanacak.

5. **Zikir Kartlarındaki Sol Checkbox'ların Kaldırılması (`ZikirScreen.kt`)**:
   - `Subhanallah`, `Elhamdulillah`, `Allahu Ekber` ve diğer zikir kartlarının başlıklarının solundaki onay kutucukları (checkbox) tamamen kaldırılacak.

6. **Geniş Widget (`widget_wide`) Boyut & Doluluk İyileştirmesi (`widget_wide.xml`, `widget_wide_info.xml`, `PrayerWidgets.kt`)**:
   - Üstteki örnek widget gibi hücrenin üst-alt ve sağ-sol sınırlarını daha dolu kullanması için iç/dış boşluklar (`paddingHorizontal` 16dp→10dp, `paddingVertical` 7dp→4dp) azaltılacak, vakit saatleri ve başlıklar biraz daha dolgun/büyük gösterilecek.
   - Launcher'da *"Araç yüklenmiyor"* hatası vermeyecek güvenli sınırlar içinde `minHeight` (~80–84dp) ve `minResizeHeight`/`minResizeWidth` değerleri optimize edilecek (`targetCellWidth="4"`, `targetCellHeight="1"` korunarak).
