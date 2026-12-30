package com.ornek.meslekgunlugu.dto;

import java.util.ArrayList;
import java.util.List;

public class ProfilYanit {

    private Integer id;

    private String adSoyad;

    private String kullaniciAdi;

    private String email;

    private MeslekYanit meslek;

    private Integer deneyimYili;

    private String biyografi;

    private String konum;

    private List<String> uzmanlikAlanlari = new ArrayList<>();

    private String profilFotoUrl;

    private String kapakFotoUrl;

    private boolean gizliProfil;
    private boolean premium;

    private long gunlukSayisi;

    private long takipciSayisi;

    private long takipEdilenSayisi;

    private boolean kendisi;

    private String takipDurumu;

    private boolean beniTakipEdiyor;

    private boolean icerikGorunur;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public MeslekYanit getMeslek() {
        return meslek;
    }

    public void setMeslek(MeslekYanit meslek) {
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

    public long getGunlukSayisi() {
        return gunlukSayisi;
    }

    public void setGunlukSayisi(long gunlukSayisi) {
        this.gunlukSayisi = gunlukSayisi;
    }

    public long getTakipciSayisi() {
        return takipciSayisi;
    }

    public void setTakipciSayisi(long takipciSayisi) {
        this.takipciSayisi = takipciSayisi;
    }

    public long getTakipEdilenSayisi() {
        return takipEdilenSayisi;
    }

    public void setTakipEdilenSayisi(long takipEdilenSayisi) {
        this.takipEdilenSayisi = takipEdilenSayisi;
    }

    public boolean isKendisi() {
        return kendisi;
    }

    public void setKendisi(boolean kendisi) {
        this.kendisi = kendisi;
    }

    public String getTakipDurumu() {
        return takipDurumu;
    }

    public void setTakipDurumu(String takipDurumu) {
        this.takipDurumu = takipDurumu;
    }

    public boolean isBeniTakipEdiyor() {
        return beniTakipEdiyor;
    }

    public void setBeniTakipEdiyor(boolean beniTakipEdiyor) {
        this.beniTakipEdiyor = beniTakipEdiyor;
    }

    public boolean isIcerikGorunur() {
        return icerikGorunur;
    }

    public void setIcerikGorunur(boolean icerikGorunur) {
        this.icerikGorunur = icerikGorunur;
    }

    public List<String> getUzmanlikAlanlari() {
        return uzmanlikAlanlari;
    }

    public void setUzmanlikAlanlari(List<String> uzmanlikAlanlari) {
        this.uzmanlikAlanlari = uzmanlikAlanlari;
    }
}
