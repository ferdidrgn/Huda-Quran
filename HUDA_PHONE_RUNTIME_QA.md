# Telefon çalışma zamanı denetimi — 4 Aralık 2026

## Ortam ve paket

- Pixel_7 Android 36 / Google Play emülatörü (`emulator-5556`), 1080 × 2400.
- `androidApp/build/outputs/apk/phone/debug/androidApp-phone-debug.apk`, `org.ferdidrgn.hudaquran`, `versionCode 421`, `versionName 1.21.6`.
- ADB ile kurulum başarılı. İlk açılıştaki Android 13+ bildirim izni diyaloğunda **Allow** seçildi.

## Gerçek cihaz ekranı ve akış

| Akış | Kanıt | Sonuç |
|---|---|---|
| İlk açılış / ana sayfa | `build/phone-runtime-qa/home.png` | Ana sayfa, namaz vakitleri ve alt gezinme göründü; MainActivity önde. |
| Sureler sekmesi | `build/phone-runtime-qa/surahs.png` | 114 sure/6236 ayet listesi, arama ve filtreler göründü. |
| Ayarlar sekmesi | `build/phone-runtime-qa/settings.png` | Dil, görünüm ve uygulama simgesi bölümleri açıldı. |
| Fâtiha ayrıntısı | `build/phone-runtime-qa/fatiha.png` | Arapça ayetler ve Türkçe mealler açıldı. |
| Fâtiha sesi | `build/phone-runtime-qa/audio.png` | Oynatıcı mini çubuğu ve duraklat simgesi göründü; MediaSession `PLAYING`. |

Bu gezinme boyunca `FATAL EXCEPTION`, `Process: org.ferdidrgn.hudaquran` veya `E/HudaQuranAudio` logu gözlenmedi. Başlangıçta sistem, uygulama izni diyaloğu sırasında `Activity top resumed state loss timeout` ve yavaş sınıf doğrulaması uyarıları yazdı; uygulama sonrasında normal açıldı. Bunlar crash olarak sayılmadı.

## Sınırlar ve sonraki kontrol

- Test debug APK ile tek Pixel 7 emülatöründe yapıldı. İmzalı release AAB, Play incelemesi, farklı Android sürümleri, bildirim sesi zamanı, widget yerleştirme, ödeme sandbox'ı ve gerçek cihaz performansı doğrulanmadı.
- Widget sağlayıcısı kurulu uygulamada derleniyor; launcher'a gerçek widget ekleme ve farklı boyutta yapılandırma ayrıca yapılmalı.
- İlk açılışta izin isteme deneyimi daha sonra ürün açısından gözden geçirilebilir; bu testte işlevi engellemedi.
