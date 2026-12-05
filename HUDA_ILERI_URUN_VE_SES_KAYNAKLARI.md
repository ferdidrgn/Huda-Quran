# Huda Quran · İleri ürün işleri ve ses kaynakları

30 Kasım 2026. Vaktelya Pro karşılaştırmasının dayanağı önceki statik APK matrisi. Rakiplerin yayımladığı ürün özellikleri ayrı kanıt olarak kullanıldı. Vaktiyle, karşılaştırmaya alınan ayrı bir üründür.

## Ses için gerçek kaynak listesi

| İhtiyaç | Kaynak | Uygulama kararı |
|---|---|---|
| Kıraatçı, sure, ayet ve kelime sesi | [Quran Foundation Audio API](https://api-docs.quran.com/docs/sdk/javascript/audio/) ve [kullanım koşulları SSS](https://api-docs.quran.com/docs/tutorials/faq/) | QuranicAudio ve belirtilen CDN’ler için ilk tercih. Kıraatçı ve kaynak atfı göster. Kullanıcının istediği indirmeler özel cihaz depolamasında tutulabilir. İlgili içerik için senkron, silme ve yenileme koşulları uygulanır. |
| Alternatif kıraat ve rivayet kataloğu | [MP3Quran v3](https://www.mp3quran.net/id/api), [ayet zamanları](https://mp3quran.org/id/timing-api) | Katalog ve zamanlama adayı. Genel API erişimi ile indirme ve yeniden yayın iznini ayrı ayrı doğrula. Staging API’yi üretim kaynağına bağlama. |
| Ayet başına alternatif kayıt ve segment adayları | [Quranic Universal Library](https://github.com/TarteelAI/quranic-universal-library), [EveryAyah](https://everyayah.com/) | Kayıt, segment ve metin kaynaklarının koşullarını tek tek kayda al. Her koleksiyonu kendi kaynağıyla eşleştir. |
| Esmâ toplu dinleme | [Wikimedia Commons kaydı](https://commons.wikimedia.org/wiki/File:Asma_Ul_Husna.ogg) | Projede kullanılan toplu kayıt. 99 ayrı kayıt sunmak için ayrıca kaynak bulunmalı veya toplu kayıt insan kontrolüyle 99 zaman aralığına bölünmeli. |
| Ezan seçenekleri | [Adhan.ogg, CC0](https://commons.wikimedia.org/wiki/File:Adhan.ogg), [Azan.ogg, CC BY-SA 4.0](https://commons.wikimedia.org/wiki/File:Azan.ogg), [İstanbul saha kaydı, CC0](https://commons.wikimedia.org/wiki/File:Adhan_in_Istanbul.webm) | İlk iki dosya dinleme ve bildirim değerlendirmesi için aday. İstanbul kaydı 50 saniyelik video ve ortam sesi içeriyor. Kayıt bütünlüğü, ses seviyesi, eser bilgisi ve iOS bildirim kısıtları kontrol edilecek. |
| Kur’an öğretmeni kaydı ve video ders | Öğretmenin doğrudan yayınladığı lisanslı dosya veya [YouTube resmî oynatıcı koşulları](https://developers.google.com/youtube/terms/developer-policies) | Video, izinli resmî oynatıcıda açılabilir. Çevrimdışı ders ve uygulama içi ses için öğretmenin doğrudan verdiği dosya, altyazı ve yayın izni gerekir. |

## Kıdemli ekiplere ileri görevler

| Lider ve öncelik | Gözlenen fark ve görev promptu | Kabul kanıtı |
|---|---|---|
| Baş Ses Sistemleri Mimarı · P0 | Mevcut Huda oynatıcısı ayet vurguluyor. Sure kaydını Quran Foundation kelime segmentleriyle eşleştir. Zaman çizgisini seek, hız, tekrar ve kesinti boyunca koru. | Bir surede dinleme, ileri sarma ve A–B tekrarı aynı kelimeyi vurgular. Segment yoksa ayet vurgusu sürer. [API şeması](https://api-docs.quran.com/docs/content_apis_versioned/4.0.0/chapter-reciter-audio-file/) |
| Baş İçerik Dağıtım Mimarı · P0 | Kıraat paketi manifesti ve cihaz indirme kuyruğunu tasarla. Sure, kıraatçı/rivayet, dosya sürümü, atıf, yarım indirme ve silme durumunu yönet. TV/araç medya kataloğuna gerçekten indirilen kayıtları sun. | Bağlantı kesintisi sonrası devam, eski sürüm değiştirme ve kullanıcı silme akışlarının cihaz kanıtı. |
| Kıdemli Öğrenme Sistemleri Mimarı · P0 | Altı dersin tamamlanma işaretini ders planı, dinle/tekrar et, seviye kontrolü ve gecikmeli alıştırmaya genişlet. Öğretmen kaydını Arapça/Türkçe zamanlı altyazıya bağla. | Bir kaynaklı ders, örnek ses, altyazı, alıştırma ve cihazda ilerleme ile baştan sona çalışır. |
| Kıdemli Hafızlık ve Konuşma Mühendisi · P1 | Tarteel’in mushafı gizleyerek ezberden okuma ve kelime hatası geri bildirimi akışını referans al. İlk dilim, kayıt ve örnek kıraat arasında kullanıcı kontrollü karşılaştırma. Sonraki dilimde izinli veriyle kelime hizalama fizibilitesi. | Yerel kayıt izinle başlar, silinebilir ve dilim bazında dinlenebilir. Kelime değerlendirmesi ancak bağımsız doğrulamadan sonra açılır. [Tarteel ürün açıklaması](https://tarteel.ai/blog/introducing-mistake-detection/) |
| Baş Konum ve İbadet Deneyimi Mimarı · P1 | Vaktiyle’deki cemaate yetişme planından esinlen. Kullanıcı hazırlık ve yürüyüş süresini seçsin. Camiye ait doğrulanmış cemaat saati varsa kaynak ve güncellik göster. | Örnek senaryoda alarm saati doğru, kaynak süresi geçmişse durum görünür, şehir aramasında koordinat izni istenmez. [Vaktiyle ürün sayfası](https://vaktiyle.app/) |
| Kıdemli Saat ve Otomotiv Mimarı · P1 | Wear OS’ta ağsız vakit kartı ve telefonla son dinlenen ayet aktarımı. Auto ve AAOS için kıraatçı, indirilen sure ve devam et akışını kendi medya kataloglarında tamamla. | Bağlı ve bağlantısız saat senaryosu, ayrı Auto DHU ve AAOS cihaz kanıtı. |
| Kıdemli Medya ve Paylaşım Mühendisi · P1 | 9:16 görsel paylaşımı, zamanlı kelime vurgusu ve altyazı ile kısa ayet klibine genişlet. Çıktıda sure/ayet, kıraatçı ve kaynak gözüksün. | Arapça taşmaz, ses kaynağı klibe izin verir, zamanlı metin sesten ayrışmaz ve ekran okuyucuya metin alternatifi sunulur. |
| Kıdemli Etkileşim ve 3B Tasarım Lideri · P2 | Cami mimarisini öğreten özgün, etkileşimli 3B sahne tasarla. Telefon ve webde mihrap, minber, avlu gibi bölümler bilgi noktalarıyla keşfedilsin. | Sahne klavye ve dokunmatikle çalışır. Düşük donanımda ve hareket azaltma tercihinde aynı içerik durağan görünümle okunur. |

Uygulama sırası. Önce TTS ve gerçek kıraat kaydını içerik modelinde ayır. Ardından tek sure üzerinde kelime zamanlaması, indirilebilir ses ve altyazılı öğretim dilimini uçtan uca doğrula. Yeni ses veya ders ekleneceğinde manifestte kaynağı, hak sahibi bilgisi, çözümlenen dosya, sürüm, kullanım türleri ve kontrol tarihini tut.
