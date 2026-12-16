package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class SifreSifirlamaOnayIstek {

    @NotBlank(message = "E-posta boş olamaz")
    @Email(message = "Geçerli bir e-posta adresi giriniz")
    private String email;

    @NotBlank(message = "Doğrulama kodu boş olamaz")
    @Pattern(regexp = "\\d{6}", message = "Doğrulama kodu 6 haneli olmalıdır")
    private String kod;

    @NotBlank(message = "Yeni şifre boş olamaz")
    @Size(min = 6, max = 72, message = "Şifre 6 ile 72 karakter arasında olmalıdır")
    private String yeniSifre;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKod() {
        return kod;
    }

    public void setKod(String kod) {
        this.kod = kod;
    }

    public String getYeniSifre() {
        return yeniSifre;
    }

    public void setYeniSifre(String yeniSifre) {
        this.yeniSifre = yeniSifre;
    }
}
