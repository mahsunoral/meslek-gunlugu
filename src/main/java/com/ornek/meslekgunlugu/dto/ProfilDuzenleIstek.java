package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class ProfilDuzenleIstek {

    @NotBlank(message = "İsim boş olamaz")
    @Size(max = 80, message = "İsim en fazla 80 karakter olabilir")
    private String adSoyad;

    private Integer meslekId;

    @Size(max = 300, message = "Biyografi en fazla 300 karakter olabilir")
    private String biyografi;

    @Size(max = 80, message = "Konum en fazla 80 karakter olabilir")
    private String konum;

    @Size(max = 300, message = "Uzmanlık alanları en fazla 300 karakter olabilir")
    private String uzmanlikAlanlari;

    @Min(value = 0, message = "Deneyim yılı negatif olamaz")
    @Max(value = 80, message = "Deneyim yılı 80'den büyük olamaz")
    private Integer deneyimYili;

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public Integer getMeslekId() {
        return meslekId;
    }

    public void setMeslekId(Integer meslekId) {
        this.meslekId = meslekId;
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

    public Integer getDeneyimYili() {
        return deneyimYili;
    }

    public void setDeneyimYili(Integer deneyimYili) {
        this.deneyimYili = deneyimYili;
    }

    public String getUzmanlikAlanlari() {
        return uzmanlikAlanlari;
    }

    public void setUzmanlikAlanlari(String uzmanlikAlanlari) {
        this.uzmanlikAlanlari = uzmanlikAlanlari;
    }
}
