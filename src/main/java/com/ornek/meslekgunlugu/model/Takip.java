package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "takip", uniqueConstraints = @UniqueConstraint(columnNames = {"takip_eden_id", "takip_edilen_id"}))
public class Takip {

    public static final String DURUM_BEKLIYOR = "BEKLIYOR";
    public static final String DURUM_ONAYLANDI = "ONAYLANDI";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici takipEden;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici takipEdilen;

    @Column(nullable = false, length = 20)
    private String durum = DURUM_ONAYLANDI;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public Takip() {
    }

    public Integer getId() {
        return id;
    }

    public Kullanici getTakipEden() {
        return takipEden;
    }

    public void setTakipEden(Kullanici takipEden) {
        this.takipEden = takipEden;
    }

    public Kullanici getTakipEdilen() {
        return takipEdilen;
    }

    public void setTakipEdilen(Kullanici takipEdilen) {
        this.takipEdilen = takipEdilen;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

}
