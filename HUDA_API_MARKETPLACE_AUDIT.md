# RapidAPI Kur’an araması — sağlayıcı denetimi

Tarih: 3 Aralık 2026. [RapidAPI “quran” araması](https://rapidapi.com/search?term=quran&sortBy=ByRelevance) 15 sonuç gösteriyordu. Satıcı açıklaması kaynak, lisans veya çalışma garantisi değildir. [RapidAPI fiyat belgeleri](https://docs.rapidapi.com/v2/docs/api-pricing) ücretsiz API ile ücretsiz katmanlı aboneliği ayırır; freemium planda kart ve aşım ücreti olabileceğini belirtir. Abonelik açılmadı, anahtar alınmadı, ücretli çağrı yapılmadı.

| # | Sonuç | Kapsam iddiası | Ücretsiz durum | Kaynak/izin ve karar |
|---|---|---|---|---|
| 1 | [Al-Quran](https://rapidapi.com/raz0229/api/al-quran1) | Metin, çeviri, çevriyazı, kelime arama | [Basic: $0, 500.000/ay, 1.000/saat](https://rapidapi.com/raz0229/api/al-quran1/pricing) | Çeviri kaynağı ve yeniden kullanım izni belirsiz; beklet. |
| 2 | [Online Quran API](https://rapidapi.com/Rahim123/api/online-quran-api/playground) | Arapça, İngilizce, Bengalce | Fiyat okunamadı | Yazar, kaynak ve izin belirsiz; beklet. |
| 3 | [Quran Com](https://rapidapi.com/a0m0rajab/api/quran-com/playground) | Quran.com API iddiası | Fiyat okunamadı | Üçüncü tarafın resmî vekil olduğu kanıtlanmadı; [Quran Foundation](https://api-docs.quran.com/docs/quickstart/manual-authentication/) yolunu kullan. |
| 4 | [Quran](https://rapidapi.com/halimshams8/api/quran15/playground) | Metin, çeviri, çevriyazı | Fiyat okunamadı | Kaynak/izin belirsiz; beklet. |
| 5 | [AI Islamic Chatbot](https://rapidapi.com/bilgisamapi-api3/api/ai-islamic-chatbot-quran-hadith-fiqh-fatwa-halal-q-a/playground) | Dinî soru/cevap, fıkıh ve helal | Fiyat okunamadı; POST anahtar ister | Kaynaklı doğruluk ve fetva denetimi kanıtlanmadı; otomatik dinî hüküm için kullanma. |
| 6 | [Al-Qur'an (All Translations)](https://rapidapi.com/rahilkhan224/api/al-qur-an-all-translations/playground) | 44 dil, 113 çeviri, 9 kıraat | Fiyat okunamadı | Her çeviri ve sesin ayrı izni belirsiz; beklet. |
| 7 | [Quran_ASR](https://rapidapi.com/basemapis-basemapis-default/api/quran_asr1/playground) | Ayet transkripsiyonu | Fiyat okunamadı | Ses saklama, telaffuz puanı ve veri koşulları belirsiz; beklet. |
| 8 | [Islamic AI](https://rapidapi.com/um.waqas.khan/api/islamic-ai/playground) | Genel dinî sohbet | Fiyat okunamadı | Kaynak ve uzman denetimi belirsiz; kullanma. |
| 9 | [Demo Project](https://rapidapi.com/technicalbhai273212/api/demo-project51378/playground) | “Quran Project” | Fiyat okunamadı | Ürün değeri/kanıt yok; kullanma. |
| 10 | [Quran API](https://rapidapi.com/anugrahsputra/api/quran-api6/playground) | Sure, ayet, tefsir, arama, vakit | RapidAPI kotası okunamadı | [Kod](https://github.com/anugrahsputra/quran-api) MIT; Kemenag ve AlAdhan verisi kullanıyor. Kod lisansı veri izni değildir; incele. |
| 11 | [Quran Root Search API](https://rapidapi.com/alshargi/api/quran-root-search-api/playground) | Arapça kök, biçim, sıklık, POS | Fiyat okunamadı | Dil verisi kökeni/doğruluğu belirsiz; beklet. |
| 12 | [Islamic Content Moderator](https://rapidapi.com/berkdivaroren/api/islamic-content-moderator/playground) | İslami uyum puanı ve referans | Fiyat okunamadı | Normatif hüküm için yöntem/uzman kanıtı yok; kullanma. |
| 13 | [Halal Travel & Umrah Planner](https://rapidapi.com/berkdivaroren/api/halal-travel-umrah-planner/playground) | Otel, umre, dua, barkod vb. | [Fiyat sayfası hata veriyor](https://rapidapi.com/berkdivaroren/api/halal-travel-umrah-planner/pricing) | [Satıcı README'si](https://github.com/Berkralod/halal-travel-umrah-planner) AI/ML ve sertifika iddiasında; belge/numara/geçerlilik kanıtı yok. Helal sertifikası gibi gösterme. |
| 14 | [Turkey Islamic Services API](https://rapidapi.com/dogugurdal/api/turkey-islamic-services-api/playground) | Türkiye vakitleri, imsakiye, Diyanet meali | Fiyat okunamadı | “Diyanet-backed” satıcı iddiası; resmî Diyanet API yetkisi doğrulanmadı. Beklet. |
| 15 | [Islamic Utility API](https://rapidapi.com/Mattineex/api/islamic-utility-api) | Vakit, hicrî tarih, kıble, sure, hadis, 99 isim, zekât | [Basic: $0, 10.000/ay, 60/dakika](https://rapidapi.com/Mattineex/api/islamic-utility-api/pricing) | X-RapidAPI-Key gerekir. [Satıcı](https://rapidapi.com/Mattineex/api/islamic-utility-api) ses URL'lerinin üçüncü taraf olduğunu söylüyor. Zekât sonucu fetva değil; yalnız değerlendirme. |

## Entegrasyon kararı

1. Bu sonuçlardan hiçbirini yalnız arama metnine dayanarak üretime bağlama. Doğrulanmış iki $0 planın bile anahtar, abonelik, kota ve veri lisansı kontrolü gerekir. Anahtar mobil/web paketine konmaz; gerekirse sunucu vekili kullanılır. [RapidAPI tüketici rehberi](https://docs.rapidapi.com/docs/connecting-to-an-api)
2. Kur’an içerik ve sesinde [Quran Foundation Content API](https://api-docs.quran.com/docs/api-reference/) için sunucu tarafı OAuth istemci kimliği/sırrı gerekir. **4 Aralık düzeltmesi:** yeni backend uygulamasının varsayılan Production Content okuma kapsamı 114 sure için hemen veriliyor; Search, Analytics, App State ve kullanıcı verisi gibi ek kapsamlar ayrıca onay isteyebilir. API kullanım ücreti alınmıyor; kullanım ve içerik hakları yine [Developer Terms](https://api-docs.quran.com/legal/developer-terms/) ile sınırlı. [Güncel kimlik doğrulama kılavuzu](https://api-docs.quran.com/docs/quickstart/)
3. Mevcut [AlAdhan API](https://aladhan.com/prayer-times-api) yöntem 13'ü Diyanet hesabı olarak listeler. Bu, Diyanet'in doğrudan resmî vakit yayınıyla özdeş değildir; kaynak ve hesap yöntemi doğru gösterilmeli.
4. Helal barkod sonucunu sertifika kurumu, numarası, ürün kapsamı ve geçerliliği doğrulanmadan kesin hükme dönüştürme.

## Açık kanıt

Çoğu fiyat sayfası boş veya hata durumundaydı. Sağlayıcıya özgü ticari hak, içerik lisansı ve canlı şema doğrulanmadı. Abonelik açılmadığı için RapidAPI yanıtı sınanmadı. Bir sağlayıcı ancak fiyat/aşım, veri kaynağı/izin, örnek yanıt, hata/429 ve sunucu vekili kanıtlarıyla entegrasyon incelemesine alınmalı.

## 4 Aralık 2026: kaynak sözleşmeleriyle ikinci kontrol

Önceki 15 sonuçluk tablo, arama anındaki **aday envanteridir**. Bu turda satıcı kaynakları yeniden sorgulandı; çoğu RapidAPI fiyat/playground sayfası hâlâ okunabilir tarife veya veri kullanım izni sunmadı. Bu yüzden “ücretsiz” etiketini uygulamaya gömme izni olarak yorumlamıyoruz. [RapidAPI tüketici rehberi](https://docs.rapidapi.com/v1.0/docs/consumer-quick-start-guide) Basic aboneliği ve aşım olasılığını açıklar. Doğrudan okunabilen [Islamic Utility fiyat sayfası](https://rapidapi.com/Mattineex/api/islamic-utility-api/pricing) Basic için 10.000 istek/ay, 60/dakika, sert limit ve ayrı bant genişliği ücret eşiği bildiriyor. [Sağlayıcı tanımı](https://rapidapi.com/Mattineex/api/islamic-utility-api) ses bağlantılarının üçüncü taraf olduğunu ve yeniden dağıtım haklarının ayrı kontrolünü istiyor.

| Kaynak | 4 Aralık doğrulaması | Uygulama kararı |
|---|---|---|
| [Quran Foundation Content](https://api-docs.quran.com/docs/quickstart/) | Backend Client Credentials ile varsayılan Production içerik okuması hemen açılır; frontend/mobile istemciye secret konmaz. Yeni kimliklerde `content.quran.read`, `content.audio.read` gibi ayrı kapsamlar istenir; eski `content` kapsamı yeni kimliğe gönderilirse `invalid_scope` olabilir. | Mevcut Firebase proxy'nin Production kimliği ve kapsamları doğrulanıp 114 sure için uçtan uca test edilmesi en yüksek değerli entegrasyon. |
| [Quran Foundation ses ve içerik şartları](https://api-docs.quran.com/legal/developer-terms/) | API ücretsizdir; reklam/abonelikli uygulamada içerik göstermek mümkündür. Kaynak/okuyucu atfı gerekir. Normal içerik cache'i en çok 1 hafta; kalıcı çevrimdışı kopya için Content Sync ve bağlantı varken en geç 7 günde yenileme gerekir. Kullanıcı isteğiyle özel uygulama alanına indirilen ses, şartlara uyulursa daha uzun tutulabilir. Ham içerik paketinin ayrı dağıtımı yasaktır. | İndirme ve mevcut cache politikası sözleşmeye göre denetlenmeli. Ses dosyası sunucuda yeniden barındırılmamalı. [FAQ](https://api-docs.quran.com/docs/tutorials/faq/) sınırları ayrıntılandırıyor. |
| [Diyanet Awqat Salah](https://awqatsalah.diyanet.gov.tr/) | Resmî servis başvuru formu ve hesap istiyor; ülke/şehir, günlük/haftalık/aylık/bayram/Ramazan vakti, dini gün ve günlük içerik uçları var. Access token 45 dakika, dönen refresh token 7 gün. `DateRange` aylık 10 istek; diğer kotalar parametreye göre [Quota/My](https://awqatsalah.diyanet.gov.tr/) ile görülebilir. | Hesap gelince backend'de token saklama, şehir ID eşlemesi ve kota gözetimi. Başvuru olmadan gizli web uçlarını üretim API'si gibi kullanma. |
| [HAK akredite kurum listesi](https://hak.gov.tr/akredite-kuruluslar) ve [TSE helal sorgulama](https://basvuruportal.tse.org.tr/genel/apmbelgearama.aspx) | HAK ürün sertifikası vermez, kuruluşları akredite eder. Liste kuruluş statüsü/kapsam/süre gösterir; TSE sorgusu ayrı belgelendirme kanalıdır. Genel, resmî barkoddan helal hükmü veren API kanıtı bulunmadı. | Barkod → ürün bilgisi → varsa belgelendirici ve belge/ürün kapsamı eşlemesi; belgelendirme kanıtı yoksa “doğrulanamadı”. [HAK açıklaması](https://hak.gov.tr/). |

### Uygulanacak entegrasyon sırası

1. Firebase proxy için onaylı **Production Content** kimliği tanımla; proxy'den sure 1, 3 ve 114 isteklerini gerçek yanıtla doğrula. `content.quran.read`, ses, meal, tefsir kapsamlarını ayrı test et. Search izni verilmeden arama düğmesini buna bağlama.
2. Quran Foundation verisinde kaynak/edisyon/okuyucu atfını ve 7 günlük cache/sync sınırını kodda denetle. Kullanıcı isteğiyle indirilen ses özel depoda kalmalı; kaldırma ve URL değişimi akışları tasarlanmalı.
3. Diyanet Awqat Salah başvurusunu hesap sahibi yapar; onay sonrası kimlik bilgileri yalnız backend secret store'a girer. Cihazdan resmî servise doğrudan şifreli istek yapılmaz.
4. RapidAPI adayları için abonelik veya üretim entegrasyonu ancak fiyat, kota, hak ve gerçek yanıt örneği sağlandıktan sonra açılır. Önceki 15 kaydın hiçbiri bu dört kapıyı birlikte geçmedi.
