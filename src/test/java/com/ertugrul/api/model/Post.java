package com.ertugrul.api.model;

// Jackson anotasyonları: Java nesnesi <-> JSON dönüşümünün nasıl yapılacağını belirler
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * JSONPlaceholder "post" kaynağının Java karşılığı (POJO = Plain Old Java Object).
 *
 * Nerede kullanılır?
 * - POST isteğinde request body olarak gönderilir:
 *   .body(newPost) dediğimizde Jackson bu nesneyi otomatik JSON'a çevirir.
 * - Cevabı tekrar Java nesnesine çevirmek için kullanılır:
 *   response.as(Post.class)
 *
 * JSON karşılığı örneği:
 * {
 *   "id": 101,
 *   "userId": 7,
 *   "title": "...",
 *   "body": "..."
 * }
 */
@JsonInclude(JsonInclude.Include.NON_NULL)   // null alanlar (ör. istekteki id) JSON'a eklenmez
@JsonIgnoreProperties(ignoreUnknown = true)  // cevapta bu sınıfta olmayan bir alan gelirse hata vermez
public class Post {

    // JSON'daki alan isimleriyle birebir aynı olmalı ki Jackson eşleştirebilsin
    private Integer id;       // Servisin verdiği kayıt numarası (istekte gönderilmez, cevapta gelir)
    private Integer userId;   // Postu yazan kullanıcının id'si
    private String title;     // Post başlığı
    private String body;      // Post içeriği

    /**
     * Boş constructor.
     * Jackson, JSON'dan nesne oluştururken (response.as(Post.class)) bunu kullanır.
     */
    public Post() {
    }

    /**
     * Yeni post oluşturmak için constructor. id verilmez çünkü id'yi servis atar.
     */
    public Post(Integer userId, String title, String body) {
        this.userId = userId;
        this.title = title;
        this.body = body;
    }

    // ----- Getter / Setter metotları -----
    // Jackson alanlara bu metotlar üzerinden erişir; testlerde de beklenen değerleri buradan okuruz.

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
