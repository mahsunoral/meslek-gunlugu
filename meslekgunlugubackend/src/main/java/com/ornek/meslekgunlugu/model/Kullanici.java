package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kullanici")
public class Kullanici {

    public static final String ROL_KULLANICI = "ROLE_USER";
    public static final String ROL_ADMIN = "ROLE_ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 80)
    private String adSoyad;

    @Column(nullable = false, unique = true, length = 30)
    private String kullaniciAdi;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String sifre;

    @Column(nullable = false, length = 20)
    private String rol = ROL_KULLANICI;

    @ManyToOne
    @JoinColumn
    private Meslek meslek;

    private Integer deneyimYili;

    @Column(length = 300)
    private String biyografi;

    @Column(length = 80)
    private String konum;

    @Column(length = 300)
    private String uzmanlikAlanlari;

    private String profilFotoUrl;

    private String kapakFotoUrl;

    @Column(nullable = false)
    private boolean gizliProfil = false;

    @Column(nullable = false)
    private boolean premium = false;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public Kullanici() {
    }

    public Integer getId() {
        return id;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Meslek getMeslek() {
        return meslek;
    }

    public void setMeslek(Meslek meslek) {
        this.meslek = meslek;
    }

    public Integer getDeneyimYili() {
        return deneyimYili;
    }

    public void setDeneyimYili(Integer deneyimYili) {
        this.deneyimYili = deneyimYili;
    }

    public String getBiyografi() {
        return biyografi;
    }

    public void setBiyografi(String biyografi) {
        this.biyografi = biyografi;
    }

    public String getKonum() {
        return konum;
    }

    public void setKonum(String konum) {
        this.konum = konum;
    }

    public String getProfilFotoUrl() {
        return profilFotoUrl;
    }

    public void setProfilFotoUrl(String profilFotoUrl) {
        this.profilFotoUrl = profilFotoUrl;
    }

    public String getKapakFotoUrl() {
        return kapakFotoUrl;
    }

    public void setKapakFotoUrl(String kapakFotoUrl) {
        this.kapakFotoUrl = kapakFotoUrl;
    }

    public boolean isGizliProfil() {
        return gizliProfil;
    }

    public void setGizliProfil(boolean gizliProfil) {
        this.gizliProfil = gizliProfil;
    }

    public boolean isPremium() {
        return premium;
    }

    public void setPremium(boolean premium) {
        this.premium = premium;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

    public String getUzmanlikAlanlari() {
        return uzmanlikAlanlari;
    }

    public void setUzmanlikAlanlari(String uzmanlikAlanlari) {
        this.uzmanlikAlanlari = uzmanlikAlanlari;
    }
}
