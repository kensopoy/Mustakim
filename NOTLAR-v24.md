# Haydi Namaza! — v24 İçin Alınan Notlar

1. **"Tüm Uygulamaların Üzerinde Göster" İzni İçin Bilgilendirme Popup'ı:**
   - Kullanıcı **"Tüm Uygulamaların Üzerinde Göster"** (`ACTION_MANAGE_OVERLAY_PERMISSION`) butonuna tıkladığında, sistem ayarlarına geçmeden önce küçük bir `AlertDialog` popup'ı gösterilecek.
   - Popup içeriğinde uygulama adı dinamik olarak `stringResource(R.string.app_name)` üzerinden alınarak: **"Açılan listeden sadece [Uygulama Adı] seçmeniz yeterlidir."** yazacak ve altında küçük bir kapatma / ayara git butonu bulunacak.
   - Uygulama adı ileride değiştiğinde metin otomatik olarak güncellenecek.

2. **İlk Kurulumda Ses Önizleme (Dinleme / Test) Seçeneği:**
   - İlk kurulum ekranındaki **Ses Ayarları ve Dil Seçimi** adımının altına, kullanıcının seçtiği uyarı/zil sesini ve ses seviyesini kurulum sırasında hemen dinleyebilmesi için **"Sesi Önizle / Test Et"** (ve durdurma) seçeneği eklenecek.

3. **Zikir Yedekleme ve Geri Yükleme Sisteminin Tamamen Kaldırılması:**
   - Kurulum, Zikirler ve Zikirmatik ekranlarındaki zikir yedekleme ve geri yükleme bölümleri (`.txt` yedek al / geri yükle dahil) tamamen silinecek.
   - **Korunacak:** Genel zikir raporu, tarih ve gün bazlı zikir arşivi ile toplam istatistikler olduğu gibi korunacak.

4. **Kitaplık Okuyucu Font Boyutu Seçimi:**
   - Kitaplık bölümündeki metin okuyucuya yazı boyutunu büyütme/küçültme veya açılır listeden (combobox: örn. `14sp / 16sp / 18sp / 20sp / 22sp`) seçme özelliği eklenecek ve tercih kaydedilecek.

5. **Kitaplık — Kaldığım Yerden Devam Et:**
   - Kullanıcı kitabı okurken en son hangi sayfada (ör. 15. sayfa) kaldıysa otomatik kaydedilecek.
   - Kitaba tekrar girildiğinde **"Kaldığım Yerden Devam Et (Sayfa X)"** seçeneği sunulacak.

6. **Sağ Üstte Hızlı Ses / Titreşim / Tam Sessiz Butonu:**
   - Uygulamanın sağ üst köşesinde o anki durumu belirgin bir ikonla gösteren hızlı kontrol butonu eklenecek.
   - Modlar:
     - **Normal:** Ses ve bildirimler açık (`VolumeUp` / `NotificationsActive` ikonu)
     - **Titreşim Modu:** Uygulama sesini tamamen kapat, titreşime al (`Vibration` ikonu)
     - **Tam Sessiz:** Hem sesi hem bildirimleri kapat (`NotificationsOff` ikonu)
   - Seçili moda göre ikon ve görsel vurgu anlık değişecek ve tercih kaydedilecek.

7. **Ana Sayfadaki Kur'an Virdi Bölümünü Şimdilik Pasif Etme:**
   - Ana Sayfa'da görünen **Kur'an Virdi** kartı (ve günlük Kur'an virdi bildirimleri) şimdilik pasif edilip gizlenecek.
   - **Gelecek Hatırlatma Notu:** Uygulamaya **Kur'an** bölümü eklendiğinde Kur'an Virdi takibi ve motivasyon uyarılarını (2 gün okunmazsa uyarı, 3 gün üst üste okunursa tebrik) mutlaka tekrar aktif etmek için hatırlatılacak.
