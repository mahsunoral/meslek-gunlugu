package com.ornek.meslekgunlugu.dto;

public class ProfilYorumYanit {

    private YorumYanit yorum;

    private GunlukYanit gunluk;

    public ProfilYorumYanit(YorumYanit yorum, GunlukYanit gunluk) {
        this.yorum = yorum;
        this.gunluk = gunluk;
    }

    public YorumYanit getYorum() {
        return yorum;
    }

    public void setYorum(YorumYanit yorum) {
        this.yorum = yorum;
    }

    public GunlukYanit getGunluk() {
        return gunluk;
    }

    public void setGunluk(GunlukYanit gunluk) {
        this.gunluk = gunluk;
    }
}
