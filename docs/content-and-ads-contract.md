# Huda Quran — içerik ve reklam uygulama sözleşmesi

İnceleme: 9 Aralık 2026. İlk incelemede açık klasör boştu; gerçek uygulama daha sonra izole çalışma ağacında bulundu. Bu belge araştırma ve hedef davranış sözleşmesidir. Reklam koduna UMP kapısı, demo/üretim opt-in ayrımı, abonelikte envanter temizliği ve kısa liste/geçiş reklamı sınırları eklendi. Hesap ayarları ve fiziksel cihazdaki çalışma zamanı henüz doğrulanmadı.

## 1. Reklam ortamları

| Ortam | Kimlik ve davranış |
| --- | --- |
| Debug, profil ve otomatik UI testleri | Platforma ve formata uygun Google demo reklam birimleri; uygulama tarafında `adsMode=test` |
| Internal/closed/TestFlight test paketi | Release optimizasyonlarıyla derlenir ancak ayrı test flavor/konfigürasyonu kullanır; canlı reklam varsayılan değildir |
| Üretim | Yayın hesabından gelen gerçek App ID ve Ad Unit ID; eksik veya tutarsız yapılandırmada reklam isteği kapalı |

`release` tek başına canlı reklam izni değildir. Ortam seçimi derleme varyantında açık olmalı; uzaktan ayar test paketini üretime çevirememelidir. AdMob App ID ile reklam birimi kimliği ayrı alanlardır. Üretim yayın kontrolü demo kimliklerini, eksik kimlikleri ve test flavor'ını yakalar. Üretim reklamının sahibi veya test otomasyonu canlı reklama tıklamaz. Google demo birimleri veya kayıtlı test cihazları kullanılabilir; mediation ağlarının test modu ayrıca doğrulanır. Bu ayrım geçersiz trafik riskini azaltır, hesap güvenliği garantisi vermez. [Google test reklamları](https://developers.google.com/admob/flutter/test-ads), [geçersiz trafik tanımı](https://support.google.com/admob/answer/3342054?hl=en).

## 2. Rıza ve reklam yaşam döngüsü

Her açılışta UMP rıza durumu güncellenir, gerekiyorsa form gösterilir ve reklam isteğinden önce `canRequestAds()` kontrol edilir. Gerekli olduğunda ayarlarda erişilebilir gizlilik tercihleri girişi sunulur. Kendi sakladığımız bir `consent=true` değeri UMP yerine kullanılamaz. Aynı açılıştaki birden fazla callback yalnızca bir reklam başlatma akışını tetiklemelidir. [Flutter UMP](https://developers.google.com/admob/flutter/privacy).

Proje kararı: reklam kaldırma hakkı çözümlenene kadar reklam göstermeme; aktif hak, uzaktan kapatma veya uygun olmayan rıza durumu reklam slotlarını kaldırır ve eldeki reklam nesnelerini dispose/destroy eder. Hak değişimi sırasında geç kalan yükleme callback'i yeniden reklam takamaz. Hata veya reklam doluluğu olmaması uygulamayı engellemez, boş büyük kutu bırakmaz. Okuma geçmişi, tefsir aramaları ve dinî tercihler reklam hedefleme parametrelerine eklenmez.

## 3. Ölçülü yerleşim ve yanlış tıklamayı önleme

Aşağıdaki aralıklar Huda Quran ürün önerisidir; Google'ın zorunlu 5/10 kuralı değildir:

- Varsayılan: her 10 gerçek içerik öğesinden sonra bir native slot; listenin sonunda tek başına reklam bırakma. Örneğin 9 içerikte reklam yok, 11 içerikte 10. öğeden sonra bir slot.
- 5 öğe seçeneği yalnızca yeterince uzun, yoğun keşif listesinde; uzaktan ayarla 5 veya 10 seçilebilir, diğer değerler 10'a döner. Bir ekranda aynı anda birden fazla reklam görünmeyecek yerleşim kontrolü gerekir.
- Arama sonuçları azaldığında aralık gerçek sonuç sayısından hesaplanır; reklam satırları içerik sayılmaz. Sayfalama, sıralama ve recomposition/rebuild aynı slota tekrar tekrar istek başlatmaz. Slot anahtarı içerik sınırına bağlı sabittir.
- Âyet metninin ortası, tefsir paragrafı, oynatıcı kontrolleri, namaz/kıble eylemleri, izin ve satın alma akışları reklam alanı değildir. Bu alanlarda “her sayfaya reklam” isteği bağlamsal olarak değerlendirilir; akış dışındaki uygun keşif bölümünde yer ayrılır.
- Native kart marka tipografisi ve boşluk düzenine uyabilir fakat belirgin “Reklam” etiketi ve AdChoices taşır; âyet/içerik kartı gibi anlaşılacak biçimde gizlenmez. Tıklama ve gösterim SDK tarafından yönetilir; özel gesture ile tıklama çoğaltılmaz. [Google native gösterimi ve Compose desteği](https://developers.google.com/admob/android/native/advanced).
- Reklam dokunma hedefinin altına sonradan kaymaz; geç yüklemede kullanıcı eyleminin konumunu değiştirme. Yüklenmiş reklama dekoratif parıltı, titreşim, sahte bildirim, hareketli tıklama çağrısı ekleme. Mevcut uygulama animasyonları korunurken reklam alanı sabit tutulur.
- Önerilen başlangıç: interstitial varsayılan kapalı; açılırsa yalnızca doğal görev sonu ve en az 180 saniye aralık, oturumda en fazla 2. Bunlar ürün limitleridir; gösterim sayacı yalnız başarılı gösterimde artar. Açılış, geri tuşu, her sûre/âyet değişimi veya ses oynatma arasında gösterilmez.

## 4. İçerik modeli ve kaynak doğruluğu

Âyet detayında Arapça metin, seçilmiş meal ve “Anlamı keşfet” paneli yer alır. Panelde şu üç bilgi ayrı tutulur:

1. **Sûre bilgisi:** sûre adı/numarası, âyet sayısı, kaynakta belirtilen Mekkî–Medenî sınıflandırma. Bu sınıflandırmadan âyetin kesin fiziksel iniş yeri çıkarılmaz.
2. **Tefsir:** eser, müellif/çevirmen, dil, baskı veya sağlayıcı kimliği ve ilgili âyet aralığıyla doğrulanmış metin. Açılır panel aynı kaynaktaki komşu âyetlerle bağlamı korur.
3. **İniş bağlamı:** yalnız ilgili âyete/âyet grubuna kaynakça ve rivayet atfıyla bağlanan esbâb-ı nüzûl. Her âyetin belirli bir olaya ilişkin iniş rivayeti bulunmaz; kaynak yokken yapay zekâ olay uyduramaz. Birden çok rivayet tek kesin olay olarak birleştirilemez. [TDV esbâb-ı nüzûl açıklaması](https://islamansiklopedisi.org.tr/esbab-i-nuzul).

İçerik kayıtları `verseKey`, kaynak/edition kimliği, dil, âyet aralığı, sağlayıcı, alım zamanı, sürüm/checksum ve kullanım hakkı kaydı taşır. Arapça metin editoryal veya AI üretimiyle değiştirilmez. AI özeti varsa açıkça ayrı sunulur, yalnız lisansça izin verilen doğrulanmış kaynaklara dayanır ve yayına girmeden içerik incelemesinden geçer. Doğrudan tefsir alıntısıyla karıştırılmaz.

Kullanıcı kaynak bölümünü kaldırma konusunda kararsız. Bu nedenle kaynak doğruluğunu kaybetmeden ana ekran kalabalığı azaltılır: kısa eser adı panel başlığında, ayrıntılı atıf “Bilgi” altında. Sağlayıcının zorunlu atıfları silinmez.

## 5. API seçimi ve kıraat kataloğu

**Quran Foundation:** güncel Content API erişimi backend/server kimliği ve OAuth2 client credentials üzerinden tasarlanmalı; mobil uygulamaya client secret gömülmez. Dokümantasyon yeni backend uygulamaları için içerik türüne göre granular scope'lar tanımlıyor; hesabın gerçekten sahip olduğu scope'lar kullanılmalı. Sürüm yükseltirken eski `content` yetkisi varsayımı kopyalanmamalı. [Resmî kimlik doğrulama kılavuzu](https://api-docs.quran.com/docs/quickstart/manual-authentication/).

Tefsir/meal/kıraat seçimi mevcut kaynak kataloğundan dil ve sürümle yapılır; Türkçe tefsirin var olduğu varsayılmaz. Açık API erişimi bütün metin ve seslerin yeniden dağıtım hakkı anlamına gelmez. Quran Foundation uygulama içinde reklamlı kullanıma koşullarla izin veriyor; içerik ve ham veriyi ayrı ürün/veri seti olarak dağıtmayı kısıtlıyor. Eser ve okuyucu atıfları korunur; sunucuda önbellek/çevrimdışı kullanım, Content Sync ve saklama koşulları yayın öncesi güncel şartlarla eşleştirilir. [Resmî SSS ve kullanım koşulları bağlantıları](https://api-docs.quran.foundation/docs/tutorials/faq/).

**MP3Quran:** resmî güncel dokümantasyon anahtar gerektirmeyen v4 kataloğunu ve kademeli v3 geçişini anlatıyor. v3 okuyucu/mushaf kimlikleri v4 kodlarıyla aynı kabul edilmez; okuyucu ve kayıt/riwayah ayrı varlıktır. Uygulamadaki mevcut sağlayıcıya göre adapter ve kimlik göçü gerekir. Katalog, kayıtlar, sûreler ve âyet zamanlaması kullanılabilir; olmayan zamanlamayı üretme. [Resmî API dokümantasyonu](https://docs.mp3quran.net/), [mevcut v3 geliştirici sayfası](https://www.mp3quran.net/ar/api).

Bu incelemede API URL'lerine web aracının doğrudan isteği erişim hatası verdi; canlı JSON yanıtı, Türkçe dil kodu, hız sınırı, kayıt sayısı ve ses bağlantıları çalışma zamanında doğrulanmadı. MP3Quran'ın ses bazında ticari kullanım, yeniden barındırma ve çevrimdışı dağıtım izinleri de doğrulanmadı. Bu kayıtlar lisans temizlenmiş içerik gibi paketlenmemeli. Medya indirilmedi.

Katalog UI'ı okuyucu adı, rivayet, tarz, mevcut sûre sayısı ve zamanlama desteğini ayrı gösterir. Arama, favoriler, dil filtresi ve son dinlenenler kullanılabilir. Eksik sûre seçilemez; aynı isimli farklı rivayetler birleştirilmez. Ses kaynağı değişiminde sûre/âyet devam noktası ancak zamanlama eşlemesi doğrulanırsa korunur. Sağlayıcı sayfalaması tamamlanmadan “tüm okuyucular” iddiasında bulunulmaz.

## 6. Ağ ve kullanıcıya gösterilen durumlar

Domain hata tipleri UI metinlerinden ayrılır. Yalnız güvenli GET istekleri timeout, sınırlı exponential backoff ve jitter ile yeniden denenir; 429 için `Retry-After` gözetilir. 401/403 yapılandırma sorunları sonsuz döngüye girmez. İstekler ekran kapanınca iptal edilir, paralel aynı istek birleştirilir. İçerik cache'i izin/sürüm koşullarıyla, ses cache'i yalnız hakları doğrulanmış kayıtlarla çalışır.

| Durum | Kullanıcı deneyimi |
| --- | --- |
| İlk yükleme | Ölçülü animasyonlu iskelet; ekran okuyucuya tek yükleniyor durumu |
| Önbellek var, bağlantı yok | İçerik okunmaya devam eder; “Çevrimdışı okuyorsunuz” ve tekrar deneme |
| Önbellek yok, geçici hata | “Şu anda yüklenemedi. Biraz sonra yeniden deneyin.” ve “Yeniden dene” |
| Seçilen tefsir yok | “Bu âyet için seçtiğiniz eserde açıklama bulunmuyor.”; varsa başka doğrulanmış eser seçimi |
| İniş rivayeti yok | İlgili kart gösterilmez; kullanıcı bilgiye bakarsa “Bu âyet için doğrulanmış özel bir iniş rivayeti eklenmemiş.” |
| Ses erişilemiyor | “Bu kayıt şu anda dinlenemiyor.”; alternatif kayıt ve yerel indirilmiş ses |
| Reklam yüklenemiyor | İçerik tam genişlikte devam eder; reklam hata mesajı yok |

“API lazım”, “API key eksik”, HTTP durum kodları, stack trace ve sağlayıcı yanıtı UI'a geçirilmez. Geliştirme loglarında hata türü, süre ve correlation ID bulunur; token, kullanıcı notu ve hassas okuma içeriği loglanmaz. Gerçek içeriği gösteremediğimizde sahte tefsir veya başarılıymış gibi boş kart sunulmaz.

## 7. Gerçek projede zorunlu doğrulama

- Consent verilmemesi, form hatası, güncelleme ve geri çekme; her durumda reklam isteği sayısını doğrulama.
- Test/üretim flavor matrisi; her formatta platforma uygun demo kimliği; test otomasyonunun canlı reklamla çalışmadığının kontrolü.
- 0, 4, 5, 9, 10, 11, 20, 21 öğe; filtre, sayfalama ve kaydırmada tekrarlanan slot/istek kontrolü.
- Reklam kaldırma hakkı değişirken yüklenmekte olan reklamın geç callback'i ve ekran kapatma yaşam döngüsü.
- Arapça RTL, büyük yazı, uzun tefsir, dar ekran; reklam etiketi/AdChoices görünürlüğü ve üst üste binme kontrolü.
- Âyet anahtarı, farklı âyet aralığına ait tefsir, eksik alan ve bozuk JSON; yanlış içeriği reddetme.
- 401, 403, 429, timeout, çevrimdışı ve kısmi katalog; önbellek/yeniden deneme ve teknik hata metni sızmaması.
- Aynı okuyucunun farklı rivayetleri, eksik sûreler, zamanlamasız ses ve sağlanmayan dil; erişilebilir filtreleme.
- İçerik hakları, atıflar, güncelleme ve çevrimdışı saklama koşulları için sağlayıcı bazında yayın kaydı.

Bu kontroller henüz uygulama üzerinde çalıştırılmadı. Gerçek proje geldikten sonra mevcut test altyapısına davranış odaklı testler eklenmeli ve fiziksel cihazda reklam/oynatıcı etkileşimi gözlenmeli.
