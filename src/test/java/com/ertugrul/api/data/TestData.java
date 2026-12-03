package com.ertugrul.api.data;

import com.ertugrul.api.model.Post;

/**
 * Testlerde kullanılan sabit veriler (endpoint'ler ve beklenen değerler) tek yerde toplanır.
 *
 * Neden?
 * - Değerler test kodunun içine gömülmez (hard-code edilmez).
 * - Servis veya veri değişirse sadece bu dosya güncellenir, testlere dokunulmaz.
 *
 * Testlerde "import static ...TestData.*;" ile kullanıldığı için
 * sabitlere doğrudan isimleriyle erişilir (örn. POSTS, EXISTING_POST_ID).
 */
public final class TestData {   // final: bu sınıftan türetme yapılmaz

    /** Private constructor: bu sınıftan nesne oluşturulmaz, sadece sabitleri kullanılır. */
    private TestData() {
    }

    // =====================================================================
    // ENDPOINT'LER (base URI'nin sonuna eklenen yollar)
    // =====================================================================

    /** Tüm postlar (GET) ve yeni post oluşturma (POST) */
    public static final String POSTS = "/posts";

    /** Tek bir post. {id} kısmı testte pathParam("id", ...) ile doldurulur */
    public static final String POST_BY_ID = "/posts/{id}";

    /** Yorumlar. Testte queryParam("postId", ...) ile filtrelenir -> /comments?postId=1 */
    public static final String COMMENTS = "/comments";

    // =====================================================================
    // SERVİSTE ZATEN VAR OLAN KAYITLAR (GET testlerinde beklenen değerler)
    // Bu değerler gerçek servise istek atılarak doğrulandı.
    // =====================================================================

    /** Var olan bir postun id'si */
    public static final int EXISTING_POST_ID = 1;

    /** 1 numaralı postu yazan kullanıcının id'si */
    public static final int EXISTING_POST_USER_ID = 1;

    /** 1 numaralı postun başlığı (servisin döndürdüğü sabit metin) */
    public static final String EXISTING_POST_TITLE =
            "sunt aut facere repellat provident occaecati excepturi optio reprehenderit";

    /** Serviste toplam 100 post vardır */
    public static final int TOTAL_POST_COUNT = 100;

    /** Her posta ait 5 yorum vardır */
    public static final int COMMENTS_PER_POST = 5;

    /** Serviste olmayan bir post id'si (negatif senaryo / 404 testi için) */
    public static final int NON_EXISTING_POST_ID = 99999;

    // =====================================================================
    // POST TESTLERİ İÇİN DEĞERLER
    // =====================================================================

    /**
     * POST isteğinden sonra servisin vereceği yeni id.
     * Serviste 100 kayıt olduğu için yeni kayda her zaman 101 verilir.
     * (JSONPlaceholder sahte bir servis olduğu için kaydı gerçekten saklamaz.)
     */
    public static final int CREATED_POST_ID = 101;

    /**
     * POST isteğinde request body olarak gönderilecek örnek post nesnesini oluşturur.
     * Her çağrıda yeni bir nesne döner; böylece testler birbirini etkilemez.
     */
    public static Post newPost() {
        return new Post(
                7,                                                                   // userId
                "Rest Assured ile API testi",                                        // title
                "Bu kayıt Yazılım Test Mühendisliği proje ödevi için oluşturuldu."   // body
        );
    }
}
