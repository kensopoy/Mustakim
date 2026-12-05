# Müstakim — v0.10 İçin Alınan Notlar

1. **Sesli Kalan Süre — 60 Dakika Sınırı (`VoiceCountdownAnnouncer.kt`, `res/raw/num_60.mp3`)**:
   - Toplam kalan süre **`<= 60` dakika** ise saat söylemeden **yalnızca dakika** söylenecek (ör. *"Akşam namazına 1 dakika kaldı"*, *"Akşam namazına 60 dakika kaldı"*).
   - Toplam kalan süre **`> 60` dakika** ise **saat + dakika** şeklinde söylenecek (ör. *"1 saat 40 dakika kaldı"*).
   - `num_60.mp3` erkek sesi (`Orus`) de `res/raw/` içine eklenecek.

2. **Anlık Canlı Ses Seviyesi Değişimi (`AdhanAudioPlayer.kt`, `VoiceCountdownAnnouncer.kt`, `MainViewModel.kt`)**:
   - Ses Düzeyi kaydırıcısı (slider) hareket ettirildiği **an**, o sırada çalmakta olan ezan veya sesli kalan süre anonsunun ses yüksekliği anlık olarak artıp azalacak (`setLiveVolume`).

3. **Alt Menü "Diğer" → "Ayarlar" & "Yardım ve Görüş" Kaldırılması (`MainActivity.kt`, `MoreAndSettingsScreen.kt`)**:
   - Alt navigasyon çubuğundaki **"Diğer"** sekmesinin adı **"Ayarlar"** olarak değiştirilecek (ve ekran başlığı da buna göre düzenlenecek).
   - **"Diğer" (yeni "Ayarlar")** ekranının içindeki **"Yardım ve Görüş"** kartı kaldırılacak (zaten Ayarlar içinde mevcut olduğu için tekrar etmeyecek).
