# UI denetimi: altı ana ekran

9 Aralık 2026. Salt okunur kaynak incelemesi; yalnız bu rapor oluşturuldu. Ana sayfa, sure listesi, arama, favoriler, kıraatçılar ve ayarlar incelendi. Satırlar bu çalışma dalının inceleme anına aittir. APK üzerinde görsel/klavye/ekran okuyucu doğrulaması yapılmadı; aşağıda kaynakta kesin görülen davranışlar ile cihazda tekrar üretilecek düzen riskleri ayrılmıştır.

Öncelik: P1 temel görevde takılma; P2 yanlış/eksik içerik veya belirgin kullanılabilirlik; P3 ikincil erişilebilirlik/iyileştirme. Çözümler mevcut animasyonları korur. Bir ekranın tasarımını tüm sayfalara kopyalamak önerilmez.

## P1 — Favori ayet yükleme hatası sonsuz göstergeye dönüşüyor

- **Ekran/tetikleyici:** Favoriler/Ayetler; favori sure ayrıntısı ağdan veya depodan yüklenemez.
- **Kanıt:** `shared/src/commonMain/kotlin/org/ferdidrgn/hudaquran/ui/favorites/FavoritesScreen.kt:94` effect yüklemeyi başlatıyor; `:99` hata `getOrNull()` ile kayboluyor; `:104` genel isLoading bitiyor; `:274` ayrıntısı eksik her satır koşulsuz CircularProgressIndicator gösteriyor. Satır düzeyinde hata veya tekrar deneme bulunmuyor.
- **Etki:** İşlem bitmiş olsa bile kullanıcı yükleme sürüyor sanıyor; ses düğmesi gelmiyor ve kurtarma yolu yok.
- **Küçük çözüm:** Eksik sure kimlikleri için başarısız/yükleniyor ayrımı ve satır veya bölüm tekrar denemesi tut. Yüklenmiş favorileri koru; hata mesajını kullanıcı diliyle göster. CancellationException'ı hata sonucuna çevirmeden yeniden fırlat.
- **Kontrol:** Bir favori sure yüklemesini başarısız yap; diğer kartlar okunur kalsın, gösterge sonlansın ve retry ile içerik gelsin.

## P1 — Yüklenmeden seçilen favori hadis ayrıntısında çıkmaz

- **Ekran/tetikleyici:** Favoriler/Hadisler; ayrıntı indirilirken kartı aç veya indirmesi başarısız bir favoriyi seç.
- **Kanıt:** `FavoritesScreen.kt:298` selectedId varsa dal değişiyor; `:303` yalnız gösterge çiziliyor ve `:307` erken return var. Eksik hadisleri yükleyen LaunchedEffect ancak `:310` sonrasında bulunuyor. Satır kartının `:337` onSelect eylemi ayrıntı mevcut olmasına bağlı değil.
- **Etki:** Seçim, liste effect'ini kompozisyondan çıkarıp yüklemeyi iptal edebilir. Ayrıntı dalında yeni yükleme/hata/geri eylemi yok; ekran içi geri başlığı da ayrıntı gelmeden çizilmiyor.
- **Küçük çözüm:** Ayrıntının yükleme sahibi seçili kimlikle çalışsın; yükleme/hata halinde de geri başlığı ve retry çizilsin. Önbellekteki ayrıntıyı hemen göster. Liste yüklemesini seçilen kimliğin tek veri kaynağı yapma.
- **Kontrol:** Gecikmeli/başarısız get(id) sırasında karta dokun; içerik gelsin veya geri/retry erişilebilir olsun.

## P2 — Arama ve filtreler içerikten geri dönünce sıfırlanıyor

- **Ekran/tetikleyici:** Sure listesinde arayıp sure aç/geri dön; genel arama sonucundan geri dön; kıraatçı sorgusunu yazıp sayfayı değiştir; favorilerde sekme seçip geri gel.
- **Kanıt:** `ui/surahlist/SurahListScreen.kt:82` query ve `:83` filter; `ui/search/SearchScreen.kt:53` query; `ui/reciters/RecitersScreen.kt:77` query; `FavoritesScreen.kt:89` selectedSection yalnız remember ile tutuluyor. `App.kt:439` yalnız geçerli screen için when dalı çiziyor. `ui/navigation/AppNavigator.kt:6` back stack yalnız Screen değerleri içeriyor; bu host'ta destination başına SaveableStateHolder bulunmuyor.
- **Etki:** Kullanıcı aynı içeriği tekrar bulmak zorunda; yeni açılış animasyonu bu veri kaybını görsel olarak yeniden yükleme gibi hissettirebilir.
- **Küçük çözüm:** Sorgu/filtre/sekme ve gerekiyorsa liste konumunu ekran giriş kimliğine bağlı sakla. Destination başına SaveableStateHolder + uygun rememberSaveable veya mevcut mimaride state sahibi kullan; yalnız rememberSaveable eklemenin dispose olan destination'ı tek başına koruduğunu varsayma. Mevcut giriş animasyonunu bu state'ten bağımsız tut.
- **Kontrol:** Sorgu/sekme/kaydırma konumunu seç, ayrıntıya gir ve dön; state korunurken animasyon metni veya seçimi sıfırlamasın.

## P2 — Favori meal/kayıt ayrıntısı seçime göre eskimeyebilir

- **Ekran/tetikleyici:** Favorileri yükle, ayarlarda meal veya kıraatçı değiştir; aynı kompozisyon yaşamaya devam ederken favori kartını kullan.
- **Kanıt:** `FavoritesScreen.kt:87` detailsCache yalnız sure numarası anahtarlı. `:94` effect yalnız distinctSurahs ile anahtarlanmış; `:95` cache'teki sureleri atlıyor. `:100` mevcut meal/kıraatçı seçimi yalnız istek sırasında okunuyor. `:240` civarı oynatma cached ayah kuyruğunu güncel preferences.selectedReciter ile birlikte kullanıyor.
- **Etki:** Seçilen meal değişse de eski metin veya ses kuyruk verisi kalabilir. Yeniden kompozisyonda cache tamamen silinmesi bu kusuru bazı navigasyonlarda gizleyebilir.
- **Küçük çözüm:** İlgili tercihleri gözlenebilir state olarak al; effect ve cache kimliğini içerik seçimiyle eşleştir. Yeni içerik yüklenirken eskisini anlaşılır güncelleme durumuyla koru.
- **Kontrol:** Aynı favori için meal ve kıraatçı değiştir; görünen metin ve çalan kayıt yeni seçimle eşleşsin.

## P2 — Sure filtre satırı dar/büyük yazıda yatay taşma riski

- **Ekran/tetikleyici:** 320 dp pencere, %200 sistem yazı boyutu veya uzun dil etiketleriyle sure listesi.
- **Kanıt:** `SurahListScreen.kt:163` üç FilterPill sarmalanmayan ve yatay kaydırılmayan bir Row içinde. Ortak `ui/components/HudaSearchField.kt:138` her pill'e iki tarafta 18 dp padding ekliyor. Sure satırındaki Arapça ad da `SurahListScreen.kt:307` ağırlıksız tek satır, Latin başlık alanı ise `:259` weight(1f) ile kalan alana sıkışıyor.
- **Etki:** Son filtre erişim dışında kalabilir; uzun Arapça ad Latin adı/meal anlamını çok daraltabilir. Bu bir ölçüm riski; cihazda piksel taşması henüz görülmedi.
- **Küçük çözüm:** Filtreleri FlowRow veya mevcut tasarım dilinde yatay kaydırılabilir kapsayıcıya al. Satır genişliği ve yazı ölçeğine göre Arapça adı ayrı satıra geçiren tek yerel breakpoint uygula; anlamlı metni küçülterek kurtarma.
- **Kontrol:** Üç filtre dokunma ve klavyeyle erişilebilir; uzun adlarda iki yazı sistemi okunabilir olsun.

## P2 — Ana sayfa ders kartının sabit yüksekliği büyük metni kesiyor

- **Ekran/tetikleyici:** Web ana sayfa ders şeridi; uzun başlık veya %200 yazı ölçeği.
- **Kanıt:** `ui/home/HomeScreen.kt:1146` kart 232 × 150 dp; `:1158` 18 dp iç boşluk; `:1167` esnek spacer; `:1173` başlık ve `:1181` özet ikişer satırla sınırlanıyor.
- **Etki:** Dört metin satırı, sıra etiketi ve boşluklar büyüdüğünde 114 dp kullanılabilir yüksekliğe sığmaz; kırpılma veya çok erken ellipsis oluşur. Cihazda doğrulanmalı.
- **Küçük çözüm:** Minimum yükseklik + içeriğe göre büyüyen kart kullan veya başlık/özet hiyerarşisini yerel olarak yeniden düzenle. Şeridin animasyonu ve tıklama davranışını koru.
- **Kontrol:** Uzun ders başlığı ve büyük yazıda sıra, başlık, özet birbirinin üstüne binmesin; dokunma alanı görünür içerikle eşleşsin.

## P2 — Ana sayfa kıraatçı yükleme hatasında sonsuz bekleme

- **Ekran/tetikleyici:** Ana sayfa kıraatçı isteği başarısız veya boş döner.
- **Kanıt:** `HomeScreen.kt:218` getReciters sonucunda yalnız onSuccess var; ayrı loading/error state yok. `:617` reciters.isEmpty() her durumda gösterge çiziyor.
- **Etki:** İstek bittikten sonra da bekleme göstergesi kalır. Ayrı RecitersScreen'de hata/retry bulunması ana sayfadaki yanlış durumu düzeltmez.
- **Küçük çözüm:** Kısa yükleniyor/boş/hata ayrımı, görünür yeniden deneme ve mevcut “tümünü gör” yolu ekle. Var olan kart/şerit hareketini koru.
- **Kontrol:** Boş, timeout ve başarısız istekten sonra gösterge sonlansın; kullanıcı kıraatçı sayfasına geçebilsin.

## P2 — Ana sayfada koşullu bloklar konumsal lazy kimliğini kaydırıyor

- **Ekran/tetikleyici:** Tema tanıtımını kapatmak veya reklam kaldırma hakkı nedeniyle reklam bloklarının listeden çıkması.
- **Kanıt:** `HomeScreen.kt:315`, `:345`, `:407` ve sonraki pek çok grid item'ında key yok. `:337` tema tanıtımı koşullu; `:603` ve `:639` reklamlar koşullu. Kıraatçı LazyRow `:629` items(reciters.take(10)) için de domain key yok.
- **Etki:** İndekse bağlı item kimliği değişebilir; liste sabitlemesi, iç remember state'i veya giriş animasyonu durumu yanlış blokla ilişkilendirilebilir. `StaggeredEntrance.kt:38` animasyon hakkını giriş saatine göre remember eder, `:43` progress state'ini saklar; kimlikten bağımsız doğru state koruması garantilemez.
- **Küçük çözüm:** Her semantik ana sayfa bloğuna kalıcı key ve uygun contentType; kıraatçılara identifier key ekle. Yeni key'leri mevcut zaman sınırlı giriş sözleşmesiyle doğrula. Animasyonları kaldırma veya her scroll'da yeniden başlatma.
- **Kontrol:** Ortaya yakın kaydırılmışken tanıtım/reklam blokları kalksın; görünür içerik ve şerit konumu korunmalı, yanlış blok yeniden belirmemeli.

## P2 — Favorilerde dört eşit genişlikli sekme dar ekranda zayıf

- **Ekran/tetikleyici:** Dar pencere, %200 metin ve yüksek favori sayısı.
- **Kanıt:** `FavoritesScreen.kt:116` dört sabit TabRow sekmesi; `:120`, `:125`, `:130`, `:135` uzun etiket ile sayıyı aynı metinde taşıyor. Metinler ayrıca sabit Türkçe.
- **Etki:** Çok satırlı/çok dar sekmeler taranabilirliği azaltır; seçili bölüm anlaşılması zorlaşabilir. Kesin piksel sonucu cihazda kontrol edilmeli.
- **Küçük çözüm:** Kaydırılabilir sekme veya dar düzen için bölüm seçicisi; sayıyı erişilebilir etiket/badge ile koru. Metinleri mevcut localization tablosuna taşı. Sekme geçişine mevcut tasarım hareketini uygula.
- **Kontrol:** Her bölüm dokunma/klavye/ekran okuyucuyla seçilebilir; sayılar ve seçili durum anlaşılır olsun.

## P3 — Kıraatçı seçimi ekran okuyucuya seçili seçenek olarak iletilmiyor

- **Ekran/tetikleyici:** TalkBack/VoiceOver veya klavyeyle kıraatçı seçimi.
- **Kanıt:** `ui/reciters/RecitersScreen.kt:256` GlassSurface onClick seçiyor; `:299` seçili ikon contentDescription=null. Kart üzerinde selectable/selected/stateDescription semantiği yok. `:290` kayıt tipi altyazısı qf.* kayıtlarında seçili metninin yerini alıyor.
- **Etki:** Görsel tik ve renk mevcut olsa da qf.* seçili kaydı sesli kullanımda ayırt etmek zorlaşır. İç oynatma düğmesinin ayrı eylemi korunmalı.
- **Küçük çözüm:** Dış seçime RadioButton/selected semantiği ve açık seçili durum ekle; oynatma düğmesini ayrı odak/eğitimli eylem olarak tut. Kartın basış animasyonu kalsın.
- **Kontrol:** Seçili kıraatçı ve önizleme oynat/duraklat farklı anlamlarla anons edilmeli; birine basmak ötekini tetiklememeli.

## P3 — Ayarlar yön oku RTL'de ters yönü gösteriyor

- **Ekran/tetikleyici:** Arapça arayüzde herhangi bir NavigationRow.
- **Kanıt:** `ui/settings/SettingsScreen.kt:873` sabit “›” Text çiziliyor; otomatik aynalanan yön ikonu kullanılmıyor.
- **Etki:** Satır yerleşimi RTL'ye uyarlansa da ileri yön göstergesi sağa bakmaya devam eder.
- **Küçük çözüm:** Projedeki AutoMirrored yön ikonunu dekoratif description=null ile kullan; navigation row pressScale davranışına dokunma.
- **Kontrol:** Arapça ve Türkçede ileri yön, odak sırası ve tıklama sonucu tutarlı olsun.

## P3 — Arama alanında erişilebilir isim ve temizleme anlamı

- **Ekran/tetikleyici:** Genel arama, sure listesi ve kıraatçılarda ekran okuyucu; sorgu yazıldıktan sonra alan/temizle düğmesine odaklan.
- **Kanıt:** Ortak `HudaSearchField.kt:63` BasicTextField kullanıyor; placeholder yalnız value.isEmpty() iken ayrı Text olarak çiziliyor (`:91`). Alanın semantik label'ı yok. `:111` temizleme ikonu cdClose, yani kapat anlamını taşıyor. `:70` çağıranlarda onSearch verilmediğinden IME Done kullanılıyor; `SearchScreen.kt:83` onSearch callback'i sağlamıyor.
- **Etki:** Dolu alanın amacının anonsu ve “kapat” eyleminin sorguyu mu ekranı mı kapattığı belirsiz olabilir. IME Done'ın varsayılan davranışının bozuk olduğu iddia edilmiyor; platformda kontrol edilmeli.
- **Küçük çözüm:** Alan için kalıcı erişilebilir label, temizleme için yerelleştirilmiş “Aramayı temizle” adı; Search callback'i eklenirse açık focus/keyboard davranışı tanımla. Focus border animasyonu korunsun.
- **Kontrol:** Donanım Tab/Shift+Tab, Enter/IME, temizleme ve Escape/Back ile akış; yazılım klavyesi açıkken sonuçların erişimi test edilsin.

## Sağlam bulunan noktalar ve inceleme sınırı

- Sure, arama, favori ve kıraatçı ana içerik listelerinde domain kimliğine bağlı key'ler zaten var. ContentType eksikliği tek başına yanlış içerik kusuru olarak sınıflandırılmadı. Home'daki koşullu bloklar ayrı somut risk.
- SearchScreen `:89` sonuç alanını weight(1f) ile sınırlıyor; uzun liste için bu doğru. Surah/Reciters listesinde weight olmaması tek başına sonsuz constraint veya kesin taşma kanıtı değildir; bounded Column kalan alanı ölçer.
- Settings NavigationRow başlık/değer için weight ve minimum yükseklik kullanıyor; mevcut iki sütunlu tema düzeni büyük yazıyı tamamen sabit yüksekliğe sıkıştırmıyor. TextSizeSegmentedControl (`SettingsScreen.kt:776`) üç ağırlıklı seçenekle cihazda ayrıca izlenmeli, ölçmeden kritik taşma denmedi.
- StaggeredEntrance mevcut giriş zamanını kullanıyor ve reducedMotion desteği içeriyor. Sadece animasyon var diye state kaybı iddia edilmedi; destination state saklama ve lazy kimlik sorunları ayrı kanıtlandı.
- Kontrast oranı, dokunma hedefinin gerçek piksel alanı ve klavyenin alt içeriği kapatması bu incelemede ölçülmedi. App host'ta açık imePadding görülmedi; bu tek başına Android pencere inset davranışının hatalı olduğunu kanıtlamaz.

## APK ile sonraki doğrulama sırası

1. Favori hadis/ayet yüklemesini geciktir ve başarısız yap; takılma/geri/retry kontrolü.
2. Arama sonucu → sure → geri; sorgu, filtre ve kaydırma konumunu kontrol et.
3. 320/360 dp + %200 yazı: sure filtreleri, ders kartı, dört favori sekmesi, kıraatçı adı ve ayar seçenekleri.
4. Türkçe/Arapça + TalkBack/klavye: seçili kıraatçı, arama ismi/temizle, ayar yön oku.
5. Ana sayfa tanıtım/reklam state değişimi ve tekrar kaydırma: key/scroll/animasyon sürekliliği.

Bu rapor uygulama kodunu değiştirmez; çözümler ayrı küçük görevler halinde uygulanıp görünür sonuçları cihazda doğrulanmalı.