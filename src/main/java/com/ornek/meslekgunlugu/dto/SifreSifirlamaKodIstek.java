package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class SifreSifirlamaKodIstek {

    @NotBlank(message = "E-posta boş olamaz")
    @Email(message = "Geçerli bir e-posta adresi giriniz")
    private String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
