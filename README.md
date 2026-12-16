# Meslek Günlüğü

Farklı mesleklerden kişilerin iş günlüklerini paylaştığı bir web uygulaması. Kullanıcılar günlük yazabilir, birbirini takip edebilir, yorum yapabilir ve mesajlaşabilir.

## Kullanılanlar

- Java 21, Spring Boot
- Spring Security (oturum ve JWT)
- Spring Data JPA, MySQL
- Thymeleaf, Tailwind CSS
- WebSocket (anlık mesaj ve bildirim)

## Çalıştırma

MySQL çalışıyor olmalı. Aşağıdaki ortam değişkenleri tanımlanmalı:

| Değişken | Açıklama |
|---|---|
| `DB_KULLANICI` | MySQL kullanıcı adı |
| `DB_SIFRE` | MySQL şifresi |
| `JWT_ANAHTARI` | En az 32 karakterlik gizli anahtar |
| `ADMIN_SIFRE` | Yönetici hesabının şifresi |
| `DB_ADRES` | (isteğe bağlı) Veritabanı adresi |
| `YAPAY_ZEKA_ANAHTARI` | (isteğe bağlı) Asistan özelliği için API anahtarı |

Sonra:

```
mvn spring-boot:run
```

Uygulama `http://localhost:8080` adresinde açılır.
