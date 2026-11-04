# Film Diary — Backend ve PostgreSQL mimarisi

**Durum:** Tasarım taslağı. İlk SQL tablosu, migration ve katalog endpoint'i henüz uygulanmadı. Servisler arası istek ve yanıtlar için [ortak servis rehberine](SERVICE_GUIDE.md) bak.

## Mevcut temel

Spring Boot backend'inde Web MVC, JDBC, PostgreSQL sürücüsü ve Actuator var. Docker Compose yerelde PostgreSQL 17'yi açıyor. DBeaver, veritabanına bağlanıp veriyi incelemek ve SQL çalıştırmak için kullanılan ayrı bir uygulama. Uygulama tablolarının tanımı Git'te sürümlenecek.

## Paketleri özelliğe göre ayır

Backend bir Spring Boot uygulaması olarak kalır. Java paketleri, ilgili işin dosyalarını bir arada tutar. İlk özellik katalog olduğu için ilk paket `catalog`. Öneri, günlük ve puanlama paketleri kendi ilk işleri geldiğinde eklenir.

```text
src/main/java/com/filmdiary/backend/
  FilmDiaryBackendApplication.java
  catalog/
    CatalogController.java
    CatalogService.java
    CatalogRepository.java
    CatalogItem.java
    CatalogItemResponse.java

src/main/resources/
  application.properties
  db/migration/
    V1__create_catalog_items.sql
```

| Parça | Görevi |
| --- | --- |
| `CatalogController` | HTTP isteğindeki tür ve slug'ı alır. Sonucu HTTP yanıtına çevirir. |
| `CatalogService` | Bir katalog kaydını bulma akışını ve bulunamadı davranışını yönetir. |
| `CatalogRepository` | Parametreli SQL sorgusunu çalıştırır ve sonucu Java nesnesine çevirir. |
| `CatalogItem` | Spring içinde kullanılan katalog kaydı. |
| `CatalogItemResponse` | Tarayıcıya giden JSON'un alanlarını tanımlar. Veritabanı sütunu değişse bile API sözleşmesi korunabilir. |

İlk özellikte bu dosyalar `catalog` içinde yan yana durur. Ayrı alt paketleri dosya sayısı ve sorumluluklar büyüdüğünde aç. Öneri eklendiğinde Python HTTP istemcisi ve öneri akışı `recommendation` paketine ait olur. Öneri akışı katalog bilgisine katalog servisi üzerinden erişir. SQL katalog repository'sinde kalır.

## İlk tablo — catalog_items

Bir tablo aynı türdeki kayıtları saklar. Burada her satır bir film ya da diziyi temsil eder. İkisinin ortak alanları ilk okuma akışı için yeterli.

| Sütun | PostgreSQL türü | Kural ve amaç |
| --- | --- | --- |
| `id` | `bigint` | PostgreSQL üretir. Birincil anahtar, satırı içeride benzersiz tanımlar. İleride puan ve günlük kayıtları bu değere bağlanabilir. |
| `media_type` | `text` | Zorunlu. `CHECK` ile sadece `movie` ve `series`. |
| `slug` | `text` | Zorunlu. URL'de kullanılan okunabilir kimlik, örneğin `interstellar`. |
| `title` | `text` | Zorunlu. Kullanıcıya gösterilen ad. |
| `release_year` | `integer` | İsteğe bağlı. Filmde çıkış yılı, dizide başlangıç yılı. |
| `poster_url` | `text` | İsteğe bağlı. Afiş adresi. |

`UNIQUE (media_type, slug)` aynı tür ve slug ikilisinin ikinci kez kaydedilmesini önler. Farklı türler aynı slug'ı kullanabilir. PostgreSQL bu kural için indeks oluşturduğundan ilk sorguya aynı sütunlar için ikinci bir indeks eklemeyiz. İç kimlik `id` sayısal kalır. Ortak servis sözleşmesindeki `mediaType` ve metin `id`, demo boyunca bu tablodaki `media_type` ve `slug` değerlerine karşılık gelir. Örneğin PostgreSQL'in verdiği `42` içeride kalırken API'de `movie/interstellar` kullanılır. [PostgreSQL tablo ve kısıt kuralları](https://www.postgresql.org/docs/17/ddl.html)

Bu ilk tablo bir katalog kaydını okumayı hedefler. Ortak rehberdeki öneri kartının `genres`, `rating` ve diziye özgü alanları ayrı bir gereksinimdir. Öneri kartı entegrasyonunda Spring bu alanları ortak sözleşmeye göre tamamlar. İlk katalog okuması için kullanılacak HTTP yanıtı ayrıca kesinleştirilir.

## SQL'i nasıl kuracağız?

1. Önce DBeaver'da doğru veritabanını doğrula ve `/actuator/health/db` yanıtında `UP` gör. Bu kontrol bağlantıyı doğrular. Uygulama tablosu bir sonraki adımda oluşur.
2. İlk migration'ı yaz. *Migration*, tablo eklemek veya değiştirmek için Git'te saklanan sürümlü bir SQL dosyasıdır. `V1__create_catalog_items.sql` ilk şemayı tanımlar. Flyway'i PostgreSQL modülüyle ekleyip uygulama başlangıcında migration'ı çalıştır. Uygulanmış bir migration'a sonradan yeni sütun eklemek gerekirse yeni bir sürüm aç. [Spring Boot ve Flyway](https://docs.spring.io/spring-boot/how-to/data-initialization.html)
3. Yerel geliştirme için DBeaver'da bir film ve bir dizi kaydı ekle. Önce `INSERT` ile satır eklemeyi, sonra `SELECT ... WHERE ...` ile tür ve slug'a göre bir satır bulmayı öğren. Bu örnek verileri şema migration'ından ayrı tut.
4. SQL çalıştıktan sonra Spring'in mevcut JDBC altyapısını kullanarak aynı sorguyu repository'ye taşı. Tür ve slug sorgu parametresi olarak verilir. Service ve controller'ı bundan sonra bağla.
5. IntelliJ HTTP Client ile bir var olan içerik ve bir bulunmayan içerik sorgula. Ardından frontend bağlantısı ayrı adımda doğrulanabilir.

## İlk tablodan sonra

| İhtiyaç | O aşamada değerlendirilecek tablolar |
| --- | --- |
| Katalogda tür filtreleme | `genres` ve `catalog_item_genres`. Bir içerikte birden çok tür olduğunda bağlantı tablosu kullanılır. |
| Hesap ve kişisel puan | `users` ve `ratings`. Bir kullanıcı bir içeriğe tek güncel puan verecekse iki kimliğin birleşimi benzersiz olur. |
| İzleme günlüğü | `diary_entries`. Aynı içeriğin tekrar izlenmesi ayrı satırlara yazılabilir. |
| Grup önerisi | `groups` ve `group_members`. Kullanıcılar ile gruplar arasındaki üyelikler ayrı satırlardır. |

İlk uygulama oturumunun hedefi, tabloyu migration ile oluşturmak ve DBeaver'da tek bir film kaydını okuyabilmek. Backend'den JSON ve Python önerileri bundan sonraki doğrulama adımlarıdır.
