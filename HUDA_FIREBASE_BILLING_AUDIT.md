# Firebase, ibadet geçmişi ve abonelik karar kaydı

Tarih: 4 Aralık 2026. Durum: araştırma ve iki platformda küçük satın alma güvenliği düzeltmesi; yeni plan veya bulut senkronizasyonu **yayında değil**.

## Depoda doğrulanan durum

- `WorshipTrackerScreen` beş namazın bugünkü durumunu `multiplatform-settings` ile yalnız cihazda saklıyor. Son yedi günün toplamını gösteriyor. Oruç günü kaydı ve kullanıcı hesabı yok. Gün anahtarı UTC saniyesinden türetildiği için yerel gece yarısı ile gün sınırı ayrışabilir.
- Android/iOS `BillingManager` RevenueCat üzerinden `no_ads_6_months` ve `ad_free` entitlement'ını kullanıyor; web sürümünde satın alma desteklenmiyor. Planın Play Console, App Store Connect ve RevenueCat üzerinde gerçekten oluşturulup ilişkilendirildiği bu depo ile doğrulanamaz.
- `firebase.json` Hosting ve Quran Foundation HTTP Function yapılandırıyor. Projede Firestore kullanıcı koleksiyonu, Auth akışı, güvenlik kuralı ve ibadet senkronizasyonu bulunmuyor. Firebase Analytics/Crashlytics/Messaging bağımlılığı, kişisel ibadet geçmişinin buluta yazıldığı anlamına gelmiyor.
- Android/iOS satın alma kodundaki `sixMonth` bulunmayınca `availablePackages.firstOrNull()` satın alma geri dönüşü kaldırıldı. Artık yanlış ürünün sessizce satılması yerine `UNAVAILABLE` dönüyor. RevenueCat teklifinde gerçekten altı aylık paket yoksa satın alma kullanılamaz; mağaza test hesabıyla doğrulanmalı.

## Resmî fiyat ve teknik sınırlar

- [Cloud Firestore Standard ücretsiz kota](https://firebase.google.com/docs/firestore/quotas): ilk veritabanı için 1 GiB depolama, günde 50.000 belge okuma, 20.000 yazma ve 20.000 silme, ayda 10 GiB çıkış. Kota günlük sıfırlanır; TTL/backup/PITR ücretsiz değildir.
- [Firestore faturalama](https://firebase.google.com/docs/firestore/pricing): belge ve bazı indeks okumaları, yazma, depolama ve ağ trafiği faturalandırılır; konuma göre fiyat değişir. [Firebase fiyat tablosu](https://firebase.google.com/pricing) ve gerçek kullanım paneli esas alınmalı.
- [Google Play abonelik taban planı](https://support.google.com/googleplay/android-developer/answer/140504): otomatik yenilemede **6 ayda bir** dönem desteklenir. İkinci planın ürün kimliği, fiyatı, entitlements, yükseltme/geçiş ve iadeleri mağazada ayrıca tanımlanır.
- [RevenueCat fiyatlandırması](https://www.revenuecat.com/pricing): aylık 2.500 USD izlenen gelire kadar ücretsiz, eşiğin üzerinde izlenen gelirin %1'i. Bu, Google Play komisyonu, vergi ve Firebase maliyetinin yerine geçmez.
- [RevenueCat entitlement](https://www.revenuecat.com/docs/getting-started/entitlements) ürünle açıkça ilişkilendirilmelidir; yeni ücretli özellik için `ad_free` etkisini değiştirmek yerine ayrı entitlement gerekir. [Satın alma geri yükleme](https://www.revenuecat.com/docs/getting-started/restoring-purchases) akışı korunmalıdır.
- [Firebase bütçe uyarısı](https://firebase.google.com/docs/projects/billing/budget-alerts) tek başına harcamayı durdurmaz. Özellikle Firestore için kota/uyarı/üretim metrikleri izlenmeli.

## Ölçek modeli (tahmin, fiyat teklifi değil)

Bir aktif kullanıcının günde **bir toplu yazma ve iki belge okuma** yaptığı, ay başına tek küçük özet belge tuttuğu varsayımı:

| Günlük aktif kullanıcı | Günlük okuma | Günlük yazma | Ücretsiz operasyon kotasına göre |
| ---: | ---: | ---: | --- |
| 1.000 | 2.000 | 1.000 | Operasyonlar kotanın altında |
| 10.000 | 20.000 | 10.000 | Operasyonlar kotanın altında |
| 25.000 | 50.000 | 25.000 | Okuma sınırında; yazma 5.000/gün aşar |
| 50.000 | 100.000 | 50.000 | Her iki sınır da aşılır |

Depolama örneği: 10.000 kullanıcı × 12 aylık belge × varsayımsal 1 KiB ≈ 117 MiB ham veri; belge/indeks üstverisi eklenir. Aynı tarihin günlük 1 KiB belgeye ayrılması ≈ 3,5 GiB ham veri/yıl eder. Gerçek boyut, okuma sıklığı, çevrimdışı tekrarlar ve senkronizasyon çakışmaları ölçülmeden gelir-gider veya kârlılık sonucu çıkarılamaz.

## Önerilen ürün sınırı

1. Temel namaz ve oruç geçmişi **yerel, ücretsiz ve çevrimdışı** çalışsın. Tarih anahtarı kullanıcının seçtiği yerel gün/takvim bağlamıyla üretilecek; cihaz saat dilimi değişimi için test yazılacak. Mevcut küçük ayarlar deposundan yapılandırılmış yerel veritabanına geçiş ve eski verinin aktarımı tanımlanacak.
2. Kullanıcı açıkça isterse bulut yedekleme/senkronizasyon için kalıcı hesap (Google/Apple/e-posta), veri silme ve dışa aktarma eklensin. [Firebase güvenlik rehberi](https://firebase.google.com/support/guides/security-checklist) uyarınca anonim hesap tek başına cihaz değişiminde güvenilir geri yükleme sunmaz. `users/{uid}/worshipMonths/{yyyyMM}` gibi kullanıcıya ait yollar, [UID'ye bağlı Firestore kuralları](https://firebase.google.com/docs/firestore/security/rules-conditions) ve Emulator testleri olmadan dağıtılmamalı.
3. Sunucuya yalnız gerekli durum kodları/tarih ve sürüm damgası yazılsın; konum, ses kaydı, serbest metin dua, ham analitik olayları ve üçüncü taraf reklam kimliği ibadet geçmişine katılmasın. Cihazdaki değişiklikler toplu/sınırlı aralıkla senkronize edilsin; çakışma kuralı tarih bazlı ve kullanıcıya anlaşılır olsun.
4. Ücretli seçenek eklenirse önce hangi **somut değer** satılacağı ve hangi platformlarda sunulacağı belirlenmeli. Temel ibadet kaydını paywall arkasına almak önerilmiyor. Olası ayrı entitlement: `private_backup_plus` (çoklu cihaz yedekleme, genişletilmiş kişisel raporlar). Reklamsız altı aylık planın `ad_free` entitlement'ı korunur. Gerçek fiyat, deneme, iade, mağaza metni ve Play veri güvenliği beyanı ayrıca onaylanır.

## Sıradaki kanıt kapıları

- [ ] Yerel geçmiş şeması, oruç günü, veri taşınması, zaman dilimi ve gizlilik kontrolleri.
- [ ] Play/App Store/RevenueCat panellerinde `no_ads_6_months` altı aylık paket ve `ad_free` eşleşmesini test hesabında doğrulama.
- [ ] İkinci plan için mağaza ürününü ve entitlement'ı tasarlayıp sandbox satın alma, geri yükleme, iptal, süre sonu ve plan geçişini iki platformda test etme.
- [ ] Firebase Auth/Firestore kuralları, emulator testleri, veri silme/dışa aktarma, maliyet telemetrisi ve bütçe alarmı.
- [ ] En az 30 günlük gerçek aktif kullanıcı, okuma/yazma, dönüşüm ve iade verisiyle birim ekonomi hesabı. Satış veya kârlılık bugünden garanti edilemez.
