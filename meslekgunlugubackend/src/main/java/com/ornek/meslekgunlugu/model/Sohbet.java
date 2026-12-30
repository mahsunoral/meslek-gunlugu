package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sohbet", uniqueConstraints = @UniqueConstraint(columnNames = {"kullanici1_id", "kullanici2_id"}))
public class Sohbet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici kullanici1;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici kullanici2;

    @Column(nullable = false)
    private LocalDateTime sonMesajZamani = LocalDateTime.now();

    public Sohbet() {
    }

    public Integer getId() {
        return id;
    }

    public Kullanici getKullanici1() {
        return kullanici1;
    }

    public void setKullanici1(Kullanici kullanici1) {
        this.kullanici1 = kullanici1;
    }

    public Kullanici getKullanici2() {
        return kullanici2;
    }

    public void setKullanici2(Kullanici kullanici2) {
        this.kullanici2 = kullanici2;
    }

    public LocalDateTime getSonMesajZamani() {
        return sonMesajZamani;
    }

    public void setSonMesajZamani(LocalDateTime sonMesajZamani) {
        this.sonMesajZamani = sonMesajZamani;
    }

}
