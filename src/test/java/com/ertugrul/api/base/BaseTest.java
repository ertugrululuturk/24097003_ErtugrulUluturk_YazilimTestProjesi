package com.ertugrul.api.base;

// Rest Assured'un genel ayarları (baseURI vb.) için ana sınıf
import io.restassured.RestAssured;
// İstek (request) ve cevap (response) şablonlarını oluşturmak için builder sınıfları
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
// Hata durumunda ne kadar detay loglanacağını belirten enum
import io.restassured.filter.log.LogDetail;
// JSON, XML gibi içerik tiplerini temsil eden enum
import io.restassured.http.ContentType;
// Hazırlanan şablonların tipleri
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
// JUnit 5: sınıftaki tüm testlerden ÖNCE bir kez çalışacak metot için
import org.junit.jupiter.api.BeforeAll;

// Süre birimini (milisaniye) belirtmek için
import java.util.concurrent.TimeUnit;

// Hamcrest eşleştiricisi: "şu değerden küçük olmalı" kontrolü
import static org.hamcrest.Matchers.lessThan;

/**
 * Tüm test sınıflarının ortak ayarları (temel sınıf).
 *
 * GetPostsTest ve CreatePostTest bu sınıftan türer (extends BaseTest).
 * Böylece:
 * - Servis adresi (base URI) tek bir yerde tanımlanır.
 * - Her istekte ortak olan ayarlar requestSpec içinde,
 *   her cevapta ortak olan kontroller responseSpec içinde tutulur.
 * - Testler kısa ve okunur kalır, aynı kod tekrar tekrar yazılmaz (DRY prensibi).
 */
public abstract class BaseTest {   // abstract: tek başına çalıştırılmaz, sadece miras alınır

    /** Varsayılan servis adresi. İstenirse -Dapi.baseUri=... ile değiştirilebilir. */
    private static final String DEFAULT_BASE_URI = "https://jsonplaceholder.typicode.com";

    /**
     * Cevabın dönmesi gereken en uzun süre (milisaniye).
     * Komut satırından -Dapi.maxResponseMs=... verilirse o değer, verilmezse 3000 ms kullanılır.
     * Ödevdeki "x süre altında cevap dönülmesi" kontrolü bu değere göre yapılır.
     */
    protected static final long MAX_RESPONSE_TIME_MS =
            Long.parseLong(System.getProperty("api.maxResponseMs", "3000"));

    /** Her istekte kullanılacak ortak istek şablonu (content-type, accept, log filtresi). */
    protected static RequestSpecification requestSpec;

    /** Her başarılı cevapta yapılacak ortak kontroller (JSON olması + süre limiti). */
    protected static ResponseSpecification responseSpec;

    /**
     * Testler başlamadan önce bir kez çalışır ve ortak ayarları hazırlar.
     * static olmalı çünkü JUnit 5 @BeforeAll metotlarını varsayılan olarak static bekler.
     */
    @BeforeAll
    static void setUp() {
        // 1) Servis adresi: tüm isteklerde başa bu adres eklenir.
        //    Örn. get("/posts/1") -> https://jsonplaceholder.typicode.com/posts/1
        RestAssured.baseURI = System.getProperty("api.baseUri", DEFAULT_BASE_URI);

        // 2) Loglama açık mı? Varsayılan: açık.
        //    Her istek ve cevap konsola yazılır (VS Code'da tek test çalıştırınca da görünür).
        //    Kapatmak için: mvn test -Dapi.log=false
        boolean logEnabled = Boolean.parseBoolean(System.getProperty("api.log", "true"));

        // 3) Ortak istek şablonu: gönderdiğimiz veri JSON, beklediğimiz cevap da JSON
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)   // İstek başlığı: Content-Type: application/json
                .setAccept(ContentType.JSON);       // İstek başlığı: Accept: application/json

        if (logEnabled) {
            // Kendi yazdığımız filtre: istek, status, süre ve cevabı sade bir formatta yazar
            builder.addFilter(new ConsoleLogFilter());
        } else {
            // Log kapalıyken sadece BAŞARISIZ testlerin isteği ve cevabı yazılır
            // (hatanın sebebini görebilmek için)
            RestAssured.enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL);
        }

        // Builder'dan hazır şablonu oluşturuyoruz; testlerde .spec(requestSpec) ile kullanılır
        requestSpec = builder.build();

        // 4) Ortak cevap kontrolleri: testlerde .then().spec(responseSpec) ile uygulanır
        responseSpec = new ResponseSpecBuilder()
                // Cevap JSON formatında olmalı
                .expectContentType(ContentType.JSON)
                // Cevap MAX_RESPONSE_TIME_MS milisaniyeden kısa sürede gelmeli (süre kontrolü)
                .expectResponseTime(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .build();
    }
}
