package com.ornek.meslekgunlugu.dto;

import java.time.LocalDateTime;
import java.util.List;

public class GunlukYanit {

    private Integer id;

    private KullaniciOzetYanit yazar;

    private String icerik;

    private String fotoUrl;

    private List<String> ekFotolar;

    private String durum;

    private LocalDateTime yayinZamani;

    private LocalDateTime olusturmaZamani;

    private LocalDateTime guncellemeZamani;

    private int takdirSayisi;

    private int yorumSayisi;

    private int yenidenPaylasimSayisi;

    private boolean takdirEdildi;

    private boolean yenidenPaylasildi;

    private boolean kaydedildi;

    private boolean kendisininMi;

    private boolean duzenlendi;

    private KullaniciOzetYanit yenidenPaylasan;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public List<String> getEkFotolar() {
        return ekFotolar;
    }

    public void setEkFotolar(List<String> ekFotolar) {
        this.ekFotolar = ekFotolar;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public LocalDateTime getYayinZamani() {
        return yayinZamani;
    }

    public void setYayinZamani(LocalDateTime yayinZamani) {
        this.yayinZamani = yayinZamani;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

    public LocalDateTime getGuncellemeZamani() {
        return guncellemeZamani;
    }

    public void setGuncellemeZamani(LocalDateTime guncellemeZamani) {
        this.guncellemeZamani = guncellemeZamani;
    }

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

    public boolean isKendisininMi() {
        return kendisininMi;
    }

    public void setKendisininMi(boolean kendisininMi) {
        this.kendisininMi = kendisininMi;
    }

    public KullaniciOzetYanit getYenidenPaylasan() {
        return yenidenPaylasan;
    }

    public void setYenidenPaylasan(KullaniciOzetYanit yenidenPaylasan) {
        this.yenidenPaylasan = yenidenPaylasan;
    }

    public boolean isDuzenlendi() {
        return duzenlendi;
    }

    public void setDuzenlendi(boolean duzenlendi) {
        this.duzenlendi = duzenlendi;
    }
}
