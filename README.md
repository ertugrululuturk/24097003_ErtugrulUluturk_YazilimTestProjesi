# Rest Assured API Regresyon Testleri

**Ders:** Yazılım Test Mühendisliği – Proje Ödevi
**Öğrenci:** Ertuğrul Ulutürk – 24097003
**Test edilen servis:** [JSONPlaceholder](https://jsonplaceholder.typicode.com) (ücretsiz, örnek REST API)

Bu proje, **Rest Assured** kütüphanesi ile **Java + Maven + JUnit 5** kullanılarak yazılmış otomatik bir servis regresyon testi projesidir.

## Kullanılan teknolojiler

| Araç | Sürüm | Görevi |
|---|---|---|
| Java | 17 veya üzeri (GitHub Actions'ta 21) | Programlama dili |
| Maven | 3.8+ | Bağımlılık yönetimi ve testleri çalıştırma |
| JUnit 5 (Jupiter) | 5.11.3 | Test çatısı |
| Rest Assured | 6.3.0 | HTTP istekleri atma ve cevap doğrulama |
| Jackson | 2.18.2 | Java nesnesi ↔ JSON dönüşümü |

## Proje yapısı

```
src/test/java/com/ertugrul/api/
├── base/BaseTest.java        → Ortak ayarlar: base URI, request/response spec, süre limiti
├── base/ConsoleLogFilter.java→ İstek/cevap/süre bilgisini konsola yazan filtre
├── data/TestData.java        → Endpoint'ler ve beklenen test verileri
├── model/Post.java           → POST isteğinde gönderilen JSON'un Java karşılığı (POJO)
└── tests/
    ├── GetPostsTest.java     → GET istek testleri (4 test)
    └── CreatePostTest.java   → POST istek testleri, request body ile (3 test)
sunum/                        → Sunum dosyası
```

## Testler

Her testte ödevde istenen üç kontrol yapılır:
1. **Status code kontrolü** (`200`, `201`, `404`)
2. **Response body içinde beklenen değer kontrolleri** (`id`, `title`, liste boyutu vb.)
3. **Cevabın belirli sürenin altında dönmesi** (varsayılan **3000 ms**)

| Sınıf | Test | Metot | Kontrol |
|---|---|---|---|
| GetPostsTest | Id ile tek post getirme | GET `/posts/1` | 200, id/userId/title doğru, body boş değil |
| GetPostsTest | Tüm postları listeleme | GET `/posts` | 200, 100 kayıt, tüm id'ler > 0 |
| GetPostsTest | Query parametresi ile yorum filtreleme | GET `/comments?postId=1` | 200, 5 yorum, hepsi postId=1 |
| GetPostsTest | Olmayan post (negatif senaryo) | GET `/posts/99999` | 404, body `{}` |
| CreatePostTest | POJO body ile post oluşturma | POST `/posts` | 201, id=101, gönderilen alanlar geri döner |
| CreatePostTest | Ham JSON body ile post oluşturma | POST `/posts` | 201, id var, alanlar doğru |
| CreatePostTest | Cevabı nesneye çevirip JUnit ile doğrulama | POST `/posts` | 201, `response.as(Post.class)` + `assertEquals` |

> Not: JSONPlaceholder sahte bir servistir; POST isteği gerçekten kayıt eklemez, ama gönderilen veriyi `id: 101` ile geri döndürür.

## Uygulanan test pratikleri

- **Given / When / Then** yapısı ile okunabilir testler
- **RequestSpecification / ResponseSpecification** ile tekrar eden kodun tek yerde toplanması (DRY)
- Test verilerinin ve endpoint'lerin **TestData** sınıfında toplanması (sabit değerler koda gömülmez)
- **POJO + Jackson** ile tip güvenli request body
- **Pozitif ve negatif** senaryolar (404 testi)
- Her istek ve cevabın (status, süre, body) konsola yazılması; VS Code'da tek test çalıştırınca da **Test Results** panelinde görünür (`-Dapi.log=false` ile kapatılabilir)
- Servis adresi ve süre limiti **sistem parametresi** ile değiştirilebilir
- `@DisplayName` ile Türkçe, anlaşılır test isimleri

## Çalıştırma

Gereksinim: Java 17 veya üzeri (proje Java 17 seviyesinde derlenir, 21 ile de çalışır) ve Maven kurulu olmalı.

```bash
mvn test
```

İsteğe bağlı parametreler:

```bash
# Süre limitini değiştirmek (ms)
mvn test -Dapi.maxResponseMs=1500

# Farklı bir servis adresine karşı çalıştırmak
mvn test -Dapi.baseUri=https://jsonplaceholder.typicode.com

# Sadece bir test sınıfını çalıştırmak
mvn test -Dtest=GetPostsTest
```

VS Code'da: **Extension Pack for Java** kuruluyken test dosyasını açıp sol taraftaki ▶ simgesine veya Testing sekmesine tıklayarak da çalıştırılabilir.

Test raporları `target/surefire-reports/` klasörüne yazılır.

## Sürekli entegrasyon (GitHub Actions)

`.github/workflows/api-tests.yml` dosyası sayesinde `main` dalına her push'ta testler GitHub üzerinde **Java 21** ile otomatik çalışır. Sonuçlar reponun **Actions** sekmesinde görünür.
