# Barkod, helal kanıtı, cami ve Diyanet veri denetimi

Tarih: 4 Aralık 2026. Kapsam: mevcut kaynak kodu ve sağlayıcıların açık belgeleri. Ürün sertifikası, resmî Diyanet erişim hesabı veya Play mağaza onayı elde edilmedi.

## Mevcut uygulama

- `BarcodeProductScreen` barkodla Open Food Facts ürün adı, marka, içerik ve topluluk etiketlerini okuyor. Ekran verinin sertifika/dinî hüküm olmadığını söylüyor; HAK kuruluş listesine ve TSE firma sorgusuna yönlendiriyor.
- Somut hata: ürün kaydında `non-halal` veya `haram` topluluk etiketi olduğunda önceki metin yalnızca “helal etiketi yok” diyordu. `FoodProduct.hasNonHalalLabel()` ile üç ayrı durum gösteriliyor: olumlu topluluk etiketi, olumsuz topluluk etiketi, etiket bulunmaması. Üçünde de belge veya dinî hüküm iddiası yapılmıyor.
- Cami ekranı cihaz konumu ya da seçili namaz şehri çevresini OpenStreetMap Overpass ile arıyor; sonuçları mesafeye göre sıralıyor ve kaynak bağlantısı/atıf gösteriyor. Gidiş planındaki cemaat saatini kullanıcı giriyor; Diyanet'ten otomatik alınmış gibi sunulmuyor.
- Depoda Diyanet Awqat Salah için hesap, token, kota veya doğrudan API entegrasyonu bulunmuyor. AlAdhan yöntem 13'ün Diyanet hesap yöntemi olması, resmî Diyanet API yanıtı anlamına gelmez.

## Kaynak sözleşmeleri ve karar

| Kaynak | Doğrulanan durum | Ürün kararı |
|---|---|---|
| [Open Food Facts API](https://openfoodfacts.github.io/openfoodfacts-server/api/) | Topluluk katkılı veri için doğruluk ve tamlık garantisi yok. Veritabanı ODbL; [attribution/share-alike koşulları](https://support.openfoodfacts.org/help/en-gb/12-api-data-reuse/94-are-there-conditions-to-use-the-api) var. `labels_tags` bir topluluk sınıflandırmasıdır. | Sertifika sonucuna yükseltme. Kaynağı ve ürün sayfası bağlantısını görünür tut; toplu veri üretilecekse ODbL yükümlülüklerini ayrıca incele. |
| [HAK açıklaması](https://hak.gov.tr/) ve [akredite kuruluşlar](https://hak.gov.tr/akredite-kuruluslar) | HAK helal ürün belgesi düzenlemez ve fetva makamı değildir; kuruluşları akredite eder. Listede etkin/iptal durumu, faaliyet kapsamı ve süre değişebilir. Belgesiz ürün otomatik haram sayılmaz. | Ambalajdaki belge numarasını, düzenleyen kuruluşu, ürün kapsamını ve geçerliliği doğrudan belgelendiricide kontrol ettir. HAK listesi tek başına ürünü onaylamaz. |
| [TSE resmî firma sorgusu](https://basvuruportal.tse.org.tr/genel/firmaarama.aspx) | Firma adı, belge no ve durumla sorgu arayüzü; helal kategori bağlantıları ve doğrulama kodu var. | Mevcut buton doğru resmî sayfaya gidiyor. CAPTCHA/şema ve izin olmadan otomatik barkod eşleme varsayma. |
| [Diyanet Awqat Salah](https://awqatsalah.diyanet.gov.tr/) | Başvuru formu ve hesap gerektiriyor; yer ID, vakit, dinî gün/içerik uçları mevcut. Sayfada cami/mescit konum API ucu listelenmiyor. | Onaylı hesap olmadan gizli web uçlarını kazıyıp üretime bağlama. Cami için mevcut OSM kaynağını doğru atıfla kullan; resmî cami verisi için Diyanet ile erişim/izin görüşmesi ayrı iş. |
| [Overpass API](https://wiki.openstreetmap.org/wiki/Overpass_API) | Ortak sunucu küçük projelere yönelik, kota/yoğunlukla sınırlı; FOSSGIS örnek sınırı yaklaşık 10.000 sorgu/gün ve 1 GB/gün. | Mevcut 5 dakika cache ve 2 saniye aralık ilk koruma; büyümede sunucu tarafı bölgesel önbellek veya kendi veri hattı, 429/503 geri deneme politikası gerekli. |

## Açık kapılar

1. Negatif/pozitif etiketlerin gerçek barkod örneklerinde ekran testi; Android/iOS/web KMP derlemesi. Kaynak kod değişikliği bu belgeyle sertifika doğrulama sistemi kurmaz.
2. Resmî helal belgelendiricilerle ürün GTIN, belge no, kapsam, durum ve sona erme tarihini kapsayan izinli veri anlaşması. Açık, genel, doğrulanmış “Diyanet helal barkod API'si” bulunmadı.
3. Diyanet Awqat Salah hesabı alınırsa token ve kota yalnız backend'de tutulmalı; Diyanet yer ID eşlemesi ve kaynak etiketi ayrı doğrulanmalı.
4. Cami kayıtlarında kapanış/yer değiştirme, aynı yapı için node/way/relation çoğaltması ve rota doğruluğu için saha geri bildirimi ve sağlayıcı kapasite planı.
