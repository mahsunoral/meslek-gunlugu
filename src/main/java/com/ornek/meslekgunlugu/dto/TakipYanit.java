package com.ornek.meslekgunlugu.dto;

public class TakipYanit {

    private String takipDurumu;

    private long takipciSayisi;

    public String getTakipDurumu() {
        return takipDurumu;
    }

    public void setTakipDurumu(String takipDurumu) {
        this.takipDurumu = takipDurumu;
    }

    public long getTakipciSayisi() {
        return takipciSayisi;
    }

    public void setTakipciSayisi(long takipciSayisi) {
        this.takipciSayisi = takipciSayisi;
    }
}
