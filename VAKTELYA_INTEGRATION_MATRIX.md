# Vaktelya 1.4.1 → Huda Quran entegrasyon matrisi

Bu belge, `C:\Users\ferdi\Downloads\Vaktelya-Pro-1.4.1-debug.apk` üzerinde REA ile yapılan statik inceleme ile hedef KMP projesinin mevcut karşılıklarını birlikte tutar.

## İnceleme kimliği ve sınırlar

- APK SHA-256: `d14067881920829f1a0183dbd143937017dd1df7d9572c43fe54bf867638a9cb`
- Paket: `com.vaktelya.pro`, sürüm `1.4.1` / versionCode `9`
- Android: min SDK 24, target SDK 35
- REA artifact özeti: 1.571 düğüm, 1.708 occurrence, bütünlük çelişkisi yok.
- REA kanıtları: artifact `ev_b243b8c45b5f3e511b203d4943e99f1fb11e9a1bf51697ae634d80ed6dc8ba5f`; Android paket `ev_723a089fdd939f62894e2df6f3073d43a54fec781695c6718625fa7c7e1cd2a9`.
- Bu belge statik kanıttır. APK çalıştırılmadığı için gerçek cihazda gözlemlenmiş davranış iddiası değildir; runtime ve fiziksel cihaz maddeleri ayrıca işaretlenmiştir.

## Kaynak → hedef eşleştirmesi

| Kaynak işlevi / kanıt | Hedef karşılığı | Durum / eksik doğrulama |
|---|---|---|
| Flutter ana uygulama ve ekran yönlendirmesi | `shared/.../App.kt`, `DeepLink.kt`, ortak Compose ekranları | Uyarlanmış; kaynak tasarım kopyalanmadı. Tam Flutter route listesi runtime ile tamamlanmalı. |
| Kur’an metni ve meal; `alquran.cloud` atıfları | `data/remote/QuranApi.kt`, `QuranRepository.kt`, `ui/quran`, `ui/mushaf` | Mevcut API zinciri korunuyor; edition seçiminde kaynak/dil metadata’sı var. |
| Seçili Mişari el-Afasi ayet sesleri | `composeResources/files/vaktelya_quran-*.mp3`, `data/local/VaktelyaCatalog.kt`, `ui/offline/OfflineContentScreen.kt` | Bağlandı; katalog tam kıraatçı listesi değildir. |
| Esmaü’l-Hüsna toplu ses kaydı | `files/vaktelya_asma-ul-husna.ogg`, `ui/esmaulhusna/EsmaulHusnaDetailScreen.kt` | Bağlandı; ekran içi oynat/duraklat mevcut. |
| Türkçe hadis snapshot’ı (HadeethEnc) | `files/vaktelya_hadith_tr.json`, `HadithLocalDataSource.kt`, `HadithRepository.kt` | Bağlandı; remote öncelikli, Türkçe offline/fallback kaynak aktif. |
| Hadis açıklama, derece, referans ve kaynak URL’si | `HadithDtos.kt`, `domain/model/Hadith.kt`, `ui/hadith`, `ui/share/HadithPostcard.kt` | Ayrı alanlar korunuyor; görsel paylaşımda metin blokları ayrıştırılmış. |
| Local calendar and Turkish reference data | `VaktelyaCalendarRepository`, `VaktelyaDuaLocalDataSource`, `VaktelyaReferenceDataSource`, `IslamicCalendarScreen`, `DuaListScreen`, Esma catalog, Additive Guide, Surah list settings | Calendar, 43 duas, 99 Esma records, 601 additive records, and 114 Turkish surah names are connected to visible app flows with source attribution and user options. |
| `flutter_local_notifications` receiver’ları | `notifications/PrayerNotificationScheduler.*`, `ReminderPlanner.kt`, Android notification channels | Ortak zamanlama ve Android/iOS karşılıkları mevcut; kaynak payload’ı runtime ile karşılaştırılmalı. |
| `AdhanAlarms.schedule/restore/clear` | `ReminderPlanner`, `PrayerNotificationScheduler.android.kt`, `AppPreferences` | İş mantığı karşılığı var. Kaynakta `vaktelya_adhan/alarms` SharedPreferences ve exact alarm kullanılıyor; hedefte mimariye uygun uyarlama var. |
| Bildirim/ezan sesleri | `AppPreferences.PrayerNotificationSound`, `PrayerNotificationScheduler`, Android raw resources | Android’de üç mevcut ezana ek olarak kaynak atıflı Wikimedia CC0 ezanı var. Gerçek cihaz ses testi açık. |
| Geolocation | `PrayerRepository`, Android location katmanı ve ayarlar | Karşılığı var; izin reddi/konum yok durumu fallback ile işleniyor. |
| Kıble (`flutter_qiblah`) | `sensors/QiblaCompass.*`, `domain/model/QiblaTest.kt` | Hesap güvenliği ve malformed koordinat koruması var; sensör cihaz testi açık. |
| Widget MethodChannel `com.vaktelya.pro/widgets` | Android widget provider’ları ve deep-link rotaları | Hedefte widget ailesi var; kaynak MethodChannel sözleşmesi birebir değil, native widget akışı kullanılıyor. |
| Audio `just_audio` | `audio/AudioPlayer.*`, `PlaybackManager`, `PlaybackNotificationService` | Karşılık mevcut; loading watchdog’u ve MediaSession var. |
| FirebaseMessaging sınıfları | `analytics/PushNotifications.*`, `HudaQuranMessagingService.kt` | Hedefte push kanalı mevcut; kaynak APK’da FirebaseMessaging sınıfı bulunmadı, doğrulanmış kaynak push payload’ı iddia edilmiyor. |
| NFC, foreground media playback, wake lock, exact alarm izinleri | Android manifest ve ilgili platform katmanları | Kaynak izinleri matrise alındı; release izin audit’i açık. |

## Kaynakta doğrulanan sözleşmeler

- `MainActivity` MethodChannel: `com.vaktelya.pro/widgets`.
- `onNewIntent`, `/settings` ve `/compass` rotalarını `openRoute` olarak Flutter tarafına iletiyor.
- `AdhanAlarms.schedule`, gelecekteki `at` (epoch millis), `id` ve `title` alanlarını bekliyor; Android 12+ exact alarm izni yoksa `SecurityException` üretiyor.
- Alarm kayıtları kaynakta `vaktelya_adhan` / `alarms` altında JSON dizi olarak saklanıyor; `restore` hatayı yutuyor, `clear` pending intent’leri iptal edip servisi durduruyor.
- Statik sınıf envanterinde local notification receiver’ları, geolocator, qibla ve just_audio bulundu; FirebaseMessaging sınıfı bulunmadı.

## Açık doğrulama maddeleri

1. The Flutter debug APK has `kernel_blob.bin` but no `libapp.so`; extracting its exact API call graph needs a Dart kernel parser or runtime capture.
2. Inspect the complete Flutter route list and screen callbacks at runtime.
3. Verify notification sounds, exact alarms, widget taps, audio focus, and Qibla sensors on a physical Android device.
4. Complete the Vaktelya/Huda Quran license and attribution review before release.
5. Confirm release ad units do not use debug/test IDs in a signed build.

## Follow-up status
The debug APK contains `assets/flutter_assets/kernel_blob.bin` and no `lib/<ABI>/libapp.so`; REA's Dart AOT inspector reports no AOT payload. Static endpoint extraction remains incomplete.

Settings now exposes the Vaktelya Esma catalog, the searchable 601-entry additive guide, and a saved surah-name source choice for the Turkish surah list. The additive guide states that an E-code alone does not determine halal/haram status.

## 2026-11-30 parity additions

- The Esmâ list now offers the complete local 99-name collective Arabic recording from `vaktelya_recordings.json`, with a play/pause control and a link to its Wikimedia Commons CC0 source. It is one continuous collection recording, not 99 individual clips.
- Settings describes the Esmâ entry as including the audio recording. Prayer notification sound choices and test controls were already present in Settings; physical-device playback checks remain open.
- `NearbyMosquesScreen` Android, iOS ve webde kullanıcı isteğiyle OpenStreetMap/Overpass üzerinde arama yapar. Konum izni olmadan şehir araması, kaynak atfı, mesafe ve harita bağlantısı var. Yerleşik harita ve iOS cihaz doğrulaması açık.
- `BarcodeProductScreen` Android’de Google Code Scanner, webde destekleyen tarayıcıda fotoğraftan BarcodeDetector, iOS’ta fotoğraftan Vision kullanır. Elle girilen veya okunan barkod Open Food Facts v3 ile sorgulanır. Ürün kaydında kaynak ve sertifika denetimi bağlantıları gösterilir.
- Current app prayer times still come from AlAdhan. Diyanet's published Awqat Salah API requires an application and authenticated, quota-limited access; this project does not have credentials or an approved account. Its catalogue does not document nearby mosque search. See [Diyanet's service page](https://awqatsalah.diyanet.gov.tr/).
- The documented Vaktelya APK is no longer present at its old local path, so these additions use the recorded REA evidence and live official API documentation rather than a fresh APK run.
