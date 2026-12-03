package com.ertugrul.api.tests;

// Ortak ayarların (requestSpec, responseSpec, süre limiti) bulunduğu temel sınıf
import com.ertugrul.api.base.BaseTest;
// POST isteğinde body olarak gönderilen Java nesnesi
import com.ertugrul.api.model.Post;
// Cevabı bir değişkende saklayıp sonradan incelemek için
import io.restassured.response.Response;
// JUnit 5: test isimleri ve test metodu işaretleme
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// TestData'daki tüm sabitler ve newPost() metodu doğrudan kullanılır
import static com.ertugrul.api.data.TestData.*;
// Rest Assured'un given() / when() / then() yapısının başlangıcı
import static io.restassured.RestAssured.given;
// Hamcrest eşleştiricileri: equalTo, notNullValue ...
import static org.hamcrest.Matchers.*;
// JUnit'in kendi doğrulama metodu (3. testte kullanılıyor)
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * POST istekleri için regresyon testleri.
 *
 * Ödevdeki "en az bir istekte request body olması" şartı bu sınıfta karşılanır.
 * İstekte JSON request body gönderilir, cevapta gönderilen verinin geri döndüğü doğrulanır.
 *
 * Request body'yi 2 farklı yolla gönderiyoruz:
 *   - Java nesnesi (POJO) olarak  -> Jackson otomatik JSON'a çevirir
 *   - Ham JSON metni olarak       -> metin olduğu gibi gönderilir
 */
@DisplayName("POST /posts testleri")      // VS Code ve raporlarda görünen sınıf adı
class CreatePostTest extends BaseTest {   // BaseTest'ten türer, ortak ayarları miras alır

    /**
     * Yöntem 1: Body olarak Java nesnesi (POJO) gönderilir.
     * İstek: POST /posts
     */
    @Test
    @DisplayName("Java nesnesi (POJO) body olarak gönderilir ve yeni post oluşur")
    void createPost_withPojoBody_returnsCreatedPost() {
        // Gönderilecek veri TestData'dan alınır (userId=7, title, body)
        Post newPost = newPost();

        given()                                      // ----- GIVEN: isteği hazırla -----
                .spec(requestSpec)                   // ortak ayarlar (Content-Type: JSON)
                .body(newPost)                       // request body: Jackson ile otomatik JSON'a çevrilir
        .when()                                      // ----- WHEN: isteği gönder -----
                .post(POSTS)
        .then()                                      // ----- THEN: cevabı doğrula -----
                .spec(responseSpec)                  // JSON mu? süre limitin altında mı?
                .statusCode(201)                     // 201 Created: kayıt oluşturuldu
                .body("id", equalTo(CREATED_POST_ID))              // servis yeni id olarak 101 verir
                // Gönderdiğimiz değerler cevapta aynen geri gelmeli:
                .body("userId", equalTo(newPost.getUserId()))
                .body("title", equalTo(newPost.getTitle()))
                .body("body", equalTo(newPost.getBody()));
    }

    /**
     * Yöntem 2: Body olarak ham JSON metni gönderilir.
     * İstek: POST /posts
     */
    @Test
    @DisplayName("Ham JSON metni body olarak gönderilir ve yeni post oluşur")
    void createPost_withRawJsonBody_returnsCreatedPost() {
        // Java 15+ text block (""" ... """): çok satırlı JSON'u okunur şekilde yazmayı sağlar
        String jsonBody = """
                {
                  "userId": 3,
                  "title": "Ham JSON ile istek",
                  "body": "Request body doğrudan metin olarak gönderildi."
                }
                """;

        given()
                .spec(requestSpec)
                .body(jsonBody)                      // metin olduğu gibi request body olarak gönderilir
        .when()
                .post(POSTS)
        .then()
                .spec(responseSpec)
                .statusCode(201)                     // 201 Created
                .body("id", notNullValue())          // servis bir id atamış olmalı
                .body("userId", equalTo(3))          // gönderdiğimiz userId geri gelmeli
                .body("title", equalTo("Ham JSON ile istek"));   // gönderdiğimiz başlık geri gelmeli
    }

    /**
     * Yöntem 3: Cevap Java nesnesine geri çevrilir ve JUnit assert'leri ile doğrulanır.
     * Rest Assured'un .body(...) kontrolüne alternatif bir doğrulama yolu gösterir.
     * İstek: POST /posts
     */
    @Test
    @DisplayName("Cevap tekrar Java nesnesine çevrilip JUnit ile doğrulanır")
    void createPost_responseDeserializedToPojo() {
        Post newPost = newPost();

        // İstek gönderilir; status, JSON ve süre kontrolleri yapıldıktan sonra cevap değişkende saklanır
        Response response = given()
                .spec(requestSpec)
                .body(newPost)
        .when()
                .post(POSTS)
        .then()
                .spec(responseSpec)
                .statusCode(201)
                .extract().response();               // cevabı sonradan incelemek için dışarı al

        // Cevaptaki JSON, Jackson ile tekrar Post nesnesine çevrilir (deserialization)
        Post created = response.as(Post.class);

        // JUnit ile alan alan karşılaştırma: assertEquals(beklenen, gerçekleşen)
        assertEquals(newPost.getTitle(), created.getTitle());
        assertEquals(newPost.getBody(), created.getBody());
        assertEquals(newPost.getUserId(), created.getUserId());
        // jsonPath ile cevaptan tek bir alan da okunabilir
        assertEquals(CREATED_POST_ID, response.jsonPath().getInt("id"));
    }
}
