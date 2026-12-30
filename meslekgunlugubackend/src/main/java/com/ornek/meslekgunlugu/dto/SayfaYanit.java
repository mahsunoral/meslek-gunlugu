package com.ornek.meslekgunlugu.dto;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public class SayfaYanit<T> {

    public static final int EN_BUYUK_BOYUT = 50;

    private List<T> icerik;

    private int sayfa;

    private int boyut;

    private long toplamKayit;

    private int toplamSayfa;

    private boolean sonSayfa;

    public static <T> SayfaYanit<T> olustur(Page<?> kaynak, List<T> icerik) {
        SayfaYanit<T> yanit = new SayfaYanit<>();
        yanit.setIcerik(icerik);
        yanit.setSayfa(kaynak.getNumber());
        yanit.setBoyut(kaynak.getSize());
        yanit.setToplamKayit(kaynak.getTotalElements());
        yanit.setToplamSayfa(kaynak.getTotalPages());
        yanit.setSonSayfa(kaynak.isLast());
        return yanit;
    }

    public static Pageable sayfaIstegi(int sayfa, int boyut) {
        int guvenliSayfa = Math.max(sayfa, 0);
        int guvenliBoyut = Math.min(Math.max(boyut, 1), EN_BUYUK_BOYUT);
        return PageRequest.of(guvenliSayfa, guvenliBoyut);
    }

    public List<T> getIcerik() {
        return icerik;
    }

    public void setIcerik(List<T> icerik) {
        this.icerik = icerik;
    }

    public int getSayfa() {
        return sayfa;
    }

    public void setSayfa(int sayfa) {
        this.sayfa = sayfa;
    }

    public int getBoyut() {
        return boyut;
    }

    public void setBoyut(int boyut) {
        this.boyut = boyut;
    }

    public long getToplamKayit() {
        return toplamKayit;
    }

    public void setToplamKayit(long toplamKayit) {
        this.toplamKayit = toplamKayit;
    }

    public int getToplamSayfa() {
        return toplamSayfa;
    }

    public void setToplamSayfa(int toplamSayfa) {
        this.toplamSayfa = toplamSayfa;
    }

    public boolean isSonSayfa() {
        return sonSayfa;
    }

    public void setSonSayfa(boolean sonSayfa) {
        this.sonSayfa = sonSayfa;
    }
}
