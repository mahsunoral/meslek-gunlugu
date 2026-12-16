package com.ornek.meslekgunlugu.dto;

import java.util.ArrayList;
import java.util.List;

public class YapayZekaIstek {

    private List<Mesaj> mesajlar = new ArrayList<>();

    public List<Mesaj> getMesajlar() {
        return mesajlar;
    }

    public void setMesajlar(List<Mesaj> mesajlar) {
        this.mesajlar = mesajlar;
    }

    public static class Mesaj {

        private String rol;

        private String icerik;

        public String getRol() {
            return rol;
        }

        public void setRol(String rol) {
            this.rol = rol;
        }

        public String getIcerik() {
            return icerik;
        }

        public void setIcerik(String icerik) {
            this.icerik = icerik;
        }
    }
}
