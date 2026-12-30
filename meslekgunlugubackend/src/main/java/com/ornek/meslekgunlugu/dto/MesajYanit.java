package com.ornek.meslekgunlugu.dto;

import java.time.LocalDateTime;

public class MesajYanit {

    private Integer id;

    private Integer sohbetId;

    private KullaniciOzetYanit gonderen;

    private String aliciKullaniciAdi;

    private String icerik;

    private boolean benden;

    private boolean okundu;

    private boolean bildirimGoster;

    private LocalDateTime olusturmaZamani;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSohbetId() {
        return sohbetId;
    }

    public void setSohbetId(Integer sohbetId) {
        this.sohbetId = sohbetId;
    }

    public KullaniciOzetYanit getGonderen() {
        return gonderen;
    }

    public void setGonderen(KullaniciOzetYanit gonderen) {
        this.gonderen = gonderen;
    }

    public String getAliciKullaniciAdi() {
        return aliciKullaniciAdi;
    }

    public void setAliciKullaniciAdi(String aliciKullaniciAdi) {
        this.aliciKullaniciAdi = aliciKullaniciAdi;
    }

    public String getIcerik() {
        return icerik;
    }

    public void setIcerik(String icerik) {
        this.icerik = icerik;
    }

    public boolean isBenden() {
        return benden;
    }

    public void setBenden(boolean benden) {
        this.benden = benden;
    }

    public boolean isOkundu() {
        return okundu;
    }

    public void setOkundu(boolean okundu) {
        this.okundu = okundu;
    }

    public boolean isBildirimGoster() {
        return bildirimGoster;
    }

    public void setBildirimGoster(boolean bildirimGoster) {
        this.bildirimGoster = bildirimGoster;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }
}
