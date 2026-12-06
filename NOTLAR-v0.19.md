# Müstakim — v0.19 İçin Alınan Notlar

1. **Güncelleme Kartına Çarpı (Kapat) Butonu & 5 Saniyelik Bilgilendirme (`HomeScreen.kt`, `MainActivity.kt`, `AppStrings.kt`)**:
   - Ana sayfadaki şeffaf kırmızı **"Güncelleme Geldi! | Hayırlı Olsun!"** banner'ının sağ tarafında kapatma (`×`) butonu olacak.
   - Kapatmaya basıldığında o sürüm (`versionCode`) için banner bir daha gösterilmeyecek (yeni sürüm gelene kadar gizli kalacak).
   - Kapatıldığı anda ekranda **5 saniye** görünüp kendiliğinden kaybolan ufak bir bilgilendirme balonu çıkacak:
     - `tr`: *"Ayarlardan Güncelleme Yapabilirsiniz"*
     - `az`: *"Ayarlardan yeniləmə edə bilərsiniz"*
