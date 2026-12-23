package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "siparis_urun")
public class SiparisUrun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Siparis siparis;

    @Column(nullable = false, length = 80)
    private String urunAdi;

    @Column(nullable = false)
    private int adet;

    @Column(nullable = false)
    private BigDecimal birimFiyat;

    public SiparisUrun() {
    }

    public Integer getId() {
        return id;
    }

    public Siparis getSiparis() {
        return siparis;
    }

    public void setSiparis(Siparis siparis) {
        this.siparis = siparis;
    }

    public String getUrunAdi() {
        return urunAdi;
    }

    public void setUrunAdi(String urunAdi) {
        this.urunAdi = urunAdi;
    }

    public int getAdet() {
        return adet;
    }

    public void setAdet(int adet) {
        this.adet = adet;
    }

    public BigDecimal getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(BigDecimal birimFiyat) {
        this.birimFiyat = birimFiyat;
    }

    public BigDecimal getAraToplam() {
        return birimFiyat.multiply(BigDecimal.valueOf(adet));
    }

}
