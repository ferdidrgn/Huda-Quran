# İçerik denetimi — 9 Aralık 2026

## Bulunan ve giderilen nedenler
- Kıraatçı önizlemesindeki tek ağ hatası ilgili kıraatçıyı ekran listesinden çıkarıyordu. Artık katalog korunuyor.
- Süreç içi kıraatçı önbelleği başarısız uzak katalog isteğinden sonra yalnız yerel 17 kayıtla kalabiliyordu. Açık yeniden deneme artık önbelleği aşar; mevcut liste yenileme sırasında korunur.
- AlQuran Cloud ilk katalog isteği ekranın toplam 15 saniye bütçesini tüketebiliyordu. Bu istek 4 saniye ile sınırlandı.
- Quran Foundation ayet ayet kıraatçı kataloğu ve ayet sesleri aynı proxy üzerinden çözülür. Önce eklenen public katalog fallback’i, eşleşen public audio çözümlemesi doğrulanamadığı için kaldırıldı. Proxy erişilemezse yeni kullanılamayan kıraatçı kayıtları eklenmez; yerel/AlQuran kataloğu ve önceki önbellek korunur. Chapter ve ayah ID alanları ayrı tutulur. Yeni uydurma ID veya MP3 URL eklenmedi.
- Türkçe /translations endpointi tefsir kataloguna dahil ediliyordu. Meal ile tefsir ayrıldı; eski kayıtlı seçim güncel yorum kataloğuna taşınır.
- Tek tefsir yükleme hatası meal ve bağlam sekmelerini de kapatıyordu. Bu hata yalnız tefsir sekmesinde gösterilir.
- Sure metadata'sındaki Mekki/Medeni dönem bilgisi bağlam bölümüne eklendi. Bunun ayetin özel nüzul sebebi olmadığı açıkça belirtilir.

## Canlı kaynak kontrolü
- https://api.quran.com/api/v4/resources/recitations?language=en web aracıyla JSON döndürüyor.
- https://www.mp3quran.net/api/v3/reciters?language=eng web aracıyla JSON döndürüyor. Playback modeli moshaf/sure kapsamını henüz taşımadığından MP3Quran kataloğu körlemesine eklenmedi.
- https://api-docs.quran.com/docs/category/content-apis-4.0.0/ resmi içerik API dökümantasyonu incelendi.
- Shell ağ örnekleri DNS kısıtı nedeniyle başarısız oldu; cihazdan erişim, katalog sayıları ve ses URL uçtan uca başarısı doğrulanmış sayılmaz.

## Açık kalanlar
- Her ayet için güvenilir ayrı esbab-ı nüzul veri seti bulunmuyor; rivayet üretilmedi. Lisanslı bir tefsir/nüzul sağlayıcı anlaşması gerekir.
- MP3Quran için moshaf kimliği, mevcut sure listesi, server URL ve playback capability modeli ile sözleşme testleri gerekir.
- Yeni bağlam açıklamaları sekiz dilde Strings tablosuna taşındı. Ekrandaki önceden bulunan diğer sabit Türkçe başlıklar ayrı yerelleştirme işi olarak duruyor.
- iOS/web CORS ve gerçek cihaz playback doğrulaması liderin test akışında yapılmalı.
- Kaynak/yazar/lisans atıfları korunmuştur. Kaynak kodda lisans belirsizliği başarı olarak sunulmamıştır.

## Ek doğrulama
Katalog eşzamanlı yenilemesi Mutex ile sıralandı; iptal hataları fallback veya boş sonuç olarak yutulmaz. Geçici katalog hatası önceki kıraatçıları silmez. Offline fixture testleri yapılandırılmış proxy host/path, auth secret başlığı gönderilmemesi, ayet ses isteğinin audio/page/per_page parametreleri, ayrı sure kıraatçı/ses uçları ve geçersiz sure numarasının ağ isteğinden önce reddini kapsar. Public katalog fallback’i ve onun testleri kaldırılmıştır. Test çalıştırma liderdedir.
