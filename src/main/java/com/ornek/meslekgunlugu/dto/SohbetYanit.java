package com.ornek.meslekgunlugu.dto;

import java.time.LocalDateTime;

public class SohbetYanit {

    private Integer id;

    private KullaniciOzetYanit karsiKullanici;

    private String sonMesaj;

    private LocalDateTime sonMesajZamani;

    private boolean sonMesajBenden;

    private long okunmamisSayisi;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public KullaniciOzetYanit getKarsiKullanici() {
        return karsiKullanici;
    }

    public void setKarsiKullanici(KullaniciOzetYanit karsiKullanici) {
        this.karsiKullanici = karsiKullanici;
    }

    public String getSonMesaj() {
        return sonMesaj;
    }

    public void setSonMesaj(String sonMesaj) {
        this.sonMesaj = sonMesaj;
    }

    public LocalDateTime getSonMesajZamani() {
        return sonMesajZamani;
    }

    public void setSonMesajZamani(LocalDateTime sonMesajZamani) {
        this.sonMesajZamani = sonMesajZamani;
    }

    public boolean isSonMesajBenden() {
        return sonMesajBenden;
    }

    public void setSonMesajBenden(boolean sonMesajBenden) {
        this.sonMesajBenden = sonMesajBenden;
    }

    public long getOkunmamisSayisi() {
        return okunmamisSayisi;
    }

    public void setOkunmamisSayisi(long okunmamisSayisi) {
        this.okunmamisSayisi = okunmamisSayisi;
    }
}
