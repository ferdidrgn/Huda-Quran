# REA API kanıt notu — 3 Aralık 2026

## İncelenen hedef ve kapsam

- Önceki entegrasyon matrisindeki `C:\Users\ferdi\Downloads\Vaktelya-Pro-1.4.1-debug.apk` bu oturumda bulunamadı. Dolayısıyla Vaktelya'nın yeni API adresleri veya canlı istekleri hakkında yeni kanıt üretilemedi.
- REA 6.7.0 ile `androidApp/build/outputs/apk/phone/debug/androidApp-phone-debug.apk` statik olarak incelendi. SHA-256: `622cf95ba8517d29296ff8a625a6731fe95847a72c49be2ded455278113b11d1`.
- REA artifact inventory: 1.635 dosya occurrence, 1.396 node, 0 bütünlük çelişkisi (`ev_a31de6ca1c7553a229ff64c895ef2ffbd51e5d1e85755747286c38664ba9d750`). Bu ZIP merkez dizini kapsamıdır; APK imzasını doğrulamaz.
- REA Android package summary: `org.ferdidrgn.hudaquran`, sürüm `1.21.6` (`26`), minSdk 24, targetSdk 36. `INTERNET`, konum, mikrofon, bildirim ve diğer izinler manifestte var (`ev_cc415600d49acfa9a19bc43e85494d2ea2f27520124a37d93fe5c1c7758b1d69`). İzin beyanı kullanıcı izni veya ağ isteği başarısı anlamına gelmez.
- REA sınıf envanteri `org.ferdidrgn.hudaquran.data.remote.QuranFoundationApi` ve `OpenFoodFactsApi` sınıflarını buldu. QuranFoundationApi içinde `chapterAudio`, `chapterReciters`, `chapters`, `recitations`, `search`, `tafsirs`, `translations` ve `verses` yöntemleri görüldü. Bu, bağlayıcıların APK'ya girdiğine ilişkin statik kanıttır; sunucu kimlik bilgisi, endpoint yanıtı ve ekran akışı kanıtı değildir.

## Yan sekmelerle ilişki

| Kaynak | Statik REA sonucu | Açık doğrulama |
|---|---|---|
| Quran Foundation | Bağlayıcı sınıfı ve yöntemleri APK'da mevcut. | Proxy üretim kimliği ve 114 sure için canlı istek. |
| RapidAPI araması | Bu APK incelemesi RapidAPI aboneliği veya sağlayıcı kalitesi göstermez. | Ücretsiz kota, veri lisansı ve gerçek yanıt her sağlayıcı için ayrıca doğrulanmalı. |
| Fawaz Quran API | İlk APK yeni Fawaz çalışmasından önce paketlenmişti; aşağıdaki ikinci inceleme yeni sınıfları doğruladı. | Canlı CDN yanıtı ve karşılaştırma ekranı çalışma testi. |
| api-docs.io | Bir OpenAPI doküman önizleme aracı; içerik sağlayıcısı değildir. | Ürün entegrasyonu gerekmiyor. |

REA statik analizinden canlı API veya lisans izni sonucu çıkarılmadı. Canlı ağ akışı ve kullanıcı ekranı ayrı çalışma testi gerektirir.

## Yeni APK ile ikinci inceleme

Birleşik derlemeden sonra aynı telefon APK yolu yeniden açıldı. Yeni SHA-256 `d4578619a5ac2e543f1ef9dd53864f74f79be574fe4d4c8bbcaaf4f70609e15f`. REA artifact inventory 1.635 dosya occurrence ve 0 bütünlük çelişkisi verdi (`ev_7af0ebe6e5292bebfbe2275c449ef9cfd4ab0d427184241e98b3a94114333e5b`).

REA sınıf aramasında `org.ferdidrgn.hudaquran.data.remote.FawazQuranApi`, `FawazEdition` ve `org.ferdidrgn.hudaquran.ui.surahdetail.SurahDetailScreenKt` yeni APK'da bulundu. `FawazQuranApi` yöntem envanteri `editions`, `chapter` ve `fetchChapter` yöntemlerini gösteriyor. Bu yalnız yeni kodun APK'ya paketlendiğini doğrular; CDN yanıtının çalıştığını, seçilen çevirinin doğruluğunu veya ekranın cihazda açıldığını kanıtlamaz.
