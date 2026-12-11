# EvTakip

Evdeki cihazların bakımını, garanti sürelerini ve servis geçmişini tek yerden takip etmek için geliştirilmiş, tamamen Türkçe ve çevrimdışı çalışan bir Android uygulaması.

Hesap açmanız veya internet bağlantısı kullanmanız gerekmez. Girdiğiniz bilgiler yalnızca telefonunuzda saklanır.

## Özellikler

- **Cihaz yönetimi:** Kombi, klima, buzdolabı, çamaşır makinesi gibi hazır kategorilerle cihaz ekleme, düzenleme ve silme.
- **Garanti takibi:** Garanti başlangıç ve bitiş tarihleri, kalan gün hesabı, garanti belgesi ve notları.
- **Bakım planı:** Mevsimsel bakım önerileri, tekrarlayan bakımlar, erteleme ve tamamlandı olarak işaretleme.
- **Servis geçmişi:** Rutin bakım, servis, arıza, parça değişimi ve garanti işlemlerini kaydetme.
- **Belgeler:** Fatura, garanti belgesi, servis fişi ve cihaz fotoğrafı ekleme.
- **Hatırlatmalar:** Bakım ve garanti bitişi için özelleştirilebilir yerel bildirimler; cihaza özel hatırlatmalar.
- **Yedekleme:** Verileri JSON olarak dışa aktarma ve geri yükleme.
- **Tema:** Açık, koyu veya sistem teması.
- **Gizlilik:** Reklam, analitik, hesap veya bulut bağlantısı yoktur.

## Kullanılan Teknolojiler

- Kotlin
- Jetpack Compose ve Material 3
- MVVM mimarisi
- Room veritabanı
- DataStore
- Navigation Compose
- WorkManager ve Android Notification API
- Android Photo Picker
- Kotlin Coroutines ve Flow

## İndirme

APK'yı GitHub Releases sayfasından indirin:

**[En son sürümü indir](https://github.com/yigitokero/EvTakip/releases)**

1. Releases sayfasında en son sürümün altındaki `EvTakip.apk` dosyasını indirin.
2. Dosyayı Android cihazınızda açın.
3. "Bilinmeyen kaynaklardan yükleme" izni istenirse izin verin ve kurulumu
   tamamlayın.

Proje Android SDK, JDK 17 ve Gradle Wrapper ile derlenir. ARM64 cihazlarda AAPT2 için aşağıdaki komutu kullanın:

```bash
./gradlew assembleDebug -Pandroid.aapt2FromMavenOverride=/tmp/aapt2-emu-dir/aapt2
```

Derleme sonunda APK dosyası:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Notlar

- Uygulama internet gerektirmez; tüm veriler cihazda saklanır.
- Bakım önerileri genel üretici ve güvenlik önerilerine dayanır. Gazlı cihazlarda ve teknik işlemlerde yetkili servis kullanılmalıdır.
- JSON yedeğine fotoğraf ve belge dosyaları dahil edilmez; yalnızca kayıt bilgileri aktarılır.


## Geliştirici

**Yiğit Kerem Sezgin** · [@yigitokero](https://github.com/yigitokero)
