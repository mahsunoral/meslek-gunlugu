package com.ornek.meslekgunlugu.dto;

public class TrendYanit {

    private String kelime;

    private String aramaMetni;

    private String aciklama;

    private int gunlukSayisi;

    private int kisiSayisi;

    public TrendYanit(String kelime, String aramaMetni, String aciklama, int gunlukSayisi, int kisiSayisi) {
        this.kelime = kelime;
        this.aramaMetni = aramaMetni;
        this.aciklama = aciklama;
        this.gunlukSayisi = gunlukSayisi;
        this.kisiSayisi = kisiSayisi;
    }

    public String getKelime() {
        return kelime;
    }

    public String getAramaMetni() {
        return aramaMetni;
    }

    public String getAciklama() {
        return aciklama;
    }

    public int getGunlukSayisi() {
        return gunlukSayisi;
    }

    public void setGunlukSayisi(int gunlukSayisi) {
        this.gunlukSayisi = gunlukSayisi;
    }

    public int getKisiSayisi() {
        return kisiSayisi;
    }
}
