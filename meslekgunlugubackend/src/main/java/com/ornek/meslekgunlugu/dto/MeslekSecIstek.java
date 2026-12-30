package com.ornek.meslekgunlugu.dto;

import jakarta.validation.constraints.*;

public class MeslekSecIstek {

    @NotNull(message = "Meslek seçilmelidir")
    private Integer meslekId;

    public Integer getMeslekId() {
        return meslekId;
    }

    public void setMeslekId(Integer meslekId) {
        this.meslekId = meslekId;
    }
}
