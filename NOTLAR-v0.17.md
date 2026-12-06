# Müstakim — v0.17 İçin Alınan Notlar

1. **Kur'an İndirildi Bildiriminde "Göster" Doğrudan İndirilen Mushafı Açsın (`MainActivity.kt`, `QuranScreen.kt`)**:
   - `quranDownload.completedMushaf` banner'ındaki **"Göster"** butonuna tıklandığında yalnızca Kur'an-ı Kerim ana menüsüne gitmek yerine, indirilen mushaf (`doneMushaf`, ör. `HAFIZ_OSMAN`, `MEDINE`, `KELIME_MEALI`) parametre olarak aktarılıp **doğrudan o mushafın okuyucu ekranı** açılacak.
