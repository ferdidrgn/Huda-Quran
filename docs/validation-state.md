# Geliştirme doğrulama durumu — 9 Aralık 2026

Çalışma dalı: codex/animated-quran-improvements. Gerçek kaynak: bu worktree; değişiklikler henüz birleştirilmedi veya yayınlanmadı.

Bu tur: Favorites sonsuz yükleme ve hadis erken-return iptali düzeltildi. Meal/kıraatçı tercihleri StateFlow ile gözleniyor; seçim değişince Favorites önbelleği yenileniyor. Tercih kalıcılığı regresyon testi eklendi. SectionDetail/Sajda/EditionPicker/Esma reklam çağrıları ortak sınırlarla düzeltildi. Home ve Settings ikinci reklamları kaldırıldı; HadithDetail reklamı sabit footer yerine scroll sonuna taşındı. Yedi HTML sayfasının doğrudan AdSense script yüklemesi CMP/entitlement doğrulanana kadar kapalı; publisher metadata ve doğrulama dosyaları korundu.

Sürüm: gradle.properties 1.21.8; Android yerel kodlar34–37. Mevcut APK output-metadata.json versionName1.21.8/versionCode34 gösteriyor; bu metadata son kaynak değişikliklerinin APK'ya girdiğini kanıtlamaz.

Doğrulama: git diff --check son kontrolde temiz. Önceki hedefli QuranFoundationCatalogTest4/4 geçti. Bu tur ilk birleşik build kaynaklar sürerken başladığından yeni testler eski AppPreferences sınıfında flow alanlarını bulamadı; terminal BUILD FAILED görüldü. Son kaynakta iki alan ve Favorites tüketicileri kontrol edildi. Güncel Android test/APK kontrolü yeniden başladı; .tmp-android-check.log ve unified exec session68996. Henüz başarı iddiası yok. Web/iOS ve cihaz görsel doğrulaması tamamlanmadı.

REA decode_android_resources denendi; apktool launcher PATH'te olmadığı için capability_unavailable döndü. Bu kontrol yapılmış sayılmaz. Kaynakça/atıflar silinmedi; tefsir ekranında açılır ayrıntıda korundu.

Kalanlar: güncel Android test/derleme sonucunu al ve varsa hatayı düzelt; web hedeflerini ayrıca derle; gerçek ekran/RTL/büyük yazı/reduced-motion, izin ve reklam consent akışlarını çalıştır. docs/platform-readiness.md eski envanterdir; bildirim izni ve abonelik fallback önerileri sonradan uygulandı. App Check/Remote Config/TestFlight ve canlı sağlayıcı/mağaza ayarları tam hedef denetiminde hâlâ açık. Tam hedef tamamlanmadı.


## Son doğrulama

Android ortak testleri122/122, uygulama testleri6/6; hata/atlama0. Android debug derlemesi exit0; JS ve Wasm derlemeleri exit0. APK aapt2 ile versionName1.21.8, minSdk24,targetSdk36 doğrulandı. İlk APK kod34 ile emülatörde güncelleme reddedildi: INSTALL_FAILED_VERSION_DOWNGRADE; kurulu paket dumpsys versionCode423/versionName1.21.6 gösterdi. Bu kanıta göre taban425'e çıkarıldı (kurulu kod+2), dört cihaz425–428. Yeni sürüm APK derlemesi session35564, .tmp-version-build.log. Ekran kontrolü henüz tamamlanmadı. Önceki34–37 aralığı geçersiz kılınmıştır.

Yeni sürüm425 APK derlemesi exit0. APK emülatörde kurulu423 üzerine adb install -r ile Success verdi; MainActivity açıldı. İlk emülatör System UI ANR uyarısında Wait seçilince uygulama onboarding ekranına geldi; AndroidRuntime hata çıktısı görülmedi. Onboarding görseli artifacts/validation/onboarding.png olarak incelendi. İleri2/5 ve Geç eylemleri çalıştı; ana sayfa Türkçe UI ağacında görüldü, otomatik bildirim izin istemi görülmedi. Bu gözlem tüm izin/reklam senaryolarının geçtiği anlamına gelmez. Pixel_7 emülatörü emulator-5554 açık bırakıldı; sonraki kontrol Ayarlar ekranıdır.

Bildirim runtime kontrolü: Ayarlar'da Bildirimleri Aç başlangıçta checked=false; explicit toggle Android permissioncontroller istemini açtı; Don't allow seçimi sonrasında aynı anahtar checked=false kaldı. artifacts/validation/notifications-denied.png kaydedildi. Onboarding'de otomatik prompt yoktu. Ağ tekrar politikası transient IO/timeout/HTTP408/429/5xx ile sınırlanıyor, expectSuccess=true bağlandı; yeni7test .tmp-network-check.log/session89098 ile doğrulanıyor. Yüksek kontrast global tema bağlantısı ve sistem fontScale'ın korunması geliştirmede; runtime APK henüz bu son ağ/tema değişikliklerini içermiyor.

Yüksek kontrast düzeltmesi: App highContrast StateFlow'u HudaQuranTheme'e aktarır; opt-in palet dönüşümü okunur metin rollerinde7:1 ve sınır rollerinde3:1 hedefler, mümkün değilse en yüksek siyah/beyaz kontrastını kullanır. Kapalı tercih aynı paleti korur; yüzey ve marka accent renkleri değişmez. App fontScale artık baseDensity.fontScale * textSize.scale ile cihazın büyük yazı tercihini korur. HighContrastColorsTest üç saf palet testi eklendi; alt ajan build/test çalıştırmadı, liderin güncel derleme/cihaz kontrolü bekleniyor. Ekranların hardcoded alpha metinleri için toplu kontrast garantisi verilmedi.

Ağ/erişilebilirlik son build: session13783 exit0; ortak test132/132 failures0/errors0, AndroidAPK veJS/Wasm aynı komutta başarılı. GüncelAPK emülatöre kuruldu. Sistem font_scale1.0->1.5 test edildi, artifacts/validation/system-font-150.png görüntüsü incelendi; metin ölçekleniyor ve scroll içerik korunuyor. Test finally bloğunda font_scale1.0 geri alındı. Alt navigasyonda AnaSayfa label kırpılması görüldü; düzeltme devam ediyor. Secret guard5davranıştesti/CI tracked-file kontrolü yeni testjob'a bağlandı; geçmiş/binarybüyükfile taraması garantisi yok, precommit hook aktivasyonu henüz yapılmadı.

HomeScreen son tur: prayer/reciter loading için25sn UI bütçesi, başarısızlıkta localized retry, refreshte içerik koruma ve konumverisi eşleşmesi; AppBottomNavigationBar büyükfont labelwrap/Role.Tab/48dp değişiklikleri kaynakta hazır, finalcompile bekliyor. Ruflo task_update task-1796795279280-rnjrd3 çağrısı policy-anchor-log-missing hatası verdi; görev durumunun sunucuda güncellendiği iddia edilmiyor, lokal çalışma kaydı bu dosyada sürdürülüyor.
