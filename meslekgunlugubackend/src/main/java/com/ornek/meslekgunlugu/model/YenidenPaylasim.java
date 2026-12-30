package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "yeniden_paylasim", uniqueConstraints = @UniqueConstraint(columnNames = {"gunluk_id", "kullanici_id"}))
public class YenidenPaylasim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Gunluk gunluk;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici kullanici;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public YenidenPaylasim() {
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

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

}
