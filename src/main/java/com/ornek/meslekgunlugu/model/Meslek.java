package com.ornek.meslekgunlugu.model;

import jakarta.persistence.*;

@Entity
@Table(name = "meslek")
public class Meslek {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 80)
    private String ad;

    public Meslek() {
    }

    public Integer getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

}
