# Reklam yerleşim denetimi

9 Aralık 2026. Çalışma kopyasının kaynak kodu incelendi. Bu belge SDK teslimi, gerçek cihaz yanlış tıklama davranışı veya hesap politika onayı kanıtı değildir.

## Ortak sözleşme

`ads/AdAvailability.kt` ve `ui/components/AdBannerCard.kt`: rıza/SDK erişimi ve abonelik kapısı her kartın içinde tekrar kontrol edilir. On veya daha az gerçek öğeli listede reklam yoktur. Liste sonuna reklam eklenmez. Normal aralık 10; yoğun kataloglarda açık seçimle 5 desteklenir. Okuma yüzeyinde `showReadingAdAfter` yalnız 10. ve 20. ayetten sonra, devamında ayet varsa reklam oluşturur. Bu nedenle tek okuma ekranında en fazla iki slot vardır. Reklam SDK kartının kendi etiketi görünür kalmalıdır.

## Sayfa matrisi

| Sayfa | İnceleme sonucu |
| --- | --- |
| Sure listesi | Filtrelenmiş gerçek öğe sayısını `showListAdAfter` ile kontrol ediyor; önceki kısa liste/chunk sonu bypass düzeltmesi mevcut. |
| Sure ayrıntısı | `showReadingAdAfter`; kısa surede zorunlu iki slot kaldırılmış, en fazla iki okuma slotu. |
| Bölüm listesi | Gerçek adetle yoğun katalog aralığı hesaplanıyor; son chunk reklamı yok. |
| Bölüm ayrıntısı | Bu incelemede sınırsız feed yerine okuma kapısı bağlandı; koşulsuz son reklam kaldırıldı. |
| Secde ayetleri | Bu incelemede okuma kapısı bağlandı; koşulsuz son reklam kaldırıldı. |
| Dua listesi | Gerçek filtrelenmiş adetle ortak helper; önceki 3/4/6 vb. aralıklar ve zorunlu son reklam kaldırılmış. |
| Tecvid ders listesi | Ortak helper; altı ders gibi kısa kataloglara reklam koymuyor. |
| Tecvid ders ayrıntısı | Örnek sayısını ortak helper ile kontrol ediyor; zorunlu son slot yok. |
| Takvim | Gerçek özel gün sayısı ve ortak helper kullanılıyor. |
| Esma listesi | Bu incelemede chunk-size koşulu ortak helper ile değiştirildi; gerçek toplam öğe sayısı kullanılıyor. |
| Esma ayrıntısı | Tek ayrı native slot; uzun metin/büyük yazı halinde cihaz kontrolü gerekir. |
| Favoriler | Liste gerçek adetle ortak helper kullanıyor; favori yükleme akışını ayrı ajan geliştiriyor. |
| Arama | Gerçek sonuç sayısıyla ortak helper; kısa sonuç listesi reklam basmıyor. |
| Kıraatçılar | Gerçek filtrelenmiş adetle ortak helper. Ses önizleme düğmeleriyle reklam CTA mesafesi cihazda incelenmeli. |
| Meal/tefsir seçici | Ortak feed helper mevcut; bu incelemede koşulsuz son reklam kaldırıldı. |
| Ayet inceleme | Tek native slot; tefsir/ayar UI sahibi lider. Kısa bağlam metni altında baskın native yüzey görsel kontrol gerektirir. |
| Kıble | Tek slot; pusula ve izin kontrolleri ile mesafe cihazda kontrol edilmeli. |
| Hadis ayrıntısı | Native alt alanda sabit; ağırlıklı içerik alanını daraltma riski lidere bildirildi. |
| Zekât | İki çağrı farklı sekme dallarında; aynı anda iki slot anlamına gelmez. Form ve CTA yakınlığı cihazda kontrol edilmeli. |
| Ana sayfa | İki slot kıraatçı bölümü çevresinde; ikinci son slotun azaltılması lidere önerildi. |
| Ayarlar | İki ayrı slot mevcut; ikinci slotun kaldırılması ve izin/satın alma kontrolleri yanında tıklama mesafesi lidere bildirildi. |

## Web rıza açığı ve uygulanan değişiklik

`index.html`, `dua.html`, `hadith.html`, `mushaf.html`, `prayer.html`, `reciters.html`, `tafsir.html` doğrudan gerçek yayıncı AdSense betiğini yüklemekteydi. Kaynakta Android UMP/abonelik kapısı ile bağlantı veya doğrulanmış web CMP akışı bulunmadı. Hesapta CMP olmadığı iddia edilmez; kaynakta kanıt yoktur.

Bu yedi HTML dosyasındaki otomatik gerçek reklam betikleri kaldırıldı. Web reklam teslimi, doğrulanmış CMP ve entitlement kapısı bağlanana kadar kapalıdır. Yayıncı doğrulama meta etiketi, `ads.txt`, `app-ads.txt`, mevcut CSS/JS hareketleri ve içerik korunur. Bu değişiklik web monetizasyonunu kapatır; yayın öncesi gerçek CMP tasarımı ve hesap testi tamamlanmalıdır.

## Doğrulama sınırı

Kaynak araması ve kapsamlı diff boşluk kontrolü yapıldı. Derleme/testler lider tarafından yürütülür. Fiziksel cihazda rıza kabul/ret/değişiklik, abonelik restore/sona erme, hızlı scroll, büyük yazı, reklam no-fill ve reklama dönüş olmadan geri gezinme kontrol edilmeden geçersiz trafik riski sıfır diye bir iddia yapılmamalıdır.
