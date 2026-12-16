package com.ornek.meslekgunlugu.servis;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.KullaniciOzetYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.TrendListesiYanit;
import com.ornek.meslekgunlugu.dto.TrendYanit;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.repository.GunlukRepository;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class    AramaServis {

    public static final String SIRALAMA_POPULER = "POPULER";
    public static final String SIRALAMA_YENI = "YENI";

    public static final int EN_FAZLA_TREND = 10;

    private static final int EN_FAZLA_GUNLUK = 3000;
    private static final int EN_AZ_TREND = 3;
    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final Pattern BAGLANTI = Pattern.compile("(https?://|www\\.)\\S+", Pattern.CASE_INSENSITIVE);
    private static final Pattern KELIME = Pattern.compile("#?[\\p{L}\\p{N}]+(?:['’`][\\p{L}]+)?");

    private static final Set<String> DOLGU = Set.of(
            "acaba", "ama", "ancak", "artık", "aslında", "ayrıca", "bana", "bazen", "bazı", "belki", "ben", "bende",
            "benden", "beni", "benim", "beri", "bile", "bir", "biraz", "birçok", "biri", "birkaç", "birlikte", "birşey",
            "bize", "bizi", "bizim", "böyle", "bu", "buna", "bunda", "bundan", "bunlar", "bunları", "bunların", "bunu",
            "bunun", "burada", "buradan", "çok", "çünkü", "da", "daha", "dahi", "de", "değil", "diğer", "diye",
            "dolayı", "en", "gibi", "göre", "hangi", "hatta", "hem", "henüz", "hep", "hepsi", "her", "herkes", "hiç",
            "için", "ile", "ilgili", "ise", "işte", "kadar", "kendi", "kendime", "kendine", "kez", "ki", "kim", "kimse",
            "mı", "mi", "mu", "mü", "nasıl", "ne", "neden", "nerede", "neler", "niye", "niçin", "o", "olan",
            "olarak", "oldu", "olduğu", "olduğunu", "olmak", "olsun", "olur", "ona", "ondan", "onlar", "onları",
            "onların", "onu", "onun", "orada", "oysa", "öyle", "önce", "pek", "rağmen", "sadece", "sanki", "sen",
            "seni", "senin", "siz", "sizin", "sonra", "şey", "şeyi", "şeyler", "şimdi", "şöyle", "şu", "şuna", "şunu",
            "tabii", "tüm", "üzere", "var", "vardı", "ve", "veya", "ya", "yani", "yine", "yok", "zaten", "zira",
            "bugün", "bugünkü", "dün", "yarın", "sabah", "akşam", "gece", "gün", "günü", "günlük", "günlüğü",
            "hafta", "haftaki", "yeni", "iyi", "güzel", "tam", "the", "and", "for", "with", "this", "that",
            "you", "are", "was", "but", "not", "have", "from", "our", "your",
            "yeniden", "tekrar", "altında", "altına", "üstünde", "üzerinde", "üzerine", "içinde", "içine", "dışında",
            "arasında", "sırasında", "ardından", "yerine", "sonunda", "başında", "boyunca", "karşı", "doğru",
            "beraber", "hala", "hâlâ", "bence", "sanırım", "galiba", "herhalde", "oldukça", "gerçekten", "özellikle",
            "genelde", "genellikle", "sürekli", "hemen", "fazla", "epey", "bayağı", "tamam", "evet", "hayır",
            "teşekkürler", "merhaba", "selam", "ilk", "son", "bütün", "başka", "aynı", "böylece", "dolayısıyla",
            "üstelik", "yaptım", "yaptık", "yapıyorum", "yapıyoruz", "yapacağım", "yapmak", "ettim", "ettik",
            "edildi", "oldum", "olduk", "olacak", "geldi", "geldim", "gitti", "gittim", "aldım", "aldık", "verdim",
            "başladım", "başladık", "bitti", "bitirdim", "bitirdik", "gördüm", "kaldı");

    private final GunlukRepository gunlukRepository;
    private final KullaniciRepository kullaniciRepository;
    private final KullaniciServis kullaniciServis;
    private final Donusturucu donusturucu;

    public AramaServis(GunlukRepository gunlukRepository,
                       KullaniciRepository kullaniciRepository,
                       KullaniciServis kullaniciServis,
                       Donusturucu donusturucu) {
        this.gunlukRepository = gunlukRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.kullaniciServis = kullaniciServis;
        this.donusturucu = donusturucu;
    }

    @Transactional(readOnly = true)
    public SayfaYanit<GunlukYanit> gunlukAra(String email, String q, Integer meslekId, String siralama,
                                             int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.izleyenGetir(email);
        Pageable istek = SayfaYanit.sayfaIstegi(sayfa, boyut);
        String metin = aramaMetni(q);
        Integer meslek = meslekFiltresi(meslekId);

        Page<Gunluk> sonuc;
        if (siralama == null || siralama.isBlank() || SIRALAMA_POPULER.equalsIgnoreCase(siralama)) {
            sonuc = gunlukRepository.araPopuler(ben, metin, meslek, istek);
        } else if (SIRALAMA_YENI.equalsIgnoreCase(siralama)) {
            sonuc = gunlukRepository.araYeni(ben, metin, meslek, istek);
        } else {
            throw new GecersizIstekIstisnasi("siralama değeri POPULER veya YENI olmalıdır");
        }

        List<GunlukYanit> icerik = new ArrayList<>();
        for (Gunluk gunluk : sonuc.getContent()) {
            icerik.add(donusturucu.gunlukYanit(gunluk, ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<KullaniciOzetYanit> kullaniciAra(String email, String q, Integer meslekId,
                                                       int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.izleyenGetir(email);

        Page<Kullanici> sonuc = kullaniciRepository.ara(
                ben, aramaMetni(q), meslekFiltresi(meslekId), SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<KullaniciOzetYanit> icerik = new ArrayList<>();
        for (Kullanici kullanici : sonuc.getContent()) {
            icerik.add(donusturucu.ozetYanit(kullanici, ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public List<KullaniciOzetYanit> kullaniciOnerileri(String email, String q, int adet) {
        String metin = aramaMetni(q).replace("%", "").replace("_", "");
        if (metin.isBlank())
            return List.of();
        Kullanici ben = kullaniciServis.izleyenGetir(email);
        List<KullaniciOzetYanit> sonuc = new ArrayList<>();
        for (Kullanici k : kullaniciRepository.aramaOnerileri(metin, PageRequest.of(0, adet))) {
            sonuc.add(donusturucu.ozetYanit(k, ben));
        }
        return sonuc;
    }

    private String aramaMetni(String q) {
        if (q == null) {
            return "";
        }
        String metin = q.trim();
        if (metin.startsWith("@")) {
            metin = metin.substring(1);
        }
        return metin;
    }

    private Integer meslekFiltresi(Integer meslekId) {
        if (meslekId == null || meslekId < 0) {
            return 0;
        }
        return meslekId;
    }

    @Transactional(readOnly = true)
    public TrendListesiYanit trendler() {
        LocalDateTime bugun = LocalDateTime.now().toLocalDate().atStartOfDay();
        List<TrendYanit> liste = konular(bugun, TrendListesiYanit.DONEM_BUGUN);
        if (liste.size() >= EN_AZ_TREND) {
            return new TrendListesiYanit(TrendListesiYanit.DONEM_BUGUN, liste);
        }
        List<TrendYanit> haftalik = konular(bugun.minusDays(6), TrendListesiYanit.DONEM_HAFTA);
        if (haftalik.size() > liste.size()) {
            return new TrendListesiYanit(TrendListesiYanit.DONEM_HAFTA, haftalik);
        }
        return new TrendListesiYanit(TrendListesiYanit.DONEM_BUGUN, liste);
    }

    private List<TrendYanit> konular(LocalDateTime baslangic, String donem) {
        List<Object[]> kaynak = gunlukRepository.trendKaynagi(baslangic, PageRequest.of(0, EN_FAZLA_GUNLUK));

        Map<String, Sayac> sayaclar = new HashMap<>();
        for (Object[] satir : kaynak) {
            String icerik = (String) satir[0];
            Integer yazarId = (Integer) satir[1];
            String meslek = (String) satir[2];
            if (icerik != null)
                kelimeleriSay(sayaclar, icerik, yazarId, meslek);
        }

        List<Map.Entry<String, Sayac>> sirali = new ArrayList<>(sayaclar.entrySet());
        sirali.sort(new Comparator<Map.Entry<String, Sayac>>() {
            @Override
            public int compare(Map.Entry<String, Sayac> a, Map.Entry<String, Sayac> b) {
                Sayac x = a.getValue();
                Sayac y = b.getValue();
                if (x.yazarlar.size() != y.yazarlar.size())
                    return y.yazarlar.size() - x.yazarlar.size();
                if (x.gunluk != y.gunluk)
                    return y.gunluk - x.gunluk;
                if (x.toplam != y.toplam)
                    return y.toplam - x.toplam;
                return a.getKey().compareTo(b.getKey());
            }
        });

        List<TrendYanit> liste = new ArrayList<>();
        for (Map.Entry<String, Sayac> e : sirali) {
            if (liste.size() == EN_FAZLA_TREND)
                break;
            Sayac s = e.getValue();
            liste.add(new TrendYanit(gosterim(s), e.getKey(), aciklama(s, donem), s.gunluk, s.yazarlar.size()));
        }
        return liste;
    }

    private static void kelimeleriSay(Map<String, Sayac> sayaclar, String icerik, Integer yazarId, String meslek) {
        Set<String> buGunlukte = new HashSet<>();
        Matcher eslesme = KELIME.matcher(BAGLANTI.matcher(icerik).replaceAll(" "));
        while (eslesme.find()) {
            String yazim = eklerdenAyir(eslesme.group());
            String govde = yazim.startsWith("#") ? yazim.substring(1) : yazim;
            String kelime = govde.toLowerCase(TR);
            if (!gundemOlabilir(kelime))
                continue;

            Sayac sayac = sayaclar.get(kelime);
            if (sayac == null) {
                sayac = new Sayac();
                sayaclar.put(kelime, sayac);
            }
            sayac.toplam++;
            birArtir(sayac.yazimlar, yazim);
            if (buGunlukte.add(kelime)) {
                sayac.gunluk++;
                sayac.yazarlar.add(yazarId);
                if (meslek != null)
                    birArtir(sayac.meslekler, meslek);
            }
        }
    }

    private static void birArtir(Map<String, Integer> harita, String anahtar) {
        Integer deger = harita.get(anahtar);
        harita.put(anahtar, deger == null ? 1 : deger + 1);
    }

    private static String eklerdenAyir(String yazim) {
        for (int i = 0; i < yazim.length(); i++) {
            char c = yazim.charAt(i);
            if (c == '\'' || c == '’' || c == '`')
                return yazim.substring(0, i);
        }
        return yazim;
    }

    private static boolean gundemOlabilir(String kelime) {
        if (kelime.codePointCount(0, kelime.length()) < 3 || DOLGU.contains(kelime))
            return false;
        for (int i = 0; i < kelime.length(); i++) {
            if (Character.isLetter(kelime.charAt(i)))
                return true;
        }
        return false;
    }

    private static String gosterim(Sayac s) {
        String yazim = "";
        int enCok = -1;
        boolean enCokBuyukHarf = false;
        for (Map.Entry<String, Integer> e : s.yazimlar.entrySet()) {
            String aday = e.getKey();
            int sayi = e.getValue();
            boolean buyukHarf = buyukHarfleBasliyor(aday);
            if (sayi > enCok || (sayi == enCok && buyukHarf && !enCokBuyukHarf)) {
                yazim = aday;
                enCok = sayi;
                enCokBuyukHarf = buyukHarf;
            }
        }
        boolean etiket = yazim.startsWith("#");
        String govde = etiket ? yazim.substring(1) : yazim;
        if (!govde.isEmpty())
            govde = govde.substring(0, 1).toUpperCase(TR) + govde.substring(1);
        return etiket ? "#" + govde : govde;
    }

    private static boolean buyukHarfleBasliyor(String yazim) {
        String govde = yazim.replace("#", "");
        return !govde.isEmpty() && Character.isUpperCase(govde.charAt(0));
    }

    private static String aciklama(Sayac s, String donem) {
        String genel = TrendListesiYanit.DONEM_HAFTA.equals(donem) ? "Bu hafta gündemde" : "Bugün gündemde";
        String enCokMeslek = null;
        int enCokSayi = 0;
        for (Map.Entry<String, Integer> e : s.meslekler.entrySet()) {
            if (e.getValue() > enCokSayi) {
                enCokMeslek = e.getKey();
                enCokSayi = e.getValue();
            }
        }
        if (enCokMeslek != null && enCokSayi * 2 > s.gunluk)
            return enCokMeslek + " alanında gündemde";
        return genel;
    }

    private static class Sayac {
        int toplam;
        int gunluk;
        Set<Integer> yazarlar = new HashSet<>();
        Map<String, Integer> yazimlar = new HashMap<>();
        Map<String, Integer> meslekler = new HashMap<>();
    }
}
