package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class MesajIstek {

    @NotBlank(message = "Mesaj boş olamaz")
    @Size(max = 2000, message = "Mesaj en fazla 2000 karakter olabilir")
    private String icerik;

    public String getIcerik() {
        return icerik;
    }

    public void setIcerik(String icerik) {
        this.icerik = icerik;
    }
}
