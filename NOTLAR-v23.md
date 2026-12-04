# Haydi Namaza! — v23 İçin Alınan Notlar

1. **Gün İçi Fazilet Hatırlatıcısı — Ekranda Süre Combobox'ı:**
   - Zikir ve Fazilet hatırlatıcı popup'ı (tam ekran veya ekran ortası) açıldığında, kullanıcının bir sonraki hatırlatma sıklığını doğrudan popup üzerinden seçebilmesi için açılır liste (combobox / dropdown: **1 saat, 3 saat, 5 saat, 7 saat** vb.) eklenecek; seçilen süre `zikirVirtueIntervalHours` tercihine kaydedilecek.
   - Ayrıca `ZikirVirtueReminderDialog` ve `AppPreferencesRepository.setZikirVirtueReminder` içindeki saat sınırı `coerceIn(1, 12)` (1, 3, 5, 7 saat seçeneklerini kapsayacak şekilde) güncellenecek.

2. **Gece Saatleri İfade Düzeltmesi:**
   - `"22:30–07:30 arası rahatsız etmez"` ifadesi `"22:30–07:30 arası uyarı gelmez"` olarak düzeltilecek.
