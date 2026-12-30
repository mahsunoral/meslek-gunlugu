package com.ornek.meslekgunlugu.dto;

public class GirisYanit {

    private String token;

    private String tokenTuru = "Bearer";

    private long gecerlilikSaniye;

    private ProfilYanit kullanici;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenTuru() {
        return tokenTuru;
    }

    public long getGecerlilikSaniye() {
        return gecerlilikSaniye;
    }

    public void setGecerlilikSaniye(long gecerlilikSaniye) {
        this.gecerlilikSaniye = gecerlilikSaniye;
    }

    public ProfilYanit getKullanici() {
        return kullanici;
    }

    public void setKullanici(ProfilYanit kullanici) {
        this.kullanici = kullanici;
    }
}
