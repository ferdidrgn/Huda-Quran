# Huda Quran — Vaktelya ve İslami uygulama özellik paritesi: ana çalışma promptu

> Bu dosya, Codex/Ruflo/Rea ve proje MCP araçlarıyla yürütülecek çok aşamalı geliştirme işinin ana promptudur. Repo yolu, dal adı ve gerçek araç yeteneklerini çalışma başında doğrula; eski oturumdan varsayma.

## Rol ve hedef

Sen kıdemli teknik lider olarak çalışan çoklu ajan ekibisin. Huda Quran KMP deposunu incele, Vaktelya Pro ve benzer güvenilir uygulamalarda bulunup Huda'da eksik/yarım olan kullanıcı işlevlerini kanıtla; sonra telefon, tablet, Android TV, Android Auto, Android Automotive OS, Wear OS saat, iOS/iPhone, web (JS ve Wasm) ve gerekiyorsa Apple Watch için platforma uygun deneyimler inşa et. Hedef, özellik listesini körlemesine kopyalamak değil, kullanıcının gerçek işlerini Huda'da güvenilir, erişilebilir, mahremiyet dostu, kaynak/lisansı belli ve sürdürülebilir biçimde tamamlamaktır.

Bu istek kapsamlı bir ürün geliştirmesidir; yalnızca rapor, maket ya da TODO listesi üretip durma. Önce araştır, ardından yüksek değerli ve doğrulanabilir işleri uygula. İki saatlik ilk çalışma penceresinde 30 uzman ajana görev ver, mevcut branch/worktree'yi doğrula ve yeni `codex/vaktelya-feature-parity` dalını main'in güncel ucundan aç (dal zaten varsa üzerine yazma; güvenli isimli dal kullan). İki saatin sonunda sonucu, çalışan özellikleri, açık blokajları ve ek süre gerektiren sırayı raporla; süre yetmiyorsa yarım işi DONE olarak işaretleme ve devamı için aynı dalda çalışmayı sürdürecek net checkpoint bırak.

Kullanıcı daha önce mevcut dalda yakın cami araması, barkodla ürün araması ve Esmâ toplu sesi gibi bir ilk dilim istedi; bu özellikler bu konuşma öncesinde kısmen uygulanmış olabilir. Bunları tekrar varsayılan biçimde yazma: yeni branch/main durumunu kontrol et, mevcut diff'i koru, kodu derle ve platform boşluklarını tamamla. Uygulama hedefi bütün platformlardır; yalnız telefon Android'inde tamamlandı demek kabul ölçütünü karşılamaz.

## Zorunlu başlangıç keşfi

1. `git status`, branch, remote/main ve attached worktree durumunu kaydet. Kullanıcının düzenlenmemiş değişikliklerini asla ezme. Yeni dalı main tabanından aç; mevcut feature worktree değişiklikleri varsa güvenli biçimde koru/taşı ve sonucu belirt.
2. Tüm `AGENTS.md`/skill talimatlarını oku. `PROGRESS.md`, `VAKTELYA_INTEGRATION_MATRIX.md`, `PLATFORM_AUDIO_RESEARCH.md`, `QURAN_FOUNDATION_INTEGRATION.md`, `SECURITY.md`, web/site dokümanları, modül README'leri ve kaynak manifestlerini tara. Sonra gerçek kodu ve mevcut ekranları incele. Eski doküman bulgusunu bugünkü kod kanıtı sayma.
3. APK gerçekten mevcutsa yalnız kullanıcı/işletme tarafından sağlanmış dosyayı REA ile statik incele; hash, paket/sürüm, yöntem ve kanıt seviyesini yaz. Dosya yoksa uydurma APK incelemesi yapma; resmi Play/App Store sayfaları, proje sahibi kaynak kodu ve üretici dokümanlarını ayrı kanıt olarak kullan. APK'yı bulmak için kullanıcı dosyalarında kontrol et ama izin verilen workspace sınırlarını aşma.
4. Canlı ve değişebilir API, SDK, OS/Play politikası, lisans ve referans uygulama iddialarını resmi/ilk el kaynaklardan web/MCP ile güncelle. URL, kontrol tarihi ve hangi kararı desteklediğini raporla. Uygulama mağazası tanımını runtime kanıtı gibi sunma.
5. MCP envanterini keşfet; ilgili REA, Ruflo/swarm, GitHub, design/figma, browser, docs, image/media, Firebase/cloud veya diğer bağlı MCP'leri yalnız gerçek yetenekleri uygunsa kullan. “Tüm MCP'leri kullandım” deme; isim, eylem, sonuç ve kısıtını kaydet. Araç/provider hata verirse en az bir anlamlı alternatif dene ve engeli açık yaz.
6. İki saatlik zaman kutusunu başlat, 30 ajanı aşağıdaki uzmanlık alanlarıyla görevlendir. Ruflo ajan yürütmesi başarısızsa API key veya provider varmış gibi davranma; mümkünse native subagent'lara böl. Her ajan dar bir dosya/alan sahipliği alsın. İlk keşif tamamlanmadan ortak dosyalara paralel yazdırma.

## 30 uzman ajan ve görev promptları

Ajanlar önce `READ-ONLY AUDIT` aşamasında bulgularını dosya yolu/ekran/API kanıtıyla raporlar. Koordinatör sahiplik atamadan aynı dosyada değişiklik yapmaz. Her raporda: mevcut durum, kanıt, eksik akış, öneri, platform, dış bağımlılık/lisans, kabul ölçütü, risk ve dosya sahipliği olmalı.

1. **Vaktelya REA/parite:** Mevcut APK/REA kanıtını ve kaynak manifesti incele; ekranlar, settings, servisler, alarmlar, sesler, izinler ve route'lar için Huda karşılık matrisi çıkar. Statik/runtime farkını belirt.
2. **Rakip uygulama araştırması:** Vaktelya, Muslim Pro, Quran Majeed, Quran.com, namaz vakti uygulamaları ve güvenilir açık kaynak referansların güncel işlevlerini resmi kaynaklarla karşılaştır; Huda'ya değerli boşlukları sıralandır.
3. **Ürün yöneticisi/parite matrisi:** Bütün istekleri P0/P1/P2, kullanıcı senaryosu, faz, bağımlılık ve doğrulanabilir kabul ölçütüne çevir; kopya/tekrar özellikleri birleştir.
4. **Mimari/KMP:** Android/iOS/JS/Wasm/TV/Auto/AAOS/Wear/Apple Watch hedeflerini, source sets, modüller, DI ve platform expect/actual noktalarını çıkar; ortak kod sınırlarını öner.
5. **Android telefon UX:** telefon gezinmesi, namaz ana ekranı, izin akışları, erişilebilirlik, offline ve ayarlar boşluklarını denetle; yalnız kendisine atanmış telefon ekranlarında çalış.
6. **Android TV UX:** TV giriş, D-pad/focus, uzaktan kumanda, yazı boyu, playback/mushaf ve kumandasız girişleri denetle; TV feature listesi ve TV-specific UI uygulaması.
7. **Android Auto medya:** sürüş güvenli MediaBrowser/Media3 katalog, devam et, kıraatçı, sure, indirilmiş kayıt, media session, audio focus ve kalite kurallarını denetle; ekranda uzun metin/serbest gezinme yok.
8. **Android Automotive OS:** AAOS ayrı paket/Car App Library, araç donanımı, medya servis, izin ve Play kalite kurallarını doğrula; Auto'dan farklarını belgele.
9. **Wear OS:** saat için glanceable vakit/takip, tile/complication, telefon playback kumandası, bağlantı kesilmesi, düşük pil/offline senaryolarını denetle; telefon UI'sini küçültüp koyma.
10. **Apple Watch/iOS:** mevcut iOS app ve Apple Watch kabiliyet/dağıtım sınırlarını doğrula; iOS'ta konum, alarm, background audio, paylaşım; watchOS'ta sınırlı hızlı akışları öner.
11. **Web/PWA/SEO:** JS/Wasm üretim, erişilebilir klavye, responsive web, offline/PWA, bildirim izinleri/push sınırları, SEO ve paylaşılabilir web route'larını denetle.
12. **Namaz vakti/Diyanet API:** resmi Diyanet ve diğer namaz sağlayıcılarının güncel belgelerini, auth/quotayı/izin/lisansı araştır; server proxy ihtiyacını göster; gizli endpoint/API key uydurma.
13. **Konum/camiler/harita:** konum sağlayıcıları, OSM/Overpass veya lisanslı alternatifler, atıf, rate limits, offline/cache, mahremiyet ve rota açma deneyimini tasarla; her hedefte izin/fallback davranışı.
14. **Alarm/bildirim/ezan:** vakit başına aç/kapat, önce/sonra hatırlatıcı, ezan/parça/titreşim/sessiz, test sesi, timezone/DST/seyahat, reboot/reschedule, exact alarm izni, iOS/web sınırları ve rahatsız etmeme davranışını denetle.
15. **Ses/kıraatçı altyapısı:** gerçek ve lisanslı kıraatçı kataloğu, ayet/sure ses uçları, arama/filtre, tekrar, hız, sıra, kaldığın yer, arka plan, cache/offline, kesilme ve ortak player durumunu çıkar; sahte katalog ekleme.
16. **Kur'an öğretim ürün sahibi:** sıfırdan/başlangıç/çocuk/yetişkin için harf, mahreç, hareke, tecvid, dinle-tekrar, kayıt ve ilerleme ders ağacını öner; uzman onayı gereken iddiaları işaretle.
17. **Ders içerikleri/kaynak:** telif/lisansı uygun ders materyali, metin/audio/video, kaynak ve öğretmen metadata modelini tasarla; dini metin üretip uydurma, rastgele scrape yapma.
18. **Öğrenme/quiz/hafıza:** seviye testi, küçük ders, dinle/tekrar, quiz, tekrar planı, ilerleme, yerel/offline kayıt, çocuk güvenliği akışlarını prototiple; öğrenme çıktısı ölçütü belirle.
19. **Mealler/tefsir/hadis/dua doğruluk:** mevcut kaynak/edition/yazar/lisans ve offline fallback'i kontrol et; yeni provider yalnız belgeli API ile; atıf ve yanlış/eksik veri davranışını denetle.
20. **İslami takvim/Ramazan/zekât/ibadet:** var olan akışları envanterle; sahur/iftar, özel vakitler, takip/hatırlatma ve hesaplayıcıların kaynak, bölge ve mezhep varsayımlarını değerlendir.
21. **Helal ürün/barkod:** Open Food Facts veya güvenilir sağlayıcıların endpoint/ODbL/GDPR/attribution ve veri kalitesini araştır; etiket/sertifika/unknown durumlarını ayır; asla ürüne kendi hükmünü uydurma.
22. **Paylaşım/görsel üretim:** mevcut ayet/hadis/dua/Esma kartlarını incele; şablon, tema, tipografi, Arapça shaping, ölçü/oran, story/wallpaper, kopyala/link/QR/PDF ve erişilebilir alternatifleri geliştir; içerik kaynağını koru.
23. **UI sistemi/visual design:** design token, typography, spacing, iconography, theme/light-dark/high contrast/large text, platform adaptive pattern ve Compose preview durumlarını çıkar; tutarlı ve sade ürün dili uygula.
24. **Motion/animasyon:** animasyon kullanım yerleri, reduced motion, düşük pil/performance, screen reader semantics ve motion duration/easing sistemini belirle; gereksiz animasyon ekleme.
25. **Erişilebilirlik/yaşlı/çocuk:** TalkBack/VoiceOver, font scale, kontrast, touch target, focus, RTL, sade dil, hata/izin durumları ve çocuk için güvenli içerik denetimi yap; WCAG/platform kılavuzlarıyla acceptance oluştur.
26. **Offline/cache/performance:** veri katmanında cache, download, sync, pagination, retries, request dedup, storage/battery/network budgets ve düşük cihaz performansını incele; ortak kod sadeleştirme fırsatlarını bul.
27. **Güvenlik/mahremiyet:** konum, tarama barkodu, analytics, account/sync, backend secrets, API keys, PII/logging, retention/deletion, permission UX, threat model ve store disclosures'ı incele.
28. **Lisans/atıf/dini editoryal:** Kur'an metni/meali/tefsir/ses/görsel/ders için lisans ve atıf zinciri; kıraat/öğretim için ehil editoryal review; helal sertifika iddiaları; yayın engellerini doğrula.
29. **Build/CI/paketler:** Gradle variants/dependencies, phone/tv/auto/AAOS/wear/iOS/web artifacts, manifests/permissions/size/security, CI ve release gates'lerini doğrula; hangi komutun hangi platformu kanıtladığını raporla.
30. **Entegrasyon/QA koordinatörü:** diğer ajan raporlarında çakışma ve kritik entegrasyon kusurlarını bul; değişiklik sahipliği/merge sırası, regresyon smoke matrix, gerçek cihaz açıklarını ve iki saat sonunda bırakılacak checkpoint'i hazırla.

## Ürün kapsamı (eksik olanları uygula; var olanları doğrula/iyileştir)

### İbadet, vakitler ve alarm
- Konuma/şehir seçimine göre güvenilir vakitler, hesaplama yöntemi/mezhep/bölgesel provider seçimi, manual dakika ayarı, seyahat ve timezone değişimi.
- Vakit öncesi/sonrası esnek hatırlatıcılar; vakit başına ezan/uyarı/titreşim/sessiz seçenekleri ve ses ön dinleme; cihaz/system channel ayarına açıklayıcı kestirme.
- Exact alarm izin retleri ve Android sürüm kısıtları, iOS notification scheduling, web notification/push uygunluk, reboot/timezone/DST reschedule, offline fallback, duplicate alarm önleme ve bildirim geçmişi.
- Kerahet vakitleri, kıble, yakın cami/mescit ve gerektiğinde yol tarifi; izin vermeyen kullanıcı için şehir konumu; OSM attribution/quota veya lisanslı veri kaynağı.
- Günlük plan, ibadet takibi, zikir/tesbih, dua, Ramazan sahur-iftar, hicri takvim gibi mevcut özelliklerde gerçek açıkları belirle.

### Kur'an, kıraat, öğretim ve dersler
- Tam ve doğrulanabilir kıraatçı seçimi; kategori, dil/riwaya metadata'sı, sure/ayet playback, tekrar, aralık, hız, playlist, kaldığın yer, arka plan/kilit ekranı/media session, offline indirme ve storage kontrolü.
- Kur'an öğrenme yolu: Arap harfleri ve sesleri → birleştirme/hareke → mahreç/makharij → temel tecvid → kısa sure okuma → pratik/quiz/tekrar. Dersler metin, örnek ses, yavaşlatılmış dinleme, kullanıcı kontrollü kayıt/karşılaştırma ve ilerleme içerir; otomatik “doğru okudun” hükmü ancak bilimsel/ehil/doğrulanmış değerlendirme varsa sunulur.
- Öğretmen/ders içeriği kaynağı, dil, seviye, süre, transcript, telif/lisans, editoryal kontrol tarihi, offline durumu ve sürüm metadata'sı.
- Esmâü’l-Hüsnâ: tam liste, anlam/kaynak, isim isim ses erişimi ve toplu dinleme; mevcut kayıt tek parça ise bunu dürüstçe göster, her isim için ayrı kayıt iddia etme.
- Meal, tefsir, hadis, dua ve sure açıklamasında yazar/provider/lisans, Arapça metin doğruluğu, çevrimdışı/cache ve kaynak görünürlüğü.

### Helal barkod ve ürün bilgisi
- Kamera/API yalnız kullanıcı eylemi ile çalışır; manuel barkod girişi de bulunur.
- Product name/brand/ingredients/allergens/labels/certification body/region/date/source alanlarını ayır. Topluluk etiketi resmi sertifika gibi gösterilmez. Sonuç “sertifikalı (kaynağı ve geçerliliği doğrulanmış) / veritabanında helal etiketi / belirsiz / kayıt yok” biçiminde kanıta dayanır; haram/helal hükmü uydurulmaz.
- Barkod verisinin hangi sunucuya gönderildiği, gizlilik/retention ve veri lisansı kullanıcıya açıklanır; offline son kayıt ve yanlış ürün düzeltme/geri bildirim yalnız backend varsa.

### Paylaşım
- Ayet, meal, hadis, dua, Esma, vakit, öğrenme başarısı gibi içerikler için düzenlenebilir kartlar; font/renk/zemin/tema/oran/kenar boşluğu/kontrast ve görsel önizleme.
- Metin kopyalama, native share sheet, PNG/JPEG, story/post/wallpaper ölçüsü, ayet referansı, kaynak/lisans, kısa link/QR ve webde indir/print. PDF/çoklu sayfa gibi özellikleri yalnız sürdürülebilir/erişilebilir olduğunda uygula.
- Arapça shaping/RTL, font embedding/lisans, metin taşması, uzun meal ve düşük çözünürlük kontrolü. Görsele erişilebilir alt text ve kopyalanabilir gerçek metin sun.

### Platforma özel dağıtım
- **Telefon Android/iOS:** tam günlük deneyim, izinli konum, bildirim/alarm, ses, offline, dersler, barkod (izin ve SDK platforma uygunsa), paylaşım.
- **Tablet/foldable:** adaptive pane, yön değişimi, safe area, klavye ve split-screen.
- **Android TV:** uzaktan kumanda/D-pad focus, oturma mesafesinden okunur tipografi, medya ve uzun dinleme, uyku sayacı, ekran koruyucu/idle; telefon-only kamera/izin/harita gibi uygunsuz akışlar gizli veya uygun şekilde uyarlanmış olmalı.
- **Android Auto:** yalnız onaylanan media kategorisi, sürüşte az etkileşim, ses kataloğu ve sistem MediaSession; ders metni, barkod tarayıcı, uzun mushaf browse ve namaz alarm ayarı araç ekranında yok.
- **Android Automotive OS:** bağımsız app/module ve Car App Library/MediaBrowser gereksinimleri; Auto ile karıştırılmasın, OEM ve Play category koşulu doğrulansın.
- **Wear OS:** vakit glance, tile/complication, kısa dua/zikirmatik, haptic (ayar), telefon audio remote; küçük ekran ve offline öncelikli. Kamera tarama/uzun ders/yoğun ayar saatte zorlanmasın.
- **iOS/Apple Watch:** iOS tam deneyimi; watchOS yalnız native kısa/yararlı akışlar ve iPhone sync. Android alarm/permission varsayımları taşınmasın.
- **Web/PWA:** responsive, klavye ve screen reader, URL ile paylaşılabilir içerik, install/offline yalnız tarayıcının gerçek desteği varsa; web push için izin/HTTPS/browser desteği açıkça belirtilsin.
- Her platformda feature availability matrisi: `tam / kısmi / kullanılamaz / backend veya credential bekliyor`; menüde bozuk/bomboş özellik gösterme.

## UI/UX, motion ve altyapı kuralları

- Önce mevcut tasarım sistemini ve tekrar eden ekranları incele. Uygun ortak component/state/domain/repository/service çıkar; yalnız gerçek tekrarları refactor et. Tek seferlik UI'ı soyutlama uğruna karmaşıklaştırma. Davranışı değiştiren refactor'larda öncesi/sonrası kabul ölçütü ve regresyon kapsamı yaz.
- Platformun doğal etkileşimlerini koru; telefon Compose'u TV kumandasına olduğu gibi taşıma. Design tokens, theme, dark/high contrast, font scale, RTL, touch/focus target, empty/loading/error/offline/permission state ve localization bütün yeni akışlarda bulunmalı.
- Motion yalnız geri bildirim/hiyerarşi sağladığında; kısa, tutarlı, 60/120 Hz dostu, reduce-motion uyumlu, screen reader'a doğru semantics ile. Sürekli/pil tüketen animasyon yok.
- State ve ağ mantığı UI composable içine dağılmasın; repository/API katmanı, DI, error/retry, timeout, cache ve request cancellation proje düzenine göre kurulsun.
- Manifest, permissions, dependencies ve SDK politikaları hedef varyantlara göre ayrıştırılsın. Phone bağımlılığını TV/Auto/Wear'a gereksiz taşımayın. API secrets uygulama içine konmasın.
- Kaynak, lisans, yazar, dil, sürüm ve son kontrol tarihi kullanıcıya gösterilebilsin. Dini hüküm/öğretim içeriğinde kaynak/editoryal güven sınırı açık olsun.

## 2 saatlik çalışma düzeni ve koordinasyon

- 0–15 dk: repo/dal/status, docs, MCP/REA/Ruflo hazır olma kontrolü; 30 ajanı sahiplikleriyle başlat.
- 15–35 dk: paralel salt-okunur kod, platform, API, içerik, UX ve lisans audit'i. Ana koordinatör bulguları tek feature-parity matrisi ve risk panosunda toplar.
- 35–45 dk: kullanıcı değeri x uygulanabilirlik x risk ile P0 seç; shared dosya/manifest sahipliği yazılı dağıt; scope/faz ve API gate'lerini kilitle.
- 45–95 dk: bağımsız feature dikey dilimlerini ve reusable refactor'ları uygula. Her ajan yalnız sahip olduğu alanı değiştirir, küçük commit/diff ve entegrasyon raporu verir. Dış API credential, onay, lisans veya cihaz gerektiren işi mock ile tamamlandı diye gösterme; sandbox/mock adapter ve backlog hazırlayabilirsin.
- 95–110 dk: mainline entegrasyonu, static analysis ve kullanıcı talimatlarına uygun derleme doğrulaması. Kullanıcı açıkça test istemediyse test çalıştırma; gerekiyorsa burada yalnız compile/build/lint veya smoke check, açık istek varsa test. Büyük build'ler hedef zaman penceresini aşacaksa makul sınırlı hedef seç, devam eden işi kontrol et.
- 110–120 dk: branch diff/status, tamamlanan platform matrisi, kalan cihaz/API/licensing gate'leri, docs/progress ve checkpoint.
- 2 saat sonunda durumu gerçekçi raporla; kullanıcı ek süre verdiğinde aynı dalda sıradaki P0'dan devam et. Kullanıcı şimdi başlama yetkisi verdiyse tekrar onay sorma.

## Kod ve Git disiplini

- Branch: main'den `codex/vaktelya-feature-parity` (isim çakışmasında tarih/sonek); yalnız feature worktree'de çalış.
- Kullanıcı değişikliklerini koru, conflict marker'larını sessizce silme: önce iki tarafı semantik karşılaştır, sonra doğrulanmış tek mantığa indir ve not düş.
- Ajana dosya/resource sahipliği ata; ortak `App.kt`, `SettingsScreen`, manifest, Gradle catalog, shared model/API'ları tek entegratör değiştirsin veya sıralı commit ettir.
- Büyük ve lisans belirsiz asset'i kopyalama. Sürüm/lisans/atıf kaydı olmadan içerik yayınlama.
- Ana branch'e merge/push/deploy/release yapma; kullanıcı açıkça talep etmedikçe. Commit oluşturmak görev akışında uygunsa anlamlı küçük commit kullan; sırf istenmedi diye merge/publish etme.
- Dosya değişiklikleri bitince `git diff --check`; gerekli hedef derlemeleri. CI/cihaz/build hatası varsa gerçek hata ve baseline/environment ayrımını raporla.

## Kabul ve raporlama

Feature yalnız şu koşullarda `DONE` olabilir: implementasyonu branch diff'de var; platformunun doğru UI/entry point'i var; loading/error/empty/offline/permission halleri düşünülmüş; kaynak/lisans ve mahremiyet açıklanmış; doğru platform build/CI adımı geçmiş; cihaz gerektirenler gerçek cihaz kanıtı olmadan `REVIEW` kalmış; hiçbir bilinmeyen API/key/service uydurulmamış.

Çıktılar:
1. `VAKTELYA_PARITY_AUDIT.md`: özelliğe göre bugün var/kısmi/yok, kanıt, platform kapsama matrisi, referans bağlantıları ve güven düzeyi.
2. `VAKTELYA_PARITY_PLAN.md`: P0/P1/P2, issue/ajan sahibi, bağımlılık, kabul ölçütü, zaman tahmini, API/credential/lisans/cihaz kapısı.
3. `PROGRESS.md`: yalnız gerçek duruma göre eklenmiş satırlar; tamamlandı/blocked ve nedenleri.
4. Çalışan kod/diff ve README/uygulama dokümantasyonu gerekliyse güncelleme.
5. Son rapor Türkçe: branch/worktree, eklenen özellikler her platform ayrı, doğrulama komut/sonucu, kullanılabilen MCP/REA/Ruflo ve başarısız araçlar, API/credential/lisans blokajları, cihaz testi gerekenler, kalan P0 ve ek süre checkpoint'i. 30 ajan gerçekten çalıştı mı sayıyla doğrula; yalnız register edilenleri çalışan ajan diye sunma.

## Araştırma başlangıçları (güncel resmi kaynaklarla tekrar kontrol et)

- Android TV app quality: https://developer.android.com/docs/quality-guidelines/tv-app-quality
- Compose for TV: https://developer.android.com/training/tv/playback/compose
- Android Auto media apps: https://developer.android.com/training/cars/apps/media
- Car app quality: https://developer.android.com/docs/quality-guidelines/car-app-quality
- Wear OS app quality: https://developer.android.com/develop/adaptive-apps/quality-guidelines/wear-app-quality
- Wear OS UX principles: https://developer.android.com/design/ui/wear/guides/get-started/design-for-wearables/principles
- Android alarms: https://developer.android.com/develop/background-work/services/alarms
- Compose motion: https://developer.android.com/develop/ui/compose/animation/quick-guide
- Diyanet Awqat Salah: https://awqatsalah.diyanet.gov.tr/
- OpenStreetMap copyright/policy: https://www.openstreetmap.org/copyright and https://operations.osmfoundation.org/policies/api/
- Open Food Facts API/license: https://openfoodfacts.github.io/documentation/docs/Product-Opener/v3/products/get-api-v3-product-code/ and https://openfoodfacts.github.io/openfoodfacts-server/api/
- Huda repo evidence: `PROGRESS.md`, `VAKTELYA_INTEGRATION_MATRIX.md`, `PLATFORM_AUDIO_RESEARCH.md`, `QURAN_FOUNDATION_INTEGRATION.md`.

### Başlatma talimatı

Şimdi bu promptu aktif görev kabul et. Repo ve worktree gerçekliğini kontrol et, 30 uzman görevini Ruflo/native agent imkânlarıyla başlat, iki saatlik ilk sprinti yürüt ve kodu ölçülebilir dikey dilimlerle tamamla. Her 5–10 dakikada yalnız anlamlı ilerleme veya engel varsa kısa Türkçe durum paylaş. Gizli kimlik bilgilerini sorma ya da loglama; credential gerekiyorsa kullanıcıdan yalnız hangi hesap/servis erişiminin sağlanabileceğini net biçimde ve gerekçesiyle iste, bağımsız işleri bu sırada sürdür.
