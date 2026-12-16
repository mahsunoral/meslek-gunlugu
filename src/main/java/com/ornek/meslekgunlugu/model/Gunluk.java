package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gunluk")
public class Gunluk {

    public static final String DURUM_TASLAK = "TASLAK";
    public static final String DURUM_YAYINDA = "YAYINDA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici yazar;

    @Column(nullable = false, length = 5000)
    private String icerik;

    private String fotoUrl;

    @Column(nullable = false, length = 20)
    private String durum = DURUM_YAYINDA;

    @Column(nullable = false)
    private int takdirSayisi = 0;

    @Column(nullable = false)
    private int yorumSayisi = 0;

    @Column(nullable = false)
    private int yenidenPaylasimSayisi = 0;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    private LocalDateTime yayinZamani;

    private LocalDateTime guncellemeZamani;

    public Gunluk() {
    }

    public Integer getId() {
        return id;
    }

    public Kullanici getYazar() {
        return yazar;
    }

    public void setYazar(Kullanici yazar) {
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

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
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

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

    public LocalDateTime getYayinZamani() {
        return yayinZamani;
    }

    public void setYayinZamani(LocalDateTime yayinZamani) {
        this.yayinZamani = yayinZamani;
    }

    public LocalDateTime getGuncellemeZamani() {
        return guncellemeZamani;
    }

    public void setGuncellemeZamani(LocalDateTime guncellemeZamani) {
        this.guncellemeZamani = guncellemeZamani;
    }

}
