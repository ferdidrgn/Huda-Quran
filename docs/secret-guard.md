# Hedefli sır koruması

`node scripts/check-secrets.mjs --staged` commit adayının Git index içeriğini tarar; çalışma kopyasında sonradan yapılan temizleme, index'teki sırrı gizleyemez. `--tracked` CI için Git tarafından takip edilen çalışma kopyası dosyalarını tarar. Ignored/untracked dosyalar otomatik dahil edilmez. Takipli fakat silinmiş dosyalar atlanır; beklenmeyen okuma/Git hatası geçiş sayılmaz.

Kurallar özel anahtar PEM başlıkları, AWS erişim anahtarı biçimleri, GitHub/Anthropic/OpenAI sunucu token biçimleri ve yanlışlıkla eklenen `.env`/keystore kapsayıcılarıyla sınırlıdır. `.env.example` örnek kapsayıcısı izinlidir, fakat içerikte gerçek token biçimi varsa yine işaretlenir. Firebase istemci yapılandırması, RevenueCat public SDK tanımlayıcısı ve normal API kurulum metni yalnız adından dolayı sır sayılmaz. QF OAuth ve imza sırları ortam/secret manager üzerinden verilmelidir; mevcut `.gitignore` bunun için ek savunmadır, taramanın yerine geçmez.

Çıktı dosya yolu ve kural adını içerir; eşleşen değer, kaynak satır veya Git hata metni yazdırılmaz. Çıkış0 temiz,1 tespit,2 tamamlanamayan taramadır. Binary (NUL içeren),10 MiB üzeri ve tracked modunda sembolik bağlantı dosyaları taranmaz; atlanan toplam ayrıca raporlanır. Araç UTF-8 kaynak taraması için hedefli bir korumadır; bütün gizli anahtar türlerini, entropik/şifrelenmiş sırları veya Git geçmişini denetlediğini iddia etmez. Tespit edilen gerçek sır silinmekle yetinilmemeli, sağlayıcıdan iptal edilip yenilenmelidir.

## Yerel hook

Node.js ve Git PATH'te olmalıdır. Depoda yerel olarak etkinleştirme:

```sh
git config core.hooksPath .githooks
```

Linux/macOS'ta hook çalıştırılabilir olmalıdır (`chmod +x .githooks/pre-commit`). Git'e eklerken executable bitini korumak için `git add --chmod=+x .githooks/pre-commit` kullanılabilir. Windows Git hook'u Git'in shell'i ile çalıştırır. Bu geliştirme işlemi global veya yerel Git hook yapılandırmasını değiştirmedi; hook dosyası incelemeye hazırdır.

## CI ve davranış testleri

Checkout sonrasında Node bulunan işte:

```sh
node --test scripts/check-secrets.test.mjs
node scripts/check-secrets.mjs --tracked
```

İstenirse `actions/setup-node` ile deponun kullandığı Node 22 sürümü açıkça kurulabilir. CI tarafından takipli kaynaklar taranır; commit'i yerelde `--no-verify` ile atlamak CI kontrolünü atlamaz.

Doğrulama 9 Aralık 2026: beş test geçti. Geçici Git depoları staged/working-tree ayrımı, ignored dosya sınırı, public tanımlayıcılar, sentetik özel anahtar, binary atlama, hassas kapsayıcı ve geçersiz CLI argümanlarını kontrol eder; gerçek anahtar kullanılmaz. Mevcut 659 takipli yolda 0 tespit; 209 binary/büyük/sembolik dosya atlandı. Bu sayılar sonradan dosyalar commit edildiğinde değişebilir.
