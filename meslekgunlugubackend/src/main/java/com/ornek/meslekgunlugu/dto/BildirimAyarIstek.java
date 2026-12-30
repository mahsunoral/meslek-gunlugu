package com.ornek.meslekgunlugu.dto;

public class BildirimAyarIstek {

    private Boolean yorumBildirimi;

    private Boolean takdirBildirimi;

    private Boolean mesajBildirimi;

    public Boolean getYorumBildirimi() {
        return yorumBildirimi;
    }

    public void setYorumBildirimi(Boolean yorumBildirimi) {
        this.yorumBildirimi = yorumBildirimi;
    }

    public Boolean getTakdirBildirimi() {
        return takdirBildirimi;
    }

    public void setTakdirBildirimi(Boolean takdirBildirimi) {
        this.takdirBildirimi = takdirBildirimi;
    }

    public Boolean getMesajBildirimi() {
        return mesajBildirimi;
    }

    public void setMesajBildirimi(Boolean mesajBildirimi) {
        this.mesajBildirimi = mesajBildirimi;
    }
}
