package com.ornek.meslekgunlugu.servis;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.ornek.meslekgunlugu.dto.YapayZekaIstek;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class YapayZekaServis {

    private static final Logger log = LoggerFactory.getLogger(YapayZekaServis.class);

    public static final int MESAJ_SINIRI = 2000;
    public static final int GECMIS_SINIRI = 20;
    private static final int DAKIKA_PENCERESI = 10;
    private static final int PENCERE_SINIRI = 30;

    public static final String KAPALI_MESAJI = "Yapay zeka asistanı henüz etkinleştirilmedi. "
            + "Uygulamayı kuran kişi application.properties dosyasında "
            + "uygulama.yapay-zeka.api-anahtari değerini tanımladığında kullanılabilir.";

    private final String apiAnahtari;
    private final String model;
    private final String adres;
    private final int enFazlaToken;
    private final RestClient istemci;
    private final Map<Integer, List<Long>> istekZamanlari = new HashMap<>();

    public YapayZekaServis(@Value("${uygulama.yapay-zeka.api-anahtari:}") String apiAnahtari,
                           @Value("${uygulama.yapay-zeka.model:claude-haiku-5-5}") String model,
                           @Value("${uygulama.yapay-zeka.adres:https://api.anthropic.com/v1/messages}") String adres,
                           @Value("${uygulama.yapay-zeka.en-fazla-token:700}") int enFazlaToken) {
        this.apiAnahtari = apiAnahtari == null ? "" : apiAnahtari.trim();
        this.model = model;
        this.adres = adres;
        this.enFazlaToken = enFazlaToken;

        SimpleClientHttpRequestFactory fabrika = new SimpleClientHttpRequestFactory();
        fabrika.setConnectTimeout(Duration.ofSeconds(10));
        fabrika.setReadTimeout(Duration.ofSeconds(60));
        this.istemci = RestClient.builder().requestFactory(fabrika).build();
    }

    public boolean etkinMi() {
        return !apiAnahtari.isEmpty();
    }

    public String yanitla(Kullanici kullanici, YapayZekaIstek istek) {
        List<Map<String, String>> mesajlar = mesajlariHazirla(istek);
        if (!etkinMi()) {
            return KAPALI_MESAJI;
        }
        hizSiniriniKontrolEt(kullanici.getId());

        Map<String, Object> govde = new LinkedHashMap<>();
        govde.put("model", model);
        govde.put("max_tokens", enFazlaToken);
        govde.put("system", sistemMetni(kullanici));
        govde.put("messages", mesajlar);

        try {
            Map<?, ?> yanit = istemci.post()
                    .uri(adres)
                    .header("x-api-key", apiAnahtari)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .body(govde)
                    .retrieve()
                    .body(Map.class);
            String metin = metniAl(yanit);
            if (metin.isBlank()) {
                return "Şu anda bir yanıt üretemedim, lütfen tekrar dene.";
            }
            return metin.trim();
        } catch (RestClientException e) {
            log.warn("Yapay zeka istegi basarisiz: {}", e.getMessage());
            return "Asistana şu anda ulaşılamıyor. Biraz sonra tekrar dene.";
        }
    }

    private String sistemMetni(Kullanici kullanici) {
        String meslek = kullanici.getMeslek() != null ? kullanici.getMeslek().getAd() : "belirtilmemiş";
        return "Sen \"Meslek Günlüğü\" adlı sosyal uygulamanın yardımcı asistanısın. "
                + "Uygulamada her meslekten insanlar işleriyle ilgili kısa günlük notlar paylaşır. "
                + "Kullanıcının mesleki günlük yazmasına, notlarını özetlemesine, düzenlemesine "
                + "ve fikir üretmesine yardım et. Yanıtların kısa, sade ve Türkçe olsun "
                + "(kullanıcı başka bir dilde yazarsa o dilde yanıt ver). "
                + "Kullanıcının mesleği: " + meslek + ".";
    }

    private List<Map<String, String>> mesajlariHazirla(YapayZekaIstek istek) {
        if (istek == null || istek.getMesajlar() == null || istek.getMesajlar().isEmpty())
            throw new GecersizIstekIstisnasi("Mesaj boş olamaz");

        List<YapayZekaIstek.Mesaj> gecmis = istek.getMesajlar();
        if (gecmis.size() > GECMIS_SINIRI) {
            gecmis = gecmis.subList(gecmis.size() - GECMIS_SINIRI, gecmis.size());
        }

        List<Map<String, String>> sonuc = new ArrayList<>();
        for (YapayZekaIstek.Mesaj mesaj : gecmis) {
            String rol = "asistan".equals(mesaj.getRol()) ? "assistant" : "user";
            String icerik = mesaj.getIcerik() == null ? "" : mesaj.getIcerik().trim();
            if (icerik.isEmpty()) {
                continue;
            }
            if (icerik.length() > MESAJ_SINIRI)
                throw new GecersizIstekIstisnasi("Mesaj en fazla " + MESAJ_SINIRI + " karakter olabilir");
            if (sonuc.isEmpty() && rol.equals("assistant")) {
                continue;
            }
            if (!sonuc.isEmpty() && sonuc.get(sonuc.size() - 1).get("role").equals(rol)) {
                Map<String, String> onceki = sonuc.get(sonuc.size() - 1);
                onceki.put("content", onceki.get("content") + "\n\n" + icerik);
            } else {
                Map<String, String> yeni = new LinkedHashMap<>();
                yeni.put("role", rol);
                yeni.put("content", icerik);
                sonuc.add(yeni);
            }
        }
        if (sonuc.isEmpty() || !sonuc.get(sonuc.size() - 1).get("role").equals("user"))
            throw new GecersizIstekIstisnasi("Mesaj boş olamaz");
        return sonuc;
    }

    private synchronized void hizSiniriniKontrolEt(Integer kullaniciId) {
        long simdi = System.currentTimeMillis();
        long pencereBasi = simdi - Duration.ofMinutes(DAKIKA_PENCERESI).toMillis();
        List<Long> zamanlar = istekZamanlari.get(kullaniciId);
        if (zamanlar == null) {
            zamanlar = new ArrayList<>();
            istekZamanlari.put(kullaniciId, zamanlar);
        }
        while (!zamanlar.isEmpty() && zamanlar.get(0) < pencereBasi) {
            zamanlar.remove(0);
        }
        if (zamanlar.size() >= PENCERE_SINIRI)
            throw new GecersizIstekIstisnasi("Çok fazla mesaj gönderdin, birkaç dakika sonra tekrar dene");
        zamanlar.add(simdi);
    }

    private String metniAl(Map<?, ?> yanit) {
        if (yanit == null || !(yanit.get("content") instanceof List))
            return "";
        String metin = "";
        for (Object parca : (List<?>) yanit.get("content")) {
            if (parca instanceof Map) {
                Map<?, ?> p = (Map<?, ?>) parca;
                if ("text".equals(p.get("type")) && p.get("text") != null)
                    metin += p.get("text");
            }
        }
        return metin;
    }
}
