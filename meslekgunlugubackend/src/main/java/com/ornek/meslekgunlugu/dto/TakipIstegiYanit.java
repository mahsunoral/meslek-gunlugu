package com.ornek.meslekgunlugu.dto;

import java.time.LocalDateTime;

public class TakipIstegiYanit {

    private Integer id;

    private KullaniciOzetYanit kullanici;

    private LocalDateTime olusturmaZamani;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public KullaniciOzetYanit getKullanici() {
        return kullanici;
    }

    public void setKullanici(KullaniciOzetYanit kullanici) {
        this.kullanici = kullanici;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }
}
