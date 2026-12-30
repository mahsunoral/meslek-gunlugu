package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class YorumIstek {

    @NotBlank(message = "Yorum boş olamaz")
    @Size(max = 1000, message = "Yorum en fazla 1000 karakter olabilir")
    private String icerik;

    public String getIcerik() {
        return icerik;
    }

    public void setIcerik(String icerik) {
        this.icerik = icerik;
    }
}
