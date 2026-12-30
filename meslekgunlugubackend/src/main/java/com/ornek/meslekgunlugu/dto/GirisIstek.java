package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class GirisIstek {

    @NotBlank(message = "E-posta veya kullanıcı adı boş olamaz")
    private String kimlik;

    @NotBlank(message = "Şifre boş olamaz")
    private String sifre;

    public String getKimlik() {
        return kimlik;
    }

    public void setKimlik(String kimlik) {
        this.kimlik = kimlik;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }
}
