package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class SifreDegistirIstek {

    @NotBlank(message = "Mevcut şifre boş olamaz")
    private String mevcutSifre;

    @NotBlank(message = "Yeni şifre boş olamaz")
    @Size(min = 6, max = 72, message = "Şifre 6 ile 72 karakter arasında olmalıdır")
    private String yeniSifre;

    public String getMevcutSifre() {
        return mevcutSifre;
    }

    public void setMevcutSifre(String mevcutSifre) {
        this.mevcutSifre = mevcutSifre;
    }

    public String getYeniSifre() {
        return yeniSifre;
    }

    public void setYeniSifre(String yeniSifre) {
        this.yeniSifre = yeniSifre;
    }
}
