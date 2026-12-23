package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bildirim")
public class Bildirim {

    public static final String TUR_TAKDIR = "TAKDIR";
    public static final String TUR_YORUM = "YORUM";
    public static final String TUR_TAKIP = "TAKIP";
    public static final String TUR_TAKIP_ISTEGI = "TAKIP_ISTEGI";
    public static final String TUR_YENIDEN_PAYLASIM = "YENIDEN_PAYLASIM";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici alici;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Kullanici tetikleyen;

    @Column(nullable = false, length = 30)
    private String tur;

    @ManyToOne
    @JoinColumn(nullable = true)
    private Gunluk gunluk;

    @ManyToOne
    @JoinColumn(nullable = true)
    private Yorum yorum;

    @Column(nullable = false)
    private boolean okundu = false;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public Bildirim() {
    }

    public Integer getId() {
        return id;
    }

    public Kullanici getAlici() {
        return alici;
    }

    public void setAlici(Kullanici alici) {
        this.alici = alici;
    }

    public Kullanici getTetikleyen() {
        return tetikleyen;
    }

    public void setTetikleyen(Kullanici tetikleyen) {
        this.tetikleyen = tetikleyen;
    }

    public String getTur() {
        return tur;
    }

    public void setTur(String tur) {
        this.tur = tur;
    }

    public Gunluk getGunluk() {
        return gunluk;
    }

    public void setGunluk(Gunluk gunluk) {
        this.gunluk = gunluk;
    }

    public Yorum getYorum() {
        return yorum;
    }

    public void setYorum(Yorum yorum) {
        this.yorum = yorum;
    }

    public boolean isOkundu() {
        return okundu;
    }

    public void setOkundu(boolean okundu) {
        this.okundu = okundu;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

}
