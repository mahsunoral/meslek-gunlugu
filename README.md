# Meslek Günlüğü

Farklı mesleklerden kişilerin iş günlüklerini paylaştığı bir web uygulaması. Kullanıcılar günlük yazabilir, birbirini takip edebilir, yorum yapabilir ve mesajlaşabilir.

## Kullanılanlar

- Java 21, Spring Boot
- Spring Security (oturum ve JWT)
- Spring Data JPA, MySQL
- Thymeleaf, Tailwind CSS
- WebSocket (anlık mesaj ve bildirim)
- iyzico (Premium üyelik ödemesi)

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
| `IYZICO_API_ANAHTARI` | (isteğe bağlı) iyzico API anahtarı |
| `IYZICO_GIZLI_ANAHTAR` | (isteğe bağlı) iyzico gizli anahtarı |
| `IYZICO_ADRES` | (isteğe bağlı) iyzico adresi, varsayılan test ortamı `https://sandbox-api.iyzipay.com` |

Sonra:

```
mvn spring-boot:run
```

Uygulama `http://localhost:8080` adresinde açılır.
