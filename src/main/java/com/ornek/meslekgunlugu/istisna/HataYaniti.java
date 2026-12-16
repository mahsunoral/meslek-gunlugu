package com.ornek.meslekgunlugu.istisna;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class HataYaniti {

    private LocalDateTime zaman = LocalDateTime.now();

    private int durum;

    private String hata;

    private String mesaj;

    private String yol;

    private Map<String, String> alanHatalari;

    public HataYaniti(int durum, String hata, String mesaj, String yol) {
        this.durum = durum;
        this.hata = hata;
        this.mesaj = mesaj;
        this.yol = yol;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }

    public int getDurum() {
        return durum;
    }

    public void setDurum(int durum) {
        this.durum = durum;
    }

    public String getHata() {
        return hata;
    }

    public String getMesaj() {
        return mesaj;
    }

    public void setMesaj(String mesaj) {
        this.mesaj = mesaj;
    }

    public String getYol() {
        return yol;
    }

    public Map<String, String> getAlanHatalari() {
        return alanHatalari;
    }

    public void setAlanHatalari(Map<String, String> alanHatalari) {
        this.alanHatalari = alanHatalari;
    }
}
