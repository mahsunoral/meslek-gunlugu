package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class KullaniciAdiDegistirIstek {

    @NotBlank(message = "Kullanıcı adı boş olamaz")
    private String yeniKullaniciAdi;

    public String getYeniKullaniciAdi() {
        return yeniKullaniciAdi;
    }

    public void setYeniKullaniciAdi(String yeniKullaniciAdi) {
        this.yeniKullaniciAdi = yeniKullaniciAdi;
    }
}
