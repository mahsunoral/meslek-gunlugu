package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class OdemeIstek {

    @NotBlank(message = "TC kimlik numarası boş olamaz")
    @Pattern(regexp = "[1-9][0-9]{10}", message = "TC kimlik numarası 11 haneli olmalı")
    private String tcKimlikNo;

    @Pattern(regexp = "|\\+?[0-9 ]{10,20}", message = "Telefon numarası geçersiz")
    private String telefon;

    @NotBlank(message = "Adres boş olamaz")
    @Size(max = 200, message = "Adres en fazla 200 karakter olabilir")
    private String adres;

    public String getTcKimlikNo() {
        return tcKimlikNo;
    }

    public void setTcKimlikNo(String tcKimlikNo) {
        this.tcKimlikNo = tcKimlikNo;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }
}
