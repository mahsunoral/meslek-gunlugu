package com.ornek.meslekgunlugu.dto;

import java.io.Serializable;

public class BekleyenKayit implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String adSoyad;
    private final String kullaniciAdi;
    private final String email;
    private final String sifreOzeti;

    public BekleyenKayit(String adSoyad, String kullaniciAdi, String email, String sifreOzeti) {
        this.adSoyad = adSoyad;
        this.kullaniciAdi = kullaniciAdi;
        this.email = email;
        this.sifreOzeti = sifreOzeti;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getEmail() {
        return email;
    }

    public String getSifreOzeti() {
        return sifreOzeti;
    }
}
