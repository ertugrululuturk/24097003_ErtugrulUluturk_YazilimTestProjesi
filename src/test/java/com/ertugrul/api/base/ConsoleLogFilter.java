package com.ertugrul.api.base;

// Rest Assured filtre arayüzü: her istek gönderilmeden önce ve cevap geldikten sonra araya girer
import io.restassured.filter.Filter;
// Filtre zincirinde bir sonraki adıma (asıl isteğe) geçmek için kullanılır
import io.restassured.filter.FilterContext;
// Servisten dönen cevap
import io.restassured.response.Response;
// Filtre içinde okunabilen/değiştirilebilen istek ve cevap şablonu
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Her isteği ve cevabı konsola sade bir formatta yazan filtre.
 *
 * Rest Assured'un kendi logları çok uzun olduğu için bu sınıfı yazdık.
 * Testler VS Code'da tek tek (▶ simgesi) çalıştırıldığında da
 * "Test Results" panelinde ne gönderildiği, ne döndüğü ve ne kadar sürdüğü görünür.
 *
 * BaseTest içinde requestSpec'e eklenir: builder.addFilter(new ConsoleLogFilter());
 */
public class ConsoleLogFilter implements Filter {

    /** Çok uzun cevaplar (ör. 100 kayıtlık liste) ekranı doldurmasın diye bu uzunlukta kesilir. */
    private static final int MAX_BODY_LENGTH = 600;

    /**
     * Rest Assured her istekte bu metodu çağırır.
     *
     * @param request      gönderilecek istek (method, URL, body bilgisi buradan okunur)
     * @param responseSpec cevap şablonu (burada değiştirmiyoruz, sadece zincire aktarıyoruz)
     * @param ctx          filtre zinciri; ctx.next(...) asıl HTTP isteğini gönderir
     * @return servisten gelen cevap (değiştirmeden geri döndürülür)
     */
    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // ----- İSTEK BİLGİSİ -----
        System.out.println("==================================================");
        // Örn: >>> İSTEK  : GET https://jsonplaceholder.typicode.com/posts/1
        System.out.println(">>> İSTEK  : " + request.getMethod() + " " + request.getURI());

        // GET isteklerinde body olmaz; sadece POST gibi body olan isteklerde yazdırılır
        Object requestBody = request.getBody();
        if (requestBody != null) {
            System.out.println(">>> BODY   : " + requestBody);
        }

        // ----- İSTEĞİ GÖNDER VE SÜREYİ ÖLÇ -----
        long start = System.nanoTime();                         // başlangıç zamanı
        Response response = ctx.next(request, responseSpec);    // asıl HTTP isteği burada gönderilir
        long elapsedMs = (System.nanoTime() - start) / 1_000_000; // nanosaniye -> milisaniye

        // ----- CEVAP BİLGİSİ -----
        System.out.println("<<< STATUS : " + response.getStatusCode()); // örn. 200, 201, 404
        System.out.println("<<< SÜRE   : " + elapsedMs + " ms");
        System.out.println("<<< CEVAP  :");
        // asPrettyString(): JSON'u girintili, okunur halde verir; uzunsa kısaltılır
        System.out.println(shorten(response.asPrettyString()));
        System.out.println("==================================================");

        // Cevabı değiştirmeden geri veriyoruz; testteki kontroller bu cevap üzerinde yapılır
        return response;
    }

    /**
     * Metin MAX_BODY_LENGTH karakterden uzunsa keser ve sonuna toplam uzunluk bilgisini ekler.
     */
    private static String shorten(String text) {
        // Boşsa veya zaten kısaysa olduğu gibi döndür
        if (text == null || text.length() <= MAX_BODY_LENGTH) {
            return text;
        }
        // İlk 600 karakteri al, devamının kısaltıldığını belirt
        return text.substring(0, MAX_BODY_LENGTH) + "\n... (devamı kısaltıldı, toplam "
                + text.length() + " karakter)";
    }
}
