# APK boyutu ve önbellek denetimi — 4 Aralık 2026

## Ölçülen debug APK boyutları (düzeltme öncesi)

| Varyant | APK | DEX | Assets | res/raw | Ses toplamı |
|---|---:|---:|---:|---:|---:|
| Telefon | 81,29 MiB | 32,84 MiB | 23,08 MiB | 22,14 MiB | 42,94 MiB |
| TV | 74,16 MiB | 25,83 MiB | 23,08 MiB | 22,13 MiB | 42,94 MiB |
| Automotive | 104,74 MiB | 79,99 MiB | 23,08 MiB | ~0 MiB | 20,81 MiB |
| Wear | 28,79 MiB | 28,20 MiB | ~0 MiB | ~0 MiB | ~0 MiB |

MiB = 1.048.576 bayt. Bunlar debug APK'larıdır; Play AAB cihaz indirme boyutu, R8/kaynak küçültme ve ABI split etkileri henüz ölçülmedi. İmzalı release AAB için mevcut upload anahtarı engeli ayrıca çözülmeli.

### Temiz yeniden paketleme sonrası

| Varyant | Önce | Sonra | Azalma |
|---|---:|---:|---:|
| Telefon debug | 85.233.571 bayt (81,29 MiB) | 63.213.119 bayt (60,28 MiB) | **22.020.452 bayt (21,00 MiB)** |
| TV debug | 77.759.170 bayt (74,16 MiB) | 55.755.102 bayt (53,17 MiB) | **22.004.068 bayt (20,98 MiB)** |

`build/size-clean-repackage.log`: `:androidApp:packagePhoneDebug` ve `:androidApp:packageTvDebug` sıfırdan **BUILD SUCCESSFUL**. Her iki son APK'nın ZIP girişlerinde ortak Compose seslerinin 45'i bulunuyor, kaldırılan Android raw seslerinin hiçbiri bulunmuyor. İlk artımlı paketlemede girişler silinse de APK dosyasının fiziksel boyutu eski ZIP baytları yüzünden değişmemişti; yalnız üretilmiş iki APK silinip yeniden paketlenerek gerçek fark ölçüldü.

## Doğrulanmış tekrar ve değişiklik

Telefon ve TV APK'sı aynı 45 Vaktelya MP3/OGG dosyasını hem Android `res/raw` hem de `shared/src/commonMain/composeResources/files` altında taşıyordu. Android `res/raw` ses kopyalarının toplamı **21.819.671 bayt (20,81 MiB)**. Her dosyanın SHA-256 özeti ortak Compose kaynağıyla eşleşti. Kod ve XML aramasında `vaktelya_*` Android raw kaynağına erişim yok; `VaktelyaCatalog.localUri` ortak Compose `Res.getUri` yolunu kullanıyor. Android'deki 45 kopya kaldırıldı. Ortak sesler, Android bildirim sesleri, kullanıcı indirmeleri ve atıf metni korundu.

Kaldırılan tam dosya listesi:

- `androidApp/src/main/res/raw/vaktelya_asma_ul_husna.ogg`
- `androidApp/src/main/res/raw/vaktelya_esma_ul_husna.ogg`
- `androidApp/src/main/res/raw/vaktelya_quran_1043.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_1080.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_134.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_135.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_1449.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_1450.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_1785.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_1790.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_1791.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2053.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_208.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2150.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2373.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_257.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2570.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2702.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2770.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2782.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2791.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2920.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_2929.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_293.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_301.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_302.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_309.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_3178.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_319.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_3268.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_3276.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_3370.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_346.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_4140.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_440.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_4525.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_484.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_486.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_487.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_5136.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_5154.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_5155.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_5237.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_5240.mp3`
- `androidApp/src/main/res/raw/vaktelya_quran_977.mp3`

## Depolama büyümesi

- `QuranCache`, sure/ayet/tefsir JSON'unu `multiplatform-settings` anahtarlarında saklıyor. Sayfa, çeviri, kıraatçı ve tefsir kombinasyonları için toplam bayt veya anahtar sayısı sınırı bulunmuyor. Bu içerik kullanıcı çevrimdışı okumayı desteklediği için genel "cache temizle" düğmesi veri kaybına yol açabilir. Önce indirilen paket ve geçici cache ayrımı, kullanım/son erişim ölçümü ve güvenli sınırlı tahliye tasarlanmalı.
- Çevrimdışı Fâtiha sesi `noBackupFilesDir/offline_recitations` içinde kullanıcı tarafından açıkça indiriliyor; 80 MiB dosya üst sınırı ve silme işlemi var. Bu veri otomatik temizlenmemeli.
- Paylaşım görselleri `cacheDir/shared` altında; paylaşım sırasında 24 saatten eski dosyalar siliniyor. Çok sayıda paylaşımın aynı gün içindeki toplamı için sınır yok; sonraki aşamada aktif paylaşımı bozmayan kapasite ölçümü/temizlik gerekir.
- Telefon `proguard-rules.pro` dosyasında `-dontobfuscate` ve geniş `-keep` kuralları var. Release çalışma testi olmadan bunları daraltmak R8 kaynaklı açılış hatası riski taşır; önce imzalı release APK ve gerçek cihazda kritik akışlar doğrulanmalı.

## Kalan doğrulama

- [x] Telefon ve TV debug APK'larını temiz yeniden paketleyip yeni boyutu ölç; 45 Android raw kopyanın paketten çıktığını ve ortak Compose dosyalarının kaldığını doğrula. Yerel sesin cihazda çalması ayrı kontrol gerektirir.
- [ ] İmzalı dört release AAB'yi üret, `bundletool get-size total` ile cihaz hedefli indirme boyutunu ölç ve R8 mapping/kaynak küçültme raporunu incele.
- [ ] Çevrimdışı paketlerin ve paylaşım önbelleğinin gerçek cihaz depolama kullanımını ölç; yalnız geçici veriye sınır/temizlik ekle.
