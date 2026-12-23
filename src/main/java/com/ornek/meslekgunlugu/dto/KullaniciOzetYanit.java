package com.ornek.meslekgunlugu.dto;

public class KullaniciOzetYanit {

    private Integer id;

    private String adSoyad;

    private String kullaniciAdi;

    private String meslekAdi;

    private String profilFotoUrl;

    private boolean kendisi;

    private String takipDurumu;

    private boolean premium;

    public boolean isPremium() {
        return premium;
    }

    public void setPremium(boolean premium) {
        this.premium = premium;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public String getMeslekAdi() {
        return meslekAdi;
    }

    public void setMeslekAdi(String meslekAdi) {
        this.meslekAdi = meslekAdi;
    }

    public String getProfilFotoUrl() {
        return profilFotoUrl;
    }

    public void setProfilFotoUrl(String profilFotoUrl) {
        this.profilFotoUrl = profilFotoUrl;
    }

    public boolean isKendisi() {
        return kendisi;
    }

    public void setKendisi(boolean kendisi) {
        this.kendisi = kendisi;
    }

    public String getTakipDurumu() {
        return takipDurumu;
    }

    public void setTakipDurumu(String takipDurumu) {
        this.takipDurumu = takipDurumu;
    }
}
