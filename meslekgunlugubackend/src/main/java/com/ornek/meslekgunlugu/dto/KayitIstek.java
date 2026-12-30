package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class KayitIstek {

    @NotBlank(message = "Ad soyad boş olamaz")
    @Size(max = 80, message = "Ad soyad en fazla 80 karakter olabilir")
    private String adSoyad;

    @NotBlank(message = "Kullanıcı adı boş olamaz")
    private String kullaniciAdi;

    @NotNull(message = "Meslek seçilmelidir")
    private Integer meslekId;

    @NotBlank(message = "E-posta boş olamaz")
    @Email(message = "Geçerli bir e-posta adresi giriniz")
    @Size(max = 120, message = "E-posta en fazla 120 karakter olabilir")
    private String email;

    @NotBlank(message = "Şifre boş olamaz")
    @Size(min = 6, max = 72, message = "Şifre 6 ile 72 karakter arasında olmalıdır")
    private String sifre;

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public Integer getMeslekId() {
        return meslekId;
    }

    public void setMeslekId(Integer meslekId) {
        this.meslekId = meslekId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }
}
