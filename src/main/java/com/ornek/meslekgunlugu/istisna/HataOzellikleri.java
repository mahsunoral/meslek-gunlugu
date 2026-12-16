package com.ornek.meslekgunlugu.istisna;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

@Component
public class HataOzellikleri extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest istek, ErrorAttributeOptions secenekler) {
        Map<String, Object> varsayilan = super.getErrorAttributes(istek, secenekler);

        String yol = String.valueOf(varsayilan.get("path"));
        if (!yol.startsWith("/api"))
            return varsayilan;

        int durum = 500;
        if (varsayilan.get("status") instanceof Integer)
            durum = (Integer) varsayilan.get("status");

        Map<String, Object> govde = new LinkedHashMap<>();
        govde.put("zaman", LocalDateTime.now());
        govde.put("durum", durum);
        govde.put("hata", varsayilan.get("error"));
        govde.put("mesaj", mesaj(durum));
        govde.put("yol", yol);
        return govde;
    }

    private String mesaj(int durum) {
        switch (durum) {
            case 400:
                return "İstek geçersiz";
            case 404:
                return "İstenen adres bulunamadı";
            case 405:
                return "Bu adres için kullanılan HTTP metodu desteklenmiyor";
            case 413:
                return "Dosya boyutu sınırı aşıldı";
            case 415:
                return "İstek gövdesinin türü desteklenmiyor";
            default:
                return "İstek işlenemedi";
        }
    }
}
