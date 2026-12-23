package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "yorum")
public class Yorum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Gunluk gunluk;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici yazar;

    @Column(nullable = false, length = 1000)
    private String icerik;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public Yorum() {
    }

    public Integer getId() {
        return id;
    }

    public Gunluk getGunluk() {
        return gunluk;
    }

    public void setGunluk(Gunluk gunluk) {
        this.gunluk = gunluk;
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

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

}
