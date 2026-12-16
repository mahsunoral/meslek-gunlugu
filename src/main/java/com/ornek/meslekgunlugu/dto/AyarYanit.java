package com.ornek.meslekgunlugu.dto;

public class AyarYanit {

    private boolean gizliProfil;

    private String kullaniciAdi;

    private boolean yorumBildirimi;

    private boolean takdirBildirimi;

    private boolean mesajBildirimi;

    private String dil;

    public boolean isGizliProfil() {
        return gizliProfil;
    }

    public void setGizliProfil(boolean gizliProfil) {
        this.gizliProfil = gizliProfil;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public boolean isYorumBildirimi() {
        return yorumBildirimi;
    }

    public void setYorumBildirimi(boolean yorumBildirimi) {
        this.yorumBildirimi = yorumBildirimi;
    }

    public boolean isTakdirBildirimi() {
        return takdirBildirimi;
    }

    public void setTakdirBildirimi(boolean takdirBildirimi) {
        this.takdirBildirimi = takdirBildirimi;
    }

    public boolean isMesajBildirimi() {
        return mesajBildirimi;
    }

    public void setMesajBildirimi(boolean mesajBildirimi) {
        this.mesajBildirimi = mesajBildirimi;
    }

    public String getDil() {
        return dil;
    }

    public void setDil(String dil) {
        this.dil = dil;
    }
}
