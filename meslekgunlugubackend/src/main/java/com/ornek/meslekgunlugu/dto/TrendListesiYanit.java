package com.ornek.meslekgunlugu.dto;

import java.util.ArrayList;
import java.util.List;

public class TrendListesiYanit {

    public static final String DONEM_BUGUN = "BUGUN";
    public static final String DONEM_HAFTA = "HAFTA";

    private String donem = DONEM_BUGUN;

    private List<TrendYanit> trendler = new ArrayList<>();

    public TrendListesiYanit(String donem, List<TrendYanit> trendler) {
        this.donem = donem;
        this.trendler = trendler;
    }

    public String getDonem() {
        return donem;
    }

    public List<TrendYanit> getTrendler() {
        return trendler;
    }
}
