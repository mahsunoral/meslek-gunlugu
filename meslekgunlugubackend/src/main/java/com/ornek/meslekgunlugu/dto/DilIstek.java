package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class DilIstek {

    @NotBlank(message = "Dil boş olamaz")
    @Pattern(regexp = "tr|en|de|fr", message = "Desteklenen diller: tr, en, de, fr")
    private String dil;

    public String getDil() {
        return dil;
    }

    public void setDil(String dil) {
        this.dil = dil;
    }
}
