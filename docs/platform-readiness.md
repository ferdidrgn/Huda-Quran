# Beş aşama için platform hazırlık denetimi

9 Aralık 2026. Salt okunur kaynak incelemesi; yalnız bu rapor yazıldı. Dosyanın varlığı, canlı servisin yapılandırıldığını veya mağaza kabulünü kanıtlamaz. Gizli değerler rapora aktarılmadı.

Durumlar: **uygulanmış** = kod mevcut; **mevcut ama doğrulanmamış** = cihaz/servis kanıtı yok; **dış hesap veya kapsam** = hesap/ürün/imza/servis işlemi gerekli; **eksik** = aranan uygulama kanıtı yok.

## Aşama 1 — Mimari, çekirdek ve güvenlik

| İstek | Durum ve kanıt |
| --- | --- |
| Katmanlı mimari ve DI | **Kısmen uygulanmış.** shared/src/commonMain/kotlin/org/ferdidrgn/hudaquran altında data, domain, ui paketleri; di/AppContainer.kt elle yazılmış service locator. Ayrı core/data/domain Gradle modülleri veya Flutter get_it/injectable yok; proje KMP olduğu için Flutter bağımlılığı eklemek uygun değil. |
| Gizli anahtarlar | **Kısmen uygulanmış.** functions/index.js QF_CLIENT_ID ve QF_CLIENT_SECRET için Firebase defineSecret kullanıyor; OAuth token backend'de kalıyor. androidApp/build.gradle.kts imza ve RevenueCat anahtarını ortam/Gradle özelliğinden alıyor. .gitignore .env.*, keystore ve Firebase yapılandırma dosyalarını dışlıyor. Ignore geçmiş sızıntı olmadığını kanıtlamaz. Bu dalda hedefli Node sır tarayıcısı, .githooks/pre-commit ve CI tarama adımı eklendi; hook aktivasyonu ayrıca gereklidir. Beş fixture testi geçti, tüm geçmiş/binary taraması değildir. |
| Public key ayrımı | RevenueCat mobil SDK anahtarı uygulamaya gömülen public tanımlayıcıdır; backend OAuth client secret ile aynı güvenlik sınıfında değildir. Firebase istemci konfigürasyonu da güvenlik kurallarının yerine geçmez. Bu rapor hiçbir anahtar değerini içermez. |
| Firebase Security Rules | **Kapsam kararı gerekli.** Kod/bağımlılıklarda Firestore, Realtime Database veya Storage SDK kullanımı bulunmadı; firebase.json yalnız Hosting/Functions tanımlıyor. Kullanılmayan veri servislerine sırf listeyi tamamlamak için boş entegrasyon eklenmemeli. Servis sonradan açılırsa deny-by-default rules ve emulator testleri gerekir. |
| Firebase App Check | **Eksik.** SDK bağımlılığı, initialize/provider kurulumu veya Functions App Check token doğrulaması bulunmadı. functions/index.js IP tabanlı süreç içi rate limit içerir; bu App Check değildir. Play Integrity/APNs/web provider kurulumu ayrıca dış konsol işlemi gerektirir. |
| Çoklu dil | **Uygulanmış, kapsam kısmi.** ui/localization/Strings.kt sekiz dilde runtime tablo, data/local/AppPreferences.kt dil tercihi ve ui/localization/StringsTest.kt tam bundle kontrolü mevcut. ARB/JSON değil tip güvenli Kotlin tablosu; bazı ekranlarda eski sabit Türkçe başlıklar hâlâ var. |
| Tema/dinamik renk | **Uygulanmış, cihaz doğrulaması gerekli.** ui/theme/Theme.kt açık/koyu/Sakura/sistem; DynamicColors.android.kt API31+ duvar kağıdı renkleri, diğer platformlarda marka paleti fallback. |
| Ağ/offline | **Uygulanmış, kısmi.** data/remote/QuranHttpClient.kt ortak client + üç timeout; NetworkRetry.kt tek tekrar; data/local/QuranCache.kt ve OfflineContentRepository mevcut. Bu dalda retry yalnız IO/timeout ve HTTP408/429/5xx ile sınırlandı; cancellation ve kalıcı hata tekrar edilmez, Retry-After foreground bütçesi korunur. Ortak istemci expectSuccess=true kullanır; yeni davranış testleri son132test koşusunda geçti. |

## Aşama 2 — Operasyon ve gelir

| İstek | Durum ve kanıt |
| --- | --- |
| Firebase Analytics/Crashlytics | **Mevcut ama canlı doğrulanmamış.** shared/src/androidMain/.../analytics/AppAnalytics.android.kt ve shared/build.gradle.kts Firebase bağımlılıkları var. androidApp/build.gradle.kts google-services dosyası varsa plugin uygular. Konsol olay/crash teslimi kontrol edilmedi. |
| Remote Config / bakım / zorunlu güncelleme | **Eksik veya kısmi.** Firebase Remote Config SDK/istemcisi bulunmadı. Reklam politikaları ads/AdGate.kt ve AdBreakPolicy.kt kod sabitleridir. MainActivity.kt checkForMandatoryUpdate Play update akışıdır; merkezi remote bakım/force-update motoru değildir. |
| App Distribution | **Eksik.** .github/workflows/ci.yml artefakt yükleme var; Firebase App Distribution upload adımı yok. |
| RevenueCat 6 aylık ürün | **Mevcut ama mağazada doğrulanmamış.** billing/BillingManager.kt no_ads_6_months ve ad_free entitlement tanımlar. Android/iOS actual uygulamaları SDK purchase/restore/refresh çağırıp CustomerInfo expiry değerini AppPreferences'e yazar. Gerçek ürün, offering, entitlement ve store bağlantısı dış hesap işidir. |
| Test Store ayrımı | **Uygulanmış, satın alma doğrulanmamış.** androidApp/build.gradle.kts debug için ayrı test anahtarı, release için public production anahtarı sağlar; boş anahtarda purchases kapalı. RevenueCat dashboard Test Store/Play lisans testçisi ayarı kaynak koddan kanıtlanamaz. |
| Entitlement reaktivitesi | **Kısmi.** BillingManager.android.kt applyCustomerInfo yerel expiry günceller; refresh/restore var. Sürekli CustomerInfo listener/webhook kanıtı yok. Makbuz doğrulaması SDK/RevenueCat sunucu sorumluluğu; uygulamada bağımsız doğrulama sunucusu yok. |
| UMP ve reklam rızası | **Bu geliştirme dalında uygulanmış, cihaz testi gerekli.** shared/src/androidMain/.../ads/AdManager.android.kt consent toplama, canRequestAds ve privacy options akışı; SettingsScreen.kt tercih girişi. AdMob konsol mesajı/bölge testi ayrıca gerekli. |
| FCM/local notifications | **Android kısmen uygulanmış.** analytics/PushNotifications.android.kt token/topic; HudaQuranMessagingService.kt mesaj alıcı; notifications/PrayerNotificationScheduler.android.kt yerel zamanlayıcı mevcut. iOS analytics/PushNotifications.ios.kt açık no-op; tam platformlar arası push tamamlanmış değildir. Foreground/background/terminated yönlendirme cihaz testleri gerekli. |

## Aşama 3 — UI, karşılama ve izinler

| İstek | Durum ve kanıt |
| --- | --- |
| Animasyonlu splash/onboarding/UI | **Uygulanmış, görsel kontrol gerekli.** ui/onboarding/OnboardingScreen.kt, ui/components/StaggeredEntrance.kt, Motifs.kt, IslamicMotifBackground.kt, HomeScreen.kt ve IlluminatedHeroBackdrop.kt mevcut. Yeni hareketler mevcut motifleri koruyor; reducedMotion tercihi açıkça destekleniyor. |
| Adaptive layout | **Kısmen uygulanmış.** App.kt ve HomeScreen.kt web/telefon düzenleri mevcut. Tüm ekranlar için dar pencere, tablet, büyük yazı, RTL ve klavye denetimi kanıtlanmadı. |
| Bağlamsal bildirim izni | **Eksik davranış.** androidApp/src/main/kotlin/org/ferdidrgn/hudaquran/MainActivity.kt onCreate içinde requestNotificationPermissionIfNeeded çağırıyor; bu splash/onboarding sonrasına veya hatırlatıcı etkinleştirmeye bağlı değil. İzin istenmesini kullanıcı hatırlatıcı seçimine taşımak yüksek etkili küçük düzeltmedir. |
| Ayarlar/yasal metinler | **Kısmi.** ui/settings/SettingsScreen.kt privacy.html ve terms.html bağlantıları mevcut. Metinlerin hukuki yeterliliği veya mağaza eşleşmesi bu incelemede değerlendirilmedi. Tüm reddedilmiş izin durumları için uygulama ayar köprüsü doğrulanmadı. |
| Görsel/bellek | **Kısmi.** Canvas motifleri drawWithCache kullanıyor; Compose lazy içerik var. Bütün görsel listeler için decode boyutları/önbellek ve bellek profili ölçülmedi. |

## Aşama 4 — Reklam, bağlantılar ve SEO

| İstek | Durum ve kanıt |
| --- | --- |
| Merkezi reklam motoru | **Android'de uygulanmış, diğer platformlar kısmi.** ads/AdManager.kt expect ve actual platform dosyaları, ui/components/AdBannerCard.kt; reklam erişimi/rıza ve ad-free state kontrolü var. iOS/web gerçek reklam teslimi ayrıca kontrol edilmeli. |
| Liste yoğunluğu/geçiş sınırı | **Bu dalda uygulanmış.** ads/AdBreakPolicy.kt ve AdGate.kt, AdBannerCard.kt entegrasyonu; gerçek cihaz accidental-click ve layout testi gerekli. Tam native SDK kart formatı banner wrapper ile aynı özellik değildir. |
| Deep links | **Kısmi.** ui/navigation/DeepLink.kt, DeepLinkController.kt, BrowserUrlSync.kt ve webApp/src/webMain/resources/.well-known dosyaları mevcut. apple-app-site-association details boş: iOS Universal Links Apple Team ID ve provisioning tamamlanmadan etkin değildir. Android alan adı/Play sertifika eşleşmesi canlı cihazdan doğrulanmadı. |
| Web SEO | **Kısmi.** webApp/src/webMain/resources/index.html description içerir; sitemap.xml, robots.txt ve içerik HTML sayfaları mevcut. Ana index'te canonical/OpenGraph kapsamı tamamlanmış görünmüyor. Flutter SEO reçetesi KMP Canvas içeriğinin otomatik dizinleneceğini garanti etmez. |
| ads.txt / app-ads.txt | **Gerçek biçimde dosyalar mevcut; konsolda doğrulanmamış.** webApp/src/webMain/resources altında iki dosya Google DIRECT satırı içerir; TODO/example placeholder değil. Yayıncı kimliğinin ilgili AdMob hesabına aitliği ve hosting'den doğrulama sonucu burada teyit edilmedi. |

## Aşama 5 — Boyut ve CI/CD

| İstek | Durum ve kanıt |
| --- | --- |
| R8/kaynak küçültme/AAB | **Uygulanmış, ölçüm gerekli.** androidApp/build.gradle.kts release minify/shrinkResources; phone/tv varyantları, automotiveApp ve wearApp ayrı modüller. CI dört bundle derler. Gerçek kullanıcı indirme boyutu ölçülmedi. |
| Test CI | **Uygulanmış; bu rapor workflow çalıştırmadı.** .github/workflows/ci.yml shared Android host test işi ve rapor artefaktı içerir. Ekran/cihaz entegrasyon testleri aynı şey değildir. |
| Web deploy | **Workflow mevcut, canlı sonuç doğrulanmadı.** main push test sonrası wasm distribution ve Firebase Hosting action çalıştırıyor; gerekli service account repository secret gerekir. Functions proxy için aynı workflow'da ayrı deploy adımı bulunmuyor. |
| Play internal | **Workflow mevcut, mağaza sonucu doğrulanmadı.** .github/workflows/ci.yml phone/automotive bundle internal track upload tanımlar. Play service account, imza sertifikası ve kayıtlar dış hesap işidir. TV/Wear artefakt olarak tutuluyor. |
| TestFlight | **Eksik.** build-ios işi CODE_SIGNING_ALLOWED=NO ile iOS Simulator build yapar. Archive/export/upload, App Store Connect API key ve TestFlight teslimi yok. İmzalı iOS dağıtımı tamamlanmış denmemeli. |
| Web gzip/brotli/tree-shaking | **Kısmi.** production wasm distribution var; hosting sıkıştırma teslimi veya kullanılmayan tüm asset temizliği ölçülmedi. |

## Öncelikli somut öneriler

1. Bildirim iznini açılıştan kaldırıp kullanıcının hatırlatıcı etkinleştirmesine bağla; reddi ayarlardan düzeltme yolunu göster.
2. BillingManager.android.kt ve iOS karşılığında sixMonth yokken availablePackages.firstOrNull fallback'i kaldır: altı aylık düğme farklı süreli paketi satın aldırmamalı. Eksik offering için UNAVAILABLE dönmeli; mağaza ürün eşleşmesi test edilmeli.
3. QuranHttpClient/NetworkRetry hata sınıflandırmasını yalnız transient hataları tekrar edecek şekilde geliştir; kullanıcıya teknik exception metni taşıma.
4. SEO canonical/OG etiketlerini gerçek yayın alan adıyla tamamla; iOS AASA için gerçek Team ID ve imzalı Universal Links kurulumu olmadan başarı iddiasında bulunma.
5. App Check'i gerçekten kullanılan Functions uçlarına uygun tehdit modeli ve konsol kaydıyla ekle; Firestore/Storage kullanılmıyorsa eklemek yerine kapsam dışı olarak belgelemeye devam et.

Kaynak/yazar/lisans ayrıntıları korunmalı. Kullanıcının kaynakçayı kaldırma konusunda kararsızlığı, içerik atıflarını silme talimatı olarak yorumlanmadı.


## Sonraki uygulama kanıtları

İlk envanterin tarihsel önerileri tamamlanma iddiası değildir. Bu dalda bildirim izni açılıştan kaldırıldı ve Pixel7 üzerinde opt-in/deny/kapatılmış anahtar akışı görüldü; altı aylık abonelikte keyfi paket fallback'i Android/iOS kodundan kaldırıldı. index.html canonical/OG/Twitter etiketleri eklendi. Yüksek kontrast StateFlow temaya, sistem fontScale uygulama yazı ölçeğine bağlandı. İlgili132ortak test ve Android/JS/Wasm build geçişleri docs/validation-state.md'de kayıtlıdır; yeni Home/nav değişiklikleri ayrıca kontrol edilecektir. RemoteConfig altyapısı geliştiriliyor; canlı hesap değerleri ve maintenance/update UI henüz tamamlanmış değildir.
