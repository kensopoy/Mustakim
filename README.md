# Haydi Namaza! — Android Uygulaması

Koyu lacivert ve altın sarısı tasarım kimliğine sahip, Jetpack Compose ile geliştirilmiş kapsamlı Android namaz vakitleri, kıble pusulası, ezan bildirimleri, Kur'an-ı Kerim & Meal ve Sabah-Akşam Zikirleri uygulaması.

## GitHub Üzerinden Otomatik APK Alma

1. Bu klasörün tüm içeriğini GitHub'da yeni bir depoya (repository) yükleyin.
2. GitHub deponuzda **Actions** sekmesine tıklayın.
3. **Haydi Namaza! Android APK Build** iş akışı otomatik başlar (veya *Run workflow* ile manuel başlatabilirsiniz).
4. Derleme tamamlandığında sayfanın altındaki **Artifacts** bölümünden `HaydiNamaza-debug-apk` dosyasını indirip telefonunuza kurabilirsiniz.

## Özel Ezan Sesleri Ekleme

Uygulama varsayılan olarak Android sistem bildirim/alarm sesleriyle çalışır. Kendi ezan MP3 kayıtlarınızı eklemek için aşağıdaki dosya adlarıyla `app/src/main/res/raw/` klasörüne yerleştirebilirsiniz:
- `adhan_istanbul.mp3`
- `adhan_mekke.mp3`
- `adhan_medine.mp3`

## Modüller
1. **Ana Sayfa:** Canlı geri sayım, Hicrî/Milâdî tarih, şehir/GPS seçimi, günün vakitleri ve kısayollar.
2. **Vakitler & Dini Takvim:** 30 günlük imsakiye ve yaklaşan dinî günler.
3. **Ezan ve Bildirimler:** Vakit bazlı kontroller, Tam/Kısa/Bildirim sesi, vakit öncesi hatırlatma (5–30 dk), ayrı Güneş doğuşu hatırlatması, sessiz mod kuralları ve `BootReceiver`.
4. **Kıble Bulma:** Gerçek manyetometre/rotasyon sensörü, manyetik sapma düzeltmesi (`GeomagneticField`), gerçek koordinat tabanlı Kâbe açısı ve kalibrasyon rehberi.
5. **Kur'an-ı Kerim ve Meal:** 114 sure listesi, değiştirilebilir `MealProvider` mimarisi, resmî Diyanet Kur'an Platformu (`https://kuran.diyanet.gov.tr/kuran?mode=meal`) ve AlQuran Cloud doğrulanmış Uthmani/tilavet entegrasyonu, yer imleri ve yazı boyutu ayarları.
6. **Sabah ve Akşam Zikirleri:** Yalnızca sahih hadis kaynaklı sabah ve akşam zikirleri, ilerleme takibi ve hatırlatmalar.
7. **Ayarlar:** 10 bölüm, Koyu (Lacivert) / Açık / Sistem temaları, tüm ekranlarda anlık ve kalıcı DataStore senkronizasyonu.
