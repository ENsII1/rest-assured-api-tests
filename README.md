# REST Assured API Regression Tests

[![API regression tests](https://github.com/ENsII1/rest-assured-api-tests/actions/workflows/api-tests.yml/badge.svg)](https://github.com/ENsII1/rest-assured-api-tests/actions/workflows/api-tests.yml)

Bu proje, **Yazılım Test Mühendisliği** dersi proje ödevi kapsamında hazırlanmıştır.
[JSONPlaceholder](https://jsonplaceholder.typicode.com) örnek REST servisi için
**REST Assured + Java 21 + Maven + JUnit 5** ile yazılmış otomatik servis regresyon testlerini içerir.

## Ödev gereksinimleri ve karşılıkları

| Gereksinim | Projede nerede? |
|---|---|
| GET isteği | `GetPostsTest`: `GET /posts`, `GET /posts/{id}`, `GET /posts?userId=1` |
| POST isteği (request body ile) | `CreatePostTest`: `POST /posts`, JSON body (POJO ve raw JSON string) |
| Status code kontrolü | Her testte `.statusCode(...)` (200, 201, 404) |
| Response body içinde beklenen değer kontrolü | `.body("title", equalTo(...))`, `hasSize`, `everyItem`, JSON Schema, POJO karşılaştırma |
| x süre altında cevap kontrolü | `BaseApiTest` içindeki ortak `ResponseSpecification`: `expectResponseTime(lessThan(maxMs))` |

## Proje yapısı

```
src/test/
├── java/tr/apitest/
│   ├── base/BaseApiTest.java        # Ortak request/response spesifikasyonları (base URL, JSON, süre limiti)
│   ├── config/TestConfig.java       # config.properties + -D parametreleri ile ayar okuma
│   ├── data/PostTestData.java       # Test verileri tek yerde
│   ├── model/Post.java              # Request/response gövdesi için model (POJO)
│   └── tests/
│       ├── GetPostsTest.java        # GET testleri (pozitif, parametreli, şema, negatif 404)
│       ├── CreatePostTest.java      # POST testleri (POJO body, raw JSON, parametreli veri)
│       └── UpdateDeletePostTest.java# PUT ve DELETE testleri
└── resources/
    ├── config.properties            # base.url ve max.response.time.ms
    └── schemas/post-schema.json     # Post nesnesi için JSON Schema
```

## Kullanılan iyi pratikler

- **Given / When / Then** yapısı: her test "hazırlık, istek, kontrol" olarak okunur.
- **Ortak spesifikasyonlar** (`RequestSpecification`, `ResponseSpecification`): base URL, içerik tipi ve cevap süresi limiti tek yerde.
- **Konfigürasyon koddan ayrı:** ortam veya süre limiti değişince kod değişmez.
- **Model sınıfı (POJO)** ile JSON'a/JSON'dan dönüşüm (Jackson).
- **Parametreli testler** (`@ParameterizedTest`, `@ValueSource`, `@CsvSource`): aynı senaryo farklı verilerle.
- **JSON Schema doğrulama:** cevabın yapısı (alan adları, tipleri) bozulursa test yakalar.
- **Negatif test:** olmayan kayıt için `404` beklenir.
- **Etiketler** (`@Tag("smoke")`, `@Tag("regression")`): hızlı duman testi veya tam regresyon seçilebilir.
- **Sadece hata olduğunda log:** başarılı testlerde temiz çıktı, hatalı testte istek ve cevabın tamamı.
- **Sürekli entegrasyon:** GitHub Actions her push'ta ve her gün otomatik çalıştırır (`.github/workflows/api-tests.yml`).

## Çalıştırma

Gereksinimler: **JDK 21** ve **Maven 3.9+**

```bash
# Tüm testler
mvn test

# Sadece smoke testleri
mvn test -Dgroups=smoke

# Tek bir test sınıfı
mvn test -Dtest=CreatePostTest

# Farklı ortam veya daha sıkı süre limiti
mvn test -Dbase.url=https://jsonplaceholder.typicode.com -Dmax.response.time.ms=1500
```

Test raporları `target/surefire-reports/` klasörüne yazılır.

Son yerel çalıştırma: **16 test, 0 hata, BUILD SUCCESS** (Java 21, Maven 3.9.9).

## Karşılaşılan sorunlar ve çözümleri

**1. Türkçe sistem dili (tr_TR) ile 404 testi `HttpResponseException` veriyordu.**
REST Assured'ın içindeki HTTP istemcisi `"FAILURE".toLowerCase()` ile handler arıyor. Türkçe dil ayarında
büyük `I` küçültülünce noktasız `ı` olur ve sonuç `"faılure"` çıkar. Handler bulunamadığı için
4xx/5xx cevaplarında test, kontrol yapılamadan hata ile bitiyordu. Basit bir `given().get(...)` ile tekrar
üretilip teşhis edildi ve `pom.xml` içinde testler İngilizce dil ayarıyla çalıştırılarak çözüldü:

```xml
<argLine>-Duser.language=en -Duser.country=US</argLine>
```

**2. İlk istek süre limitini aşıyordu.**
JVM'in ilk isteği sınıf yükleme, TLS el sıkışması ve JSON eşleyicinin başlatılmasını da ölçüyordu (yaklaşık 3,5 sn).
`BaseApiTest` içine testlerden önce bir kez çalışan, süresi ölçülmeyen bir ısınma isteği eklendi. Böylece
süre kontrolü servisin kendi cevap süresini ölçüyor.

## Örnek test

```java
@Test
@DisplayName("POST /posts with a JSON body returns 201 and the created post")
void createPost_returnsCreatedPost() {
    Post newPost = PostTestData.newPost();

    given()
            .spec(requestSpec)
            .body(newPost)                          // request body: Post object -> JSON
    .when()
            .post("/posts")
    .then()
            .spec(fastJsonResponse)                 // JSON + response time limit
            .statusCode(201)                        // 201 Created
            .body("id", equalTo(PostTestData.NEW_POST_ID))
            .body("title", equalTo(newPost.getTitle()));
}
```

## Sunum

Yapay zeka destekli yazılım test mühendisliği sunumu: [`docs/`](docs/) klasöründe.

## Kaynaklar

- REST Assured: https://rest-assured.io/ · https://github.com/rest-assured/rest-assured
- JSONPlaceholder: https://jsonplaceholder.typicode.com/guide/
- JUnit 5: https://junit.org/junit5/docs/current/user-guide/
