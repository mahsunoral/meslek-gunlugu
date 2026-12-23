package com.ornek.meslekgunlugu.dto;

import java.time.LocalDateTime;

public class YorumYanit {

    private Integer id;

    private Integer gunlukId;

    private KullaniciOzetYanit yazar;

    private String icerik;

    private LocalDateTime olusturmaZamani;

    private boolean silebilir;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getGunlukId() {
        return gunlukId;
    }

    public void setGunlukId(Integer gunlukId) {
        this.gunlukId = gunlukId;
    }

    public KullaniciOzetYanit getYazar() {
        return yazar;
    }

    public void setYazar(KullaniciOzetYanit yazar) {
        this.yazar = yazar;
    }

    public String getIcerik() {
        return icerik;
    }

    public void setIcerik(String icerik) {
        this.icerik = icerik;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

    public boolean isSilebilir() {
        return silebilir;
    }

    public void setSilebilir(boolean silebilir) {
        this.silebilir = silebilir;
    }
}
