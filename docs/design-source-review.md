# Huda Quran: animasyon ve sanat tasarım incelemesi

İnceleme tarihi: 9 Aralık 2026. İlk taramada boş çalışma klasörü görülmüş, daha sonra gerçek KMP kaynakları bulunup ayrı çalışma dalında geliştirilmiştir. Bu belge tasarım ilkelerini kaydeder; uygulanan değişiklik ve çalıştırma kanıtı için docs/validation-state.md esas alınmalıdır. Aşağıdaki ekran şablonları tek başına uygulama veya performans doğrulaması değildir.

## Kaynaklar ve doğrulama

| Kaynak | Doğrulanan durum | Kullanım kararı |
| --- | --- | --- |
| [Emil Kowalski skills](https://github.com/emilkowalski/skills) | Depo ve [MIT lisansı](https://raw.githubusercontent.com/emilkowalski/skills/main/LICENSE) erişilebilir. Yerel `emil-animate` ve `emil-animation-performance` mevcut. | Hareketin amacı, kesilebilir etkileşim ve cihaz üzerinde ölçüm ilkeleri. Web API örneklerini mobil koda doğrudan taşımayın. |
| [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill) | Depo ve [MIT lisansı](https://raw.githubusercontent.com/nextlevelbuilder/ui-ux-pro-max-skill/main/LICENSE) erişilebilir. Yerel `ui-ux-pro-max` mevcut. | Erişilebilirlik, tutarlı tasarım tokenları ve Flutter rehberliği. Compose API desteği ayrıca doğrulanmalı. |
| [KMP glassmorphism](https://github.com/Aks-4125/kmp-glassmorphism-skill) | Depo ve kök `SKILL.md` okundu. GitHub sayfası MIT gösteriyor; doğrudan LICENSE isteği araç hatası verdi. Kök listede yalnızca screenshots ve üç dosya görünüyor. | Skillin atıf yaptığı `assets/`, `references/`, `examples/` dosyalarının varlığı doğrulanamadı. Hazır, derlenebilir bileşen paketi olarak kabul etmeyin; tasarım referansı olarak kullanın. |

Bu dosya bağımsız bir tasarım sentezidir; üçüncü taraf becerilerin tam kopyası değildir. İleride kaynak dosyalar kopyalanırsa ilgili telif ve lisans bildirimlerini koruyun. Güncel dal okumaları commit sabitlemesi sağlamaz; kurulacak sürüm için commit ve lisans kaydı ayrıca tutulmalı.

Yerel incelenen beceriler: `mobile-design`, `frontend-design`, `ui-ux-pro-max`, `better-motion`, `emil-animate`, `emil-animation-performance`. UI UX Pro Max tasarım sistemi komutu denendi; WindowsApps `python.exe` çalışmadığı için öneri üretilemedi. Bu durum uygulama testi sonucu değildir.

## Ortak tasarım kararı

Dokunmaya uygun, içerik hiyerarşisi belirgin, hareketle geri bildirim veren ve gerçek cihazda akıcı bir mobil deneyim hedeflenir. Mevcut animasyonlar envantere alınarak korunur; tekrarlayan efektler tutarlı bir hareket diline uyarlanır. Her sayfanın ana etkileşimi hareketli olur; sürekli hareket okuma yüzeyinden uzak tutulur. Hareketi azaltma tercihi için aynı işlevin daha sakin varyantı sunulur.

Flutter, Jetpack Compose ve Compose Multiplatform ayrı uygulama yollarıdır. Proje manifesti görülmeden teknoloji seçilmez veya yeni bir uygulama çatısı oluşturulmaz. `senior-frontend` gibi web odaklı yönergeler; tipografi, bileşen ayrımı ve görsel hiyerarşi açısından kullanılır; DOM/CSS uygulamaları mobil koda karıştırılmaz.

## Sanat yönü: tezhipten dijital okumaya

Amaç, Kur'an okuma ve dinlemeyi destekleyen İslami geometrik düzen, tezhip ayrıntısı ve hat sanatından esinlenen bir kimliktir. Öneri olarak gece laciverdi, mürekkep, lapis, kâğıt ve kontrollü altın vurguları kullanın. Kesin palet mevcut markayı ve kontrast ölçümünü gördükten sonra seçilir. Altın ince süsleme ve seçim göstergesinde kullanılabilir; düşük kontrastlı gövde metni rengi yapılmaz.

Ayet metni gerçek Unicode metin olmalı; AI ile üretilen görselin içine yazılmış ayet kullanılmamalı. Arapça harekeler, durak işaretleri ve satır yüksekliği lisanslı bir mushaf yazı tipiyle kontrol edilmeli. Türkçe açıklama ve Arapça metin kendi yönünde okunmalı. Hat veya geometrik desen süslemeleri ayetin arkasında hareket etmemeli. Dekoratif motifler ekran okuyucudan gizlenmeli.

Kaynakça yüzeyinin ana akışı karmaşıklaştırması azaltılabilir; ayet, meal ve tefsirin kaynağı içerik ayrıntısında ulaşılabilir kalmalı. Nüzul sebebi, Mekki/Medeni bilgisi ve tefsir açıklaması birbirinden ayrılmalı. Kayıtlı bir rivayet bulunmadığında AI tarihsel olay üretmemeli.

## Platforma göre uygulama

| Alan | Flutter yolu | Jetpack Compose / KMP yolu |
| --- | --- | --- |
| Basit durum geçişi | AnimatedSwitcher, AnimatedOpacity veya mevcut hareket altyapısı | AnimatedContent, AnimatedVisibility, animate*AsState |
| Kesilebilir sürükleme | Mevcut gesture yapısı ve denetimli AnimationController; dispose yaşam döngüsü | Animatable ve mevcut gesture/state yapısı; coroutine iptali |
| Liste | ListView.builder / sliver ve içerik kimliğine bağlı key | LazyColumn / LazyGrid ve kararlı içerik key'i |
| Düşük maliyetli hareket | Transform; AnimatedBuilder içinde sabit child; repaint etkisini ölçme | graphicsLayer; değişen değeri uygun çizim/yerleşim fazında okuma; recomposition ölçümü |
| Erişilebilirlik | Semantics, metin ölçeği, platform hareket tercihi | semantics, içerik açıklamaları, metin ölçeği ve platform hareket tercihi |
| Platform servisleri | Mevcut plugin/servis katmanı | KMP ortak sözleşme + platform uygulaması; Android sınıflarını commonMain'e taşımama |
| Cam yüzey | Sınırlı alanlarda; blur maliyetini profil ile ölçme | Desteklenen hedefte; transparan pencere ile backdrop blur'u aynı kabul etmeme |

API adları bir uygulama yönüdür; bağımlılık sürümleri ve desteklenen hedefler gerçek projede doğrulanmalı. Tasarım için iki teknolojiyi aynı projeye eklemeyin.

## Sayfa şablonları ve hareket sözleşmesi

| Sayfa/akış | Ana düzen | Etkileşim ve hareket |
| --- | --- | --- |
| Ana sayfa | Okumaya devam et, son dinleme, günlük kısa keşif | Tek sahneli geometrik açılış; devam kartından okuyucuya anlamlı geçiş |
| Sure ve arama listesi | Okunabilir satırlar, tek arama, açılır filtreler | Filtre göstergesi geçişi; sonuç sayacı güncellemesi; her tuşta toplu satır animasyonu yok |
| Ayet okuyucu | Ayet ve meal öncelikli; ikincil işlemler ayrıntı panelinde | Kaydetme geri bildirimi; seçilen ayete geçiş; ayet metnini esnetmeden panel açılması |
| Açıklama / bağlam | Açıklama, nüzul bilgisi, kaynak ayrıntısı | Katlanabilir bölümler ve bölüm geçişi; eksik veri için anlaşılır durum |
| Kıraatçı / oynatıcı | Aranabilir liste, rivayet ve mevcut kayıtlar | Mini oynatıcıdan tam oynatıcıya geçiş; gerçek oynatma durumuyla eşleşen ilerleme |
| İndirmeler | Boyut, durum, duraklatma/devam | Gerçek byte ilerlemesine bağlı gösterge; işlem onayı |
| Ayarlar | Okuma, görünüm, bildirim, gizlilik grupları | Tema önizlemesi, seçili durum geçişi; sade hareket seçeneği |

Bu şablonlar uygulamadaki gerçek rotalarla eşleştirilecek tasarım önerileridir. Henüz uygulanmış ekranlar değildir. Sahte dalga formu, sahte indirme ilerlemesi veya sahte AI yanıtı üretmeyin. AI özelliği varsa doğrulanmış kaynak getirme, açık yanıt durumu ve iptal imkânı tasarlayın.

## Ölçülebilir kabul kriterleri

- Önce var olan ekran ve animasyon envanteri çıkarılır. Her değişiklikte önce/sonra kayıt tutulur; animasyonun kaldırılmadığı ve işlevin korunduğu incelenir.
- Basış geri bildirimi için 100–160 ms, küçük durum değişimi için 150–250 ms, sayfa/panel geçişi için 250–400 ms başlangıç aralıkları önerilir. Gerçek cihazda hareketin mesafesine göre ayarlanır. Kullanıcının ikinci dokunuşu hareket bitene kadar kilitlenmez.
- 60 Hz cihaz için 16,7 ms; 120 Hz için 8,3 ms kare bütçesi referans alınır. Temsilî orta sınıf cihazda profil/release derlemesinde 30 saniye kaydırma ve 10 kez panel aç/kapat senaryosu kaydedilir. Yavaş kare oranı, p95 kare zamanı ve ölçülen cihaz rapora yazılır; ölçülmeden “60/120 FPS” iddiası yapılmaz.
- Arka plana geçen ekranda dekoratif döngüler ve ekran dışında kalan liste animasyonları durur. Uygulamaya dönünce çoğalan ticker/coroutine veya dinleyici oluşmaz.
- Geri, iptal ve art arda hızlı dokunma senaryolarında takılı panel, çift navigasyon veya yanlış seçili durum oluşmaz. Uzun listelerde ve uzun Türkçe/Arapça metinlerde kontrol tekrarlanır.
- Android'de en az 48 dp; iOS'ta en az 44 pt dokunma alanı hedeflenir. Normal metin kontrastı en az 4,5:1; büyük metin ve anlamlı arayüz sınırları uygun 3:1 eşiğinde değerlendirilir. Gerçek cam yüzey arkasındaki olası renklerle de ölçülür.
- %200 metin ölçeği, RTL/LTR karışık içerik, açık/koyu tema ve ekran okuyucuda ana görevler tamamlanır. Hareketi azaltma seçeneğinde işlev, seçili durum ve geri bildirim kaybolmaz.
- Kullanıcıya “API yok”, anahtar eksik, URL, exception veya stack trace gösterilmez. “İçerik şu an yüklenemedi. Yeniden dene.” gibi duruma uygun açıklama ve eylem sunulur; mevcut önbellek varsa korunur.
- Reklam kartı açıkça reklam olarak etiketlenir. Ayet eylemleri ve oynatıcı kontrollerinden ayrılır; hareketle reklamın parmak altına taşınması veya yüklenince içerik sıçraması oluşmaz. Kesin yerleşim ve sıklık reklam politikası incelemesinde belirlenir.

## Kaynak kodu geldiğinde teslim kanıtı

Her değiştirilen rota için ekran kaydı/görüntüsü, kullanılan hareket tokenı, yükleniyor/boş/hata/çevrimdışı durumları, erişilebilirlik kontrolü ve çalıştırılan derleme/test sonuçları kaydedilmeli. Kontrol edilemeyen hedef açıkça “çalıştırılmadı” olarak yazılmalı.


## Ek kaynak kontrolü

- https://www.claudemarketplace.net/skills/microinteractions sayfası erişildi; tetikleyici, kurallar, geri bildirim ve döngü ayrımı incelendi. Tam skill kopyalanmadı; lisans/doğrudan kaynak sürümü sabitlenmeden kurulmuş sayılmaz.
- https://mcpmarket.com/tools/skills/glassmorphism-design-system-1 web aracıyla erişilemedi. İçeriği incelenmiş veya kurulmuş sayılmaz.
- https://github.com/firdaus1453/kmp-skill depo yapısı doğrulandı; .agent/skills/kmp-cmp-app-builder ve çok modüllü KMP rehberliği mevcut. Yerel kmp-cmp-app-builder zaten katalogda bulunuyordu; sırf ad benzerliği güncel upstream dosyalarının birebir kurulduğunu kanıtlamaz.
- Flutter ve Compose sanat/hareket sentezleri bu projede .agents/skills altında, kullanıcı genelinde .codex/skills altında ayrı skill olarak bulunur. Bunlar üçüncü taraf paketlerin birebir kopyası değildir.
