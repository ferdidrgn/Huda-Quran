# Android TV reklam kararı — 5 Aralık 2026

## Mevcut durum

- TV sürümü `TvHomeScreen` ve `TvPlayerScreen` kullanıyor. Telefonun `AdBannerCard` bileşeni TV akışına bağlanmamış; uygulama TV derlemesinde `MobileAds.initialize` çağrısını atlıyor.
- Google'ın [Mobile Ads SDK](https://developers.google.com/admob/android/sdk) ve [Next-Gen SDK](https://developers.google.com/admob/android/next-gen/sdk) belgeleri Android TV desteği olmadığını açıkça söylüyor. Bu nedenle mevcut AdMob banner birimini TV'ye taşıyıp gelir sağlayacağını varsayamayız.
- 1280×720 TV emülatöründe ana ekran, sure seçimi ve oynatıcı D-pad ile çalıştı. Kompakt yerleşimde ana ekranın sure ızgarası kalan yüksekliği kullanıyor; iki sabit banner bu alanı daraltır. Oynatıcıda üst sıra ve alt taşıma kontrolleri zaten ekran yüksekliğini kullanıyor. Mevcut Play reddi de kırık TV yerleşimi/gezinmeyle ilgili.

## Uygulanabilir yollar

1. **Doğrudan sponsorluk kartı.** Gerçek sponsor sözleşmesi ve onaylı kreatif sağlanırsa uygulama içinde kendi Compose kartımızı gösterebiliriz. Kart açıkça “Sponsorlu” etiketlenir. Üst ve alt *ikisi birden* yerine tek, sınırlı yerleşim kullanılır; 720p'de çekirdek kontrol ve sure listesi görünür kalır. Tıklanabilir olursa yalnız uygulama içi detay veya TV'de onaylı dönüşüm akışı kullanılır; kumanda odağı ve geri tuşu test edilir. Kreatif, süre, konum, frekans ve durdurma anahtarı uzaktan yapılandırılır. Reklam verisi yoksa kart hiç yer kaplamaz.
2. **IMA ile medya reklamı.** [IMA Android TV kılavuzu](https://developers.google.com/interactive-media-ads/docs/sdks/android/client-side/android-tv) TV kumandasında atla düğmesinin odağını ele alıyor; [uyumluluk matrisi](https://developers.google.com/interactive-media-ads/docs/sdks/android/client-side/compatibility) Android ses reklamlarını listeliyor. Bu, ekranın üst/alt banner isteğinin karşılığı değildir. Gerçek VAST etiketleri, yayın hakkı, reklam arası kuralları ve mevcut `PlaybackManager` ile tek oturum entegrasyonu olmadan eklenmemeli.

## Yayın kapısı

- [TV kalite kuralları](https://developer.android.com/develop/adaptive-apps/quality-guidelines/tv-app-quality) D-pad ile reklam etkileşimi ve gezinme bütünlüğü ister. Tıklanabilir küçük reklam web adresine yönlendirilmemeli. [TV yerleşim kılavuzu](https://developer.android.com/training/tv/playback/compose/layouts) oturma odası için kısa sürede kapatılabilen tam ekran video reklamı önerir.
- 720p ve 1080p'de D-pad ile ana ekran → sure → oynatıcı → geri ve reklam etkileşimi uçtan uca denenmeden TV reklamı açılmamalı. Özellikle oynat/duraklat, sure ızgarası ve Back hiçbir reklamın altında kalmamalı.
- Bu turda üretim reklamı veya boş/sahte banner eklenmedi. Gerçek TV uyumlu kaynak ve kreatif sağlandığında önce tek sponsor kartı veya IMA medya arası için ayrı deney uygulanabilir.
