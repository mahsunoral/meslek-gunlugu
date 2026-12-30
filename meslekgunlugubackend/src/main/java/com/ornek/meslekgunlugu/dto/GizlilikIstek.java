package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class GizlilikIstek {

    @NotNull(message = "gizliProfil alanı zorunludur")
    private Boolean gizliProfil;

    public Boolean getGizliProfil() {
        return gizliProfil;
    }

    public void setGizliProfil(Boolean gizliProfil) {
        this.gizliProfil = gizliProfil;
    }
}
