package com.ornek.meslekgunlugu.dto;

import java.time.LocalDateTime;

public class BildirimYanit {

    private Integer id;

    private String tur;

    private KullaniciOzetYanit tetikleyen;

    private Integer gunlukId;

    private String gunlukOzeti;

    private String yorumIcerigi;

    private Integer takipIstegiId;

    private boolean okundu;

    private LocalDateTime olusturmaZamani;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTur() {
        return tur;
    }

    public void setTur(String tur) {
        this.tur = tur;
    }

    public KullaniciOzetYanit getTetikleyen() {
        return tetikleyen;
    }

    public void setTetikleyen(KullaniciOzetYanit tetikleyen) {
        this.tetikleyen = tetikleyen;
    }

    public Integer getGunlukId() {
        return gunlukId;
    }

    public void setGunlukId(Integer gunlukId) {
        this.gunlukId = gunlukId;
    }

    public String getGunlukOzeti() {
        return gunlukOzeti;
    }

    public void setGunlukOzeti(String gunlukOzeti) {
        this.gunlukOzeti = gunlukOzeti;
    }

    public String getYorumIcerigi() {
        return yorumIcerigi;
    }

    public void setYorumIcerigi(String yorumIcerigi) {
        this.yorumIcerigi = yorumIcerigi;
    }

    public Integer getTakipIstegiId() {
        return takipIstegiId;
    }

    public void setTakipIstegiId(Integer takipIstegiId) {
        this.takipIstegiId = takipIstegiId;
    }

    public boolean isOkundu() {
        return okundu;
    }

    public void setOkundu(boolean okundu) {
        this.okundu = okundu;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }
}
