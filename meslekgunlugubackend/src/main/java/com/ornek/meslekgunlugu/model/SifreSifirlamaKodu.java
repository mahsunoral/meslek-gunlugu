package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sifre_sifirlama_kodu")
public class SifreSifirlamaKodu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici kullanici;

    @Column(nullable = false, length = 100)
    private String kod;

    @Column(nullable = false)
    private LocalDateTime sonKullanmaZamani;

    @Column(nullable = false)
    private boolean kullanildi = false;

    @Column(nullable = false)
    private int denemeSayisi = 0;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public SifreSifirlamaKodu() {
    }

    public Integer getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public String getKod() {
        return kod;
    }

    public void setKod(String kod) {
        this.kod = kod;
    }

    public LocalDateTime getSonKullanmaZamani() {
        return sonKullanmaZamani;
    }

    public void setSonKullanmaZamani(LocalDateTime sonKullanmaZamani) {
        this.sonKullanmaZamani = sonKullanmaZamani;
    }

    public void setKullanildi(boolean kullanildi) {
        this.kullanildi = kullanildi;
    }

    public int getDenemeSayisi() {
        return denemeSayisi;
    }

    public void setDenemeSayisi(int denemeSayisi) {
        this.denemeSayisi = denemeSayisi;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

}
