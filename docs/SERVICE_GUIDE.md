# Film Diary — Backend ve ortak servis sözleşmesi

Bu dosya üç servisin ortak çalışma kaydıdır. Aşağıda **mevcut** ve **planlanan** davranışlar ayrı tutulur. Yerel çalıştırma adresleri geliştirme içindir.

| Servis | Sorumluluğu | Rehber |
| --- | --- | --- |
| React | Detay ekranını ve öneri kartlarını gösterir. Spring'e HTTP isteği gönderir. | [Frontend](https://github.com/erenuguz/film-diary-frontend/blob/docs/service-guides/docs/SERVICE_GUIDE.md) |
| Spring Boot | Tarayıcı API'sini sunar. İçeriği katalogda doğrular, Python'u çağırır ve kart verisini tamamlar. | Bu dosya |
| FastAPI | Aday içerikleri seçer ve sıralı kimlik listesini Spring'e verir. | [Öneri servisi](https://github.com/erenuguz/film-diary-recommendation/blob/docs/service-guides/docs/SERVICE_GUIDE.md) |

## Bugünkü durum

- **Backend:** Java 17 hedefi, Spring Boot 4.1.2, Maven Wrapper, Web MVC, JDBC, PostgreSQL sürücüsü ve Actuator repoda. Docker Compose PostgreSQL 17'yi yerel 5433 portuna açıyor. Öneri API'si plan aşamasında.
- **Frontend:** Keşfet verileri yerel örneklerden geliyor. Film ve dizi kartları mevcut, detay adresleri geçici durum ekranı açıyor.
- **Python:** FastAPI'de MovieLens araştırma servisi mevcut. `/health` ve `/recommendations/{user_id}` model ve MovieLens verisine bağlı. Film Diary katalog önerisi için aşağıdaki iç uç nokta planlanıyor.

## Backend'i yerelde çalıştır

1. IntelliJ'de `pom.xml` içeren klasörü Maven projesi olarak aç. Java 17 ile başla. Maven, projenin Java bağımlılıklarını indirir ve uygulamayı derler.
2. Proje kökünde Git'in yok saydığı `.env` dosyasında `FILM_DIARY_DB_PASSWORD` değişkenini yerel bir parolaya ayarla. Docker Desktop açıkken `docker compose up -d` ve `docker compose ps` çalıştır. Docker PostgreSQL'i bir container içinde başlatır ve bilgisayardaki 5433 portunu container'daki 5432 portuna yönlendirir.
3. DBeaver'da PostgreSQL bağlantısı aç. Host `127.0.0.1`, port `5433`, veritabanı ve kullanıcı `film_diary` olsun. Aynı parolayla **Test Connection** çalıştır. SQL editöründe `SELECT current_database(), current_user;` iki sütunda da `film_diary` göstermeli.
4. IntelliJ'de **Run → Edit Configurations → Modify options → Environment variables** üzerinden `FILM_DIARY_DB_PASSWORD` değerini Spring çalıştırma yapılandırmasına ekle. **Store as project file** kutusunu boş bırak. Compose'un okuduğu `.env` ile IntelliJ'in Java uygulamasına verdiği ortam değişkeni iki ayrı ayardır.
5. `FilmDiaryBackendApplication` sınıfını çalıştır. IntelliJ HTTP Client veya tarayıcıdan [veritabanı sağlık adresini](http://localhost:8080/actuator/health/db) aç. `UP`, Spring'in kendi JDBC bağlantısının çalıştığını gösterir. DBeaver testinin başarılı olması yalnızca DBeaver'ın bağlantısını doğrular.

`Connection refused` için container ve portu, `password authentication failed` için kullanıcı ve parolayı kontrol et. Mevcut PostgreSQL volume'unda `.env` değişikliği tek başına kullanıcı parolasını güncellemez.

## İlk entegrasyon sözleşmesi — planlanan

Detay sayfasındaki **Benzer içerikler** bölümü bir içeriği başlangıç noktası alır. Demo kimliği `mediaType` + `id` çiftidir. Geçerli türler `movie` ve `series`. `id`, örneğin `interstellar` veya `dark` gibi mevcut URL metnidir. MovieLens kimlikleri kendi araştırma akışında kalır. Aynı slug iki türde bulunabilir.

### React → Spring Boot

```http
GET /api/contents/movie/interstellar/recommendations?limit=10
```

```json
{
  "items": [
    {
      "mediaType": "movie",
      "id": "arrival",
      "title": "Arrival",
      "year": 2016,
      "genres": ["Bilim Kurgu", "Gizem"],
      "posterUrl": "/images/posters/arrival.jpg",
      "rating": 8.1
    }
  ]
}
```

Her kartta `mediaType`, `id`, `title`, `genres`, `posterUrl` ve `rating` bulunur. Tür listesi boş olabilir. Afiş ve puan `null` olabilir. Film kartında `year` sayı, dizi kartında `years` metindir. Diziye `description`, `seasons`, `episodes` ve `episodeDuration` isteğe bağlı eklenebilir.

### Spring Boot → Python

```http
GET /internal/recommendations/similar?mediaType=movie&id=interstellar&limit=10
```

```json
{
  "items": [
    {"mediaType": "movie", "id": "arrival"},
    {"mediaType": "series", "id": "dark"}
  ]
}
```

Her iki istekte de `limit` isteğe bağlı, varsayılan 10 ve geçerli aralık 1–20. Python, bilinen kaynak için sıralı ve tekrarsız adaylar döndürür, kaynak içeriği listeden çıkarır. Film ve dizi aynı listede yer alabilir. Sonuç yoksa `200` ve boş `items` döner. İç API için geçersiz girdi `422`, bilinmeyen kaynak `404` olur.

Spring önce kaynak kimliği demo kataloğunda doğrular. Sonra Python'u çağırır, adayların kart alanlarını kendi kataloğundan ekler ve sıralamayı korur.

| Durum | Spring'in React'e yanıtı |
| --- | --- |
| Öneriler var veya bilinen kaynak için sonuç yok | `200` ve sıralı ya da boş `items` |
| Tür veya limit geçersiz | `400` |
| Kaynak Spring kataloğunda yok | `404` |
| Python erişilemiyor veya zaman aşımı oldu | `503` |
| Python geçersiz veri, katalogda olmayan aday veya beklenmeyen HTTP yanıtı döndürdü | `502` |

### İlk uygulama sırası

1. **Python:** Model dosyaları gerektirmeyen demo giriş noktasıyla bir film ve bir dizi için sıralı aday kimlikleri döndür. İlk aşamada küçük, elle tanımlanmış aday listeleri yeterli.
2. **Spring:** IntelliJ HTTP Client'ta tarayıcıya açılacak uç noktayı doğrula. Controller URL'deki veriyi alır. Service içeriği kontrol eder ve akışı yönetir. Java HTTP istemcisi Python'a ikinci isteği gönderir. Spring, dönen aday kimliklerini demo katalog kayıtlarıyla eşleştirip kart JSON'una çevirir. PostgreSQL bağlantısı ayrıca doğrulanabilir, demo kataloğu ilk aşamada küçük bir bellek içi liste olabilir.
3. **React:** Film ve dizi detaylarında öneri kartlarını göster. Detayın temel bilgisi ilk demoda mevcut örnek veriden gelebilir. Kart tıklamasını, boş listeyi ve Python kapalıyken detay ekranının açık kaldığını doğrula.

## Servisleri etkileyen değişiklikleri kaydet

Bir değişiklik başka servisin istek, yanıt, kimlik, hata, port, ortam değişkeni veya çalışma sırasını etkiliyorsa, aynı iş kapsamında aşağıdaki tabloya kayıt ekle. Sözleşme değiştiyse ilgili örneği burada güncelle. Etkilenen repo rehberine kendi uygulama adımını ve bu kayda bağlantıyı ekle. PR açıklamasında diğer repo PR'larını bağla ve dağıtım ya da birleştirme sırası gerekiyorsa belirt. Başka servis kullanan eski bir alan kaldırılacaksa, geçişi ve hangi servisin ne zaman değişeceğini yaz.

| Tarih | Durum | Değişiklik | Etkilenen servisler | Doğrulama |
| --- | --- | --- | --- | --- |
| 2026-11-05 | Mevcut | Yerel PostgreSQL bağlantı ayarları ve Spring Actuator sağlık adresi | Backend | Repo yapılandırması incelendi. Yerel `UP` kontrolü ayrı. |
| 2026-11-05 | Planlandı | Film ve dizi detayında benzer içerik kartları | Python, Spring, React | Bir film, bir dizi, boş sonuç ve Python kesintisi senaryoları. |
