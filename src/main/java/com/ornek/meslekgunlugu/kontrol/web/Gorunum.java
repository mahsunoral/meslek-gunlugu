package com.ornek.meslekgunlugu.kontrol.web;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component("gorunum")
public class Gorunum {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter SAAT = DateTimeFormatter.ofPattern("HH:mm", TR);
    private static final DateTimeFormatter GUN_AY = DateTimeFormatter.ofPattern("d MMMM", TR);
    private static final DateTimeFormatter GUN_AY_KISA = DateTimeFormatter.ofPattern("d MMM", TR);
    private static final DateTimeFormatter GUN_AY_YIL = DateTimeFormatter.ofPattern("d MMM yyyy", TR);
    private static final DateTimeFormatter TAM_TARIH = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", TR);

    private static final String[] AVATAR_RENKLERI = {
            "bg-primary text-on-primary",
            "bg-secondary text-on-secondary"
    };
    private static final String[] AVATAR_ACIK_RENKLER = {
            "bg-primary/15 text-primary",
            "bg-secondary/20 text-secondary"
    };

    private static final String[] GUN_KISALTMALARI = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};

    private static final int BASLIK_SINIRI = 80;

    public String basHarfler(String ad) {
        if (ad == null || ad.isBlank())
            return "?";
        String[] kelimeler = ad.trim().split("\\s+");
        String ilk = kelimeler[0].substring(0, 1);
        if (kelimeler.length == 1)
            return ilk.toUpperCase(TR);
        String son = kelimeler[kelimeler.length - 1].substring(0, 1);
        return (ilk + son).toUpperCase(TR);
    }

    public String avatarRengi(Integer id) {
        int sira = id == null ? 0 : Math.floorMod(id, AVATAR_RENKLERI.length);
        return AVATAR_RENKLERI[sira];
    }

    public String avatarAcikRengi(Integer id) {
        int sira = id == null ? 0 : Math.floorMod(id, AVATAR_ACIK_RENKLER.length);
        return AVATAR_ACIK_RENKLER[sira];
    }

    public String baslik(String icerik) {
        int iki = baslikSonu(icerik);
        return iki < 0 ? null : icerik.substring(0, iki + 1);
    }

    public String govde(String icerik) {
        if (icerik == null)
            return "";
        int iki = baslikSonu(icerik);
        return iki < 0 ? icerik : icerik.substring(iki + 1);
    }

    private int baslikSonu(String icerik) {
        if (icerik == null)
            return -1;
        int iki = icerik.indexOf(':');
        if (iki < 2 || iki > BASLIK_SINIRI || iki + 1 >= icerik.length())
            return -1;
        if (!Character.isWhitespace(icerik.charAt(iki + 1)))
            return -1;
        String baslik = icerik.substring(0, iki);
        if (baslik.contains("\n") || baslik.contains("http"))
            return -1;
        return iki;
    }

    public String ozet(String icerik) {
        if (icerik == null || icerik.isBlank())
            return "Günlük";
        String baslik = baslik(icerik);
        if (baslik != null)
            return baslik.substring(0, baslik.length() - 1).trim();
        String tek = icerik.replaceAll("\\s+", " ").trim();
        return tek.length() <= 40 ? tek : tek.substring(0, 40).trim() + "…";
    }

    private static final java.util.regex.Pattern PAYLASILAN_GUNLUK =
            java.util.regex.Pattern.compile("^\\s*(?:https?://[^\\s/]+)?/gunluk/(\\d{1,9})/?\\s*$");

    public Integer paylasilanGunlukId(String icerik) {
        if (icerik == null)
            return null;
        java.util.regex.Matcher m = PAYLASILAN_GUNLUK.matcher(icerik);
        return m.matches() ? Integer.valueOf(m.group(1)) : null;
    }

    public String mesajOzeti(String icerik) {
        return paylasilanGunlukId(icerik) != null ? "Paylaşılan günlük" : icerik;
    }

    public String meslekDeneyim(String meslek, Integer deneyim) {
        String metin = meslek == null ? "" : meslek;
        if (deneyim != null && deneyim > 0)
            metin = metin.isEmpty() ? deneyim + " Yıl Deneyim" : metin + " • " + deneyim + " Yıl Deneyim";
        return metin;
    }

    public String tamTarih(LocalDateTime zaman) {
        return zaman == null ? "" : zaman.format(TAM_TARIH);
    }

    public String once(LocalDateTime zaman) {
        if (zaman == null)
            return "";
        LocalDateTime simdi = LocalDateTime.now();
        long dakika = Math.max(0, Duration.between(zaman, simdi).toMinutes());
        long gunFarki = Duration.between(zaman.toLocalDate().atStartOfDay(), simdi.toLocalDate().atStartOfDay()).toDays();
        if (dakika < 1)
            return "Az önce";
        if (dakika < 60)
            return dakika + " dakika önce";
        if (gunFarki == 0)
            return (dakika / 60) + " saat önce";
        if (gunFarki == 1)
            return "Dün";
        if (gunFarki < 7)
            return gunFarki + " gün önce";
        return zaman.getYear() == simdi.getYear() ? zaman.format(GUN_AY_KISA) : zaman.format(GUN_AY_YIL);
    }

    public String kisa(LocalDateTime zaman) {
        if (zaman == null)
            return "";
        long dakika = Math.max(0, Duration.between(zaman, LocalDateTime.now()).toMinutes());
        if (dakika < 1)
            return "şimdi";
        if (dakika < 60)
            return dakika + "d";
        if (dakika < 60 * 24)
            return (dakika / 60) + "s";
        if (dakika < 60 * 24 * 7)
            return (dakika / (60 * 24)) + "g";
        return zaman.format(GUN_AY_KISA);
    }

    public String sohbet(LocalDateTime zaman) {
        if (zaman == null)
            return "";
        LocalDate bugun = LocalDate.now();
        if (zaman.toLocalDate().equals(bugun))
            return zaman.format(SAAT);
        if (zaman.toLocalDate().equals(bugun.minusDays(1)))
            return "Dün";
        if (zaman.toLocalDate().isAfter(bugun.minusDays(7)))
            return GUN_KISALTMALARI[zaman.getDayOfWeek().getValue() - 1];
        return zaman.format(GUN_AY_KISA);
    }

    public String saat(LocalDateTime zaman) {
        return zaman == null ? "" : zaman.format(SAAT);
    }

    public String tam(LocalDateTime zaman) {
        return zaman == null ? "" : zaman.format(SAAT) + " · " + zaman.format(GUN_AY_YIL);
    }

    public String taslak(LocalDateTime zaman) {
        if (zaman == null)
            return "";
        LocalDate bugun = LocalDate.now();
        if (zaman.toLocalDate().equals(bugun))
            return "Bugün • " + zaman.format(SAAT);
        if (zaman.toLocalDate().equals(bugun.minusDays(1)))
            return "Dün • " + zaman.format(SAAT);
        return zaman.format(GUN_AY);
    }
}
