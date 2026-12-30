package com.ornek.meslekgunlugu.dto;

public class EtkilesimYanit {

    private int takdirSayisi;

    private int yorumSayisi;

    private int yenidenPaylasimSayisi;

    private boolean takdirEdildi;

    private boolean yenidenPaylasildi;

    private boolean kaydedildi;

    public int getTakdirSayisi() {
        return takdirSayisi;
    }

    public void setTakdirSayisi(int takdirSayisi) {
        this.takdirSayisi = takdirSayisi;
    }

    public int getYorumSayisi() {
        return yorumSayisi;
    }

    public void setYorumSayisi(int yorumSayisi) {
        this.yorumSayisi = yorumSayisi;
    }

    public int getYenidenPaylasimSayisi() {
        return yenidenPaylasimSayisi;
    }

    public void setYenidenPaylasimSayisi(int yenidenPaylasimSayisi) {
        this.yenidenPaylasimSayisi = yenidenPaylasimSayisi;
    }

    public boolean isTakdirEdildi() {
        return takdirEdildi;
    }

    public void setTakdirEdildi(boolean takdirEdildi) {
        this.takdirEdildi = takdirEdildi;
    }

    public boolean isYenidenPaylasildi() {
        return yenidenPaylasildi;
    }

    public void setYenidenPaylasildi(boolean yenidenPaylasildi) {
        this.yenidenPaylasildi = yenidenPaylasildi;
    }

    public boolean isKaydedildi() {
        return kaydedildi;
    }

    public void setKaydedildi(boolean kaydedildi) {
        this.kaydedildi = kaydedildi;
    }
}
