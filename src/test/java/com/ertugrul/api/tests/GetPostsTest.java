package com.ertugrul.api.tests;

// Ortak ayarların (requestSpec, responseSpec, süre limiti) bulunduğu temel sınıf
import com.ertugrul.api.base.BaseTest;
// JUnit 5: test isimleri ve test metodu işaretleme
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// Negatif testte süre birimini (milisaniye) belirtmek için
import java.util.concurrent.TimeUnit;

// TestData'daki tüm sabitler (POSTS, EXISTING_POST_ID vb.) doğrudan isimleriyle kullanılır
import static com.ertugrul.api.data.TestData.*;
// Rest Assured'un given() / when() / then() yapısının başlangıcı
import static io.restassured.RestAssured.given;
// Hamcrest eşleştiricileri: equalTo, everyItem, greaterThan, lessThan, containsString ...
import static org.hamcrest.Matchers.*;

/**
 * GET istekleri için regresyon testleri.
 *
 * Her testte ödevde istenen 3 kontrol yapılır:
 *   1) Status code kontrolü        -> .statusCode(...)
 *   2) Response body kontrolü      -> .body(...)
 *   3) Cevap süresi kontrolü       -> .spec(responseSpec) içinde (BaseTest'te tanımlı)
 *
 * Testlerin yapısı: Given (hazırlık) / When (istek) / Then (doğrulama)
 */
@DisplayName("GET /posts testleri")   // VS Code ve raporlarda görünen sınıf adı
class GetPostsTest extends BaseTest {  // BaseTest'ten türer, ortak ayarları miras alır

    /**
     * Pozitif senaryo: var olan bir post id ile istenir, alanlarının doğru geldiği kontrol edilir.
     * İstek: GET /posts/1
     */
    @Test
    @DisplayName("Id ile tek bir post getirilir ve alanları doğrudur")
    void getPostById_returnsExpectedPost() {
        given()                                       // ----- GIVEN: isteği hazırla -----
                .spec(requestSpec)                    // ortak ayarlar (JSON, log filtresi)
                .pathParam("id", EXISTING_POST_ID)    // /posts/{id} -> /posts/1
        .when()                                       // ----- WHEN: isteği gönder -----
                .get(POST_BY_ID)
        .then()                                       // ----- THEN: cevabı doğrula -----
                .spec(responseSpec)                   // JSON mu? süre limitin altında mı?
                .statusCode(200)                      // 200 OK dönmeli
                .body("id", equalTo(EXISTING_POST_ID))                // id = 1
                .body("userId", equalTo(EXISTING_POST_USER_ID))       // userId = 1
                .body("title", equalTo(EXISTING_POST_TITLE))          // başlık beklenen metin
                .body("body", not(emptyOrNullString()));              // içerik boş olmamalı
    }

    /**
     * Liste testi: tüm postlar istenir, kayıt sayısı ve her kaydın geçerli olduğu kontrol edilir.
     * İstek: GET /posts
     */
    @Test
    @DisplayName("Tüm postlar listelenir ve 100 kayıt döner")
    void getAllPosts_returnsFullList() {
        given()
                .spec(requestSpec)
        .when()
                .get(POSTS)
        .then()
                .spec(responseSpec)
                .statusCode(200)
                .body("size()", equalTo(TOTAL_POST_COUNT))            // listede 100 eleman olmalı
                .body("[0].id", equalTo(1))                           // ilk elemanın id'si 1
                .body("id", everyItem(greaterThan(0)))                // tüm id'ler pozitif
                .body("title", everyItem(not(emptyOrNullString())));  // hiçbir başlık boş değil
    }

    /**
     * Query parametresi testi: sadece belirli bir posta ait yorumlar filtrelenir.
     * İstek: GET /comments?postId=1
     */
    @Test
    @DisplayName("Query parametresi ile bir posta ait yorumlar filtrelenir")
    void getCommentsByPostId_returnsOnlyThatPostsComments() {
        given()
                .spec(requestSpec)
                .queryParam("postId", EXISTING_POST_ID)   // URL'ye ?postId=1 eklenir
        .when()
                .get(COMMENTS)
        .then()
                .spec(responseSpec)
                .statusCode(200)
                .body("size()", equalTo(COMMENTS_PER_POST))              // 5 yorum dönmeli
                .body("postId", everyItem(equalTo(EXISTING_POST_ID)))    // hepsi postId=1 olmalı (filtre çalışıyor mu?)
                .body("email", everyItem(containsString("@")));          // e-postalar geçerli formatta
    }

    /**
     * Negatif senaryo: serviste olmayan bir post istendiğinde 404 dönmesi beklenir.
     * İstek: GET /posts/99999
     */
    @Test
    @DisplayName("Olmayan bir post istenince 404 döner")
    void getNonExistingPost_returns404() {
        given()
                .spec(requestSpec)
                .pathParam("id", NON_EXISTING_POST_ID)
        .when()
                .get(POST_BY_ID)
        .then()
                // Burada responseSpec kullanılmıyor, çünkü o "başarılı cevap" kontrollerini içeriyor.
                // Bu yüzden süre kontrolünü elle yapıyoruz: hata cevabı da hızlı dönmeli.
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(404)              // 404 Not Found dönmeli
                .body(equalTo("{}"));         // JSONPlaceholder olmayan kayıt için boş JSON döndürür
    }
}
