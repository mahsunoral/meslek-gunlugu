package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;

@Entity
@Table(name = "kullanici_ayar")
public class KullaniciAyar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(nullable = false, unique = true)
    private Kullanici kullanici;

    @Column(nullable = false)
    private boolean yorumBildirimi = true;

    @Column(nullable = false)
    private boolean takdirBildirimi = true;

    @Column(nullable = false)
    private boolean mesajBildirimi = true;

    @Column(nullable = false, length = 5)
    private String dil = "tr";

    public KullaniciAyar() {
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

    public boolean isYorumBildirimi() {
        return yorumBildirimi;
    }

    public void setYorumBildirimi(boolean yorumBildirimi) {
        this.yorumBildirimi = yorumBildirimi;
    }

    public boolean isTakdirBildirimi() {
        return takdirBildirimi;
    }

    public void setTakdirBildirimi(boolean takdirBildirimi) {
        this.takdirBildirimi = takdirBildirimi;
    }

    public boolean isMesajBildirimi() {
        return mesajBildirimi;
    }

    public void setMesajBildirimi(boolean mesajBildirimi) {
        this.mesajBildirimi = mesajBildirimi;
    }

    public String getDil() {
        return dil;
    }

    public void setDil(String dil) {
        this.dil = dil;
    }

}
