# Huda Quran API entegrasyon sprinti — 3 Aralık 2026

## İncelenen dört açık sekme

1. [Quran Foundation Content API](https://api-docs.quran.com/docs/content_apis_versioned/4.0.0/chapter-reciter-audio-file/): Sure kıraati, sure ve kelime zamanları; resmî proxy ve OAuth gerekir. Prelive yalnız 1–2. sureleri içerir.
2. [RapidAPI “quran” araması](https://rapidapi.com/search?term=quran&sortBy=ByRelevance): 15 ayrı üçüncü taraf ürünü listeler; arama görünürlüğü, ücretsiz plan veya veri lisansı kanıtı değildir.
3. [fawazahmed0/quran-api](https://github.com/fawazahmed0/quran-api): Açık CDN JSON uçları, editions/info/fonts ve sure/ayet/cüz/sayfa bölümleri. Repo lisansı ile çeviri sahiplerinin hakları ayrı denetlenir; README bazı OCR çevirilerinin hata içerebileceğini söyler.
4. [api-docs.io](https://api-docs.io/): Stoplight OpenAPI/RAML önizleme aracıdır; kendisi Kur’an, vakit veya helal ürün veri servisi değildir.

## Yürütme gerçeği

Ruflo `hierarchical-mesh` swarm ID: `swarm-1796259504130-a8vg8f`. Aşağıdaki 20 uzman **görev kaydı** oluşturuldu. `agent_execute` denemesi ANTHROPIC_API_KEY / OPENROUTER_API_KEY / OLLAMA_API_KEY yokluğu nedeniyle başlamadı; bu kayıtlar çalışan 20 ajan değildir. Gerçek kod/araştırma işleri aynı anda en çok üç yerel alt ajan ve koordinatörle yürütülür.

## 20 kıdemli görev ve kabul promptu

Her uzmana ortak prompt: “Use the user-open primary source and current repository. Verify exact endpoint, no-cost access, attribution/license, response schema, and platform fit. Own only assigned files. Implement one bounded feature when legal and technically usable; add a meaningful check. Report source URL, changed files, build/runtime evidence, and remaining credentials or deployment gates. Do not invent API availability or religious rulings.”

| # | Senior title | Specialized prompt | Durum |
|---|---|---|---|
| 1 | Principal API Program Director | Own the API inventory, free-tier gate, and 20-workstream acceptance matrix. | IN PROGRESS |
| 2 | Quran Foundation OAuth Architect | Audit proxy scopes, token caching, and production credential gate. | REVIEW |
| 3 | Senior Quran Content Engineer | Map Quran Foundation chapters, verses, translations, tafsir endpoint schemas. | TODO |
| 4 | Arabic Search Engineer | Map quick/advanced Quran Foundation search and pagination. | TODO |
| 5 | Recitation Systems Engineer | Map chapter reciter IDs, segment timing and playback alignment. | TODO |
| 6 | Word Timing Engineer | Validate millisecond timing and word index contract. | TODO |
| 7 | Open Data Licensing Counsel | Separate repository Unlicense from translation copyright and attribution. | TODO |
| 8 | Multilingual Catalog Engineer | Discover edition list and language/translator metadata. | TODO |
| 9 | KMP Translation Engineer | Implement safe selected translation fallback with source labels. | REVIEW |
| 10 | Offline Quran Data Engineer | Design bounded caching and integrity for public edition data. | TODO |
| 11 | API Marketplace Analyst | Audit all 15 Quran RapidAPI search results and free plans. | REVIEW |
| 12 | Turkish Prayer Data Engineer | Verify Turkey Islamic Services Diyanet provenance and free tier. | TODO |
| 13 | Islamic Utility Engineer | Verify prayer/qibla/esma/hadith overlap and data quality. | TODO |
| 14 | Halal Certification Analyst | Check barcode claims against certifier identity and validity. | TODO |
| 15 | Arabic Morphology Engineer | Assess Quran root-search API correctness and attribution. | TODO |
| 16 | Religious Content Safety Lead | Assess generative fatwa/chat risk and sourced-answer policy. | TODO |
| 17 | OpenAPI Tooling Architect | Identify api-docs.io as preview tool and useful spec workflows. | TODO |
| 18 | Senior Quran Data QA | Build ayah count, text, ordering and language regression checks. | TODO |
| 19 | Cross Platform QA Lead | Verify Android/iOS/web/TV/Wear/AAOS availability and graceful fallback. | TODO |
| 20 | Principal Release Security Engineer | Audit secrets, rate limits, cache, privacy and release gates. | TODO |

## Kabul kapıları

- Ücretsiz kota, abonelik, ödeme kartı ve ticari yeniden kullanım izni ayrı sütunlarda doğrulanır. Belgelenmeyen değerler `unknown` kalır.
- Ayet metni, sure/ayet numarası ve meal kaynak/çevirmen bilgisi yanlış eşleşirse kullanıcıya gösterilmez.
- Gizli API anahtarı mobil/web istemcisine konmaz; proxy kullanılacaksa endpoint, kapsam ve oran sınırı tanımlanır.
- İçerik kaynağı, çevirmen ve bilinen lisans bağlantısı UI'da görünür. Yapay zekâ çıktısı fetva veya helal sertifikası olarak sunulmaz.
- Son karar telefon/TV/AAOS/Wear/web hedef derlemesi, ilgili test, mümkünse cihaz/gerçek API yanıtıyla doğrulanır.

## Bu turdaki gerçek teslimler

- Quran Foundation proxy'si route başına en dar Content kapsamını istiyor. Yinelenen, boş ve sınır dışı sorgu parametreleri upstream'e geçmiyor. `npm test --prefix functions`: 5/5 başarılı. Üretim API kimliği ve deploy hâlâ gerekli.
- Fawaz Quran API katalogu ve sure JSON biçimi resmî GitHub verisiyle doğrulandı. Sure ekranına kullanıcı isteğiyle çalışan, çevirmen/dil aramalı karşılaştırma eklendi. Ayet sıra/sayı kontrolü, `.min.json` → `.json` dönüşü, özgün kaynak, OCR/hak uyarısı ve RTL yönü var. Katalog ve Fâtiha sure JSON'u tarayıcıda görüldü; gerçek cihaz akışı ve tüm çeviri hakları doğrulanmadı.
- RapidAPI'deki 15 sonuç [ayrı denetim tablosunda](HUDA_API_MARKETPLACE_AUDIT.md). İki ücretsiz kota doğrulandı; abonelik/API anahtarı ve veri yeniden kullanım izni gereği nedeniyle doğrudan üretim bağlantısı yapılmadı.
- REA statik APK incelemesi [kanıt notunda](HUDA_REA_API_EVIDENCE.md). Son telefon APK'sında Fawaz bağlayıcısı ve karşılaştırma ekranı sınıfları doğrulandı; canlı CDN/ekran davranışı açık.
- Ortak kapı: `build/huda-api-final-build.log` içindeki telefon/TV/AAOS/Wear debug APK, web JS/Wasm ve Android host testleri `BUILD SUCCESSFUL in 38s`.
