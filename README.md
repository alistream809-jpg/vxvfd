# Ultimate Economy (Minecraft 1.20.1 · Forge 47.x · Java 17)

Sunucu taraflı ekonomi: oyuncu başına kalıcı bakiye, `/shop`, `/sell`, `/pay`, `/balance`, `/moneyadmin`
ve sağ üstte bakiye HUD'ı.

## JAR nasıl alınır

### Yöntem 1 – GitHub Actions (kurulum gerektirmez)
1. GitHub'da yeni bir depo oluştur ve bu klasörün **tüm içeriğini** (`.github` klasörü dahil) yükle / push et.
2. Depoda **Actions** sekmesi → **Build mod JAR** → çalışmanın bitmesini bekle (ilk seferde 5–10 dk).
3. Çalışmanın sayfasında **Artifacts → UltimateEconomy-jar** dosyasını indir, zip'i aç.
4. İçindeki `ultimateeconomy-1.0.0.jar` dosyası modundur.

### Yöntem 2 – Kendi bilgisayarında
Gereken: **JDK 17** ve internet.

    ./gradlew build        # Windows: gradlew.bat build

JAR: `build/libs/ultimateeconomy-1.0.0.jar`
Geliştirme sunucusu: `./gradlew runServer` · istemci: `./gradlew runClient`

## Kurulum
JAR'ı hem **sunucudaki** hem **oyuncuların** `mods/` klasörüne koy (Forge 1.20.1 · 47.2.0 veya üstü).
Mod, istemcide HUD ve arama kutusu için gereklidir.

## Komutlar
| Komut | Açıklama |
|---|---|
| `/shop` | Mağazayı açar (kategoriler, arama, sayfalama, miktar seçimi, onay) |
| `/shop search <metin>` | Doğrudan arama |
| `/sell` | Satış menüsü (1/8/16/32/64, Sell All, onay ekranı) |
| `/balance` | Bakiyeni gösterir |
| `/pay <oyuncu> <miktar>` | Para gönderir |
| `/moneyadmin set\|add\|remove <oyuncu> <miktar>` | Sadece op (seviye 2) |
| `/moneyadmin reloadprices` | `prices.json` dosyasını yeniden yükler |

## Ayarlar
* `config/ultimateeconomy/prices.json` – her eşya için `buy` ve `sell` fiyatı (dolar). İlk açılışta
  kayıt defterindeki tüm vanilla eşyalar için otomatik oluşturulur. `buy: 0` = satılmaz, `sell: 0` = alınmaz.
  `sell` değeri `buy` değerinden büyükse otomatik olarak `buy`'a düşürülür (para basma açığını önler).
  Modlu eşyaları dosyaya elle ekleyebilirsin (`"modid:item": {"buy": 10, "sell": 4}`).
* `config/ultimateeconomy-common.toml` – başlangıç parası (100), maksimum bakiye, varsayılan satış oranı (0.4).
* `config/ultimateeconomy-client.toml` – HUD'ı aç/kapat ve kenar boşlukları.

Varsayılan fiyatlar kural tabanlı üretilir (örnekler: Dirt 5, Cobblestone 3, Oak Log 8, Iron Ingot 25,
Gold Ingot 40, Diamond 150, Emerald 100, Netherite Ingot 1000, Bread 10, Apple 8). Sunucunu açmadan önce
`prices.json` dosyasını gözden geçirip kendi ekonomine göre ayarlaman önerilir.

## Güvenlik tasarımı
* Bakiyeler sunucuda `SavedData` içinde **cent (long)** olarak tutulur; ondalık hata yoktur, negatif olamaz.
* İstemci yalnızca kendi bakiyesinin kopyasını alır (görüntü için); para hesabını hiçbir paket değiştirmez.
* GUI menüleri vanilla tıklama mantığını hiç çalıştırmaz: eşya alınamaz, konulamaz, shift-click/sürükleme çalışmaz.
* Satın almada fiyat, bakiye ve envanter yeri tıklama anında yeniden kontrol edilir; yer yoksa para alınmaz.
* Sadece NBT'siz (hasarsız, büyüsüz, isimsiz) eşyalar satılabilir; zırh/eldeki ikinci el slotu satışa dahil edilmez.

## Test listesi (oyun içinde bir kez çalıştır)
1. Yeni oyuncu `$100` ile başlar; HUD sağ üstte görünür.
2. `/shop` → Blocks → Dirt → miktar → onay: bakiye düşer, eşya envantere gelir, HUD anında güncellenir.
3. Bakiye yetersizken satın al: kırmızı hata, para/eşya değişmez.
4. Envanteri doldur, satın al: "yeterli yer yok" hatası, para alınmaz.
5. `/sell` → eşya seç → 8 sat → onay; Sell All → onay.
6. İki oyuncuyla `/pay`: her ikisinin HUD'ı doğru güncellenir.
7. Sunucuyu kapat/aç (veya oyuncu çık/gir): bakiye korunur.
8. `/moneyadmin set/add/remove` ve `reloadprices`.
