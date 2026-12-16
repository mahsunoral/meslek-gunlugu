package com.ornek.meslekgunlugu.kontrol.web;

import java.net.URI;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.ornek.meslekgunlugu.dto.KullaniciOzetYanit;
import com.ornek.meslekgunlugu.dto.ProfilYanit;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.servis.AramaServis;
import com.ornek.meslekgunlugu.servis.BildirimServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.MesajServis;
import com.ornek.meslekgunlugu.servis.ProfilServis;
import com.ornek.meslekgunlugu.servis.YapayZekaServis;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.ornek.meslekgunlugu.kontrol.web")
public class WebOrtakModel {

    private static final int ONERILEN_HESAP = 3;

    private final ProfilServis profilServis;
    private final BildirimServis bildirimServis;
    private final MesajServis mesajServis;
    private final YapayZekaServis yapayZekaServis;
    private final AramaServis aramaServis;
    private final KullaniciServis kullaniciServis;

    public WebOrtakModel(ProfilServis profilServis,
                         BildirimServis bildirimServis,
                         MesajServis mesajServis,
                         YapayZekaServis yapayZekaServis,
                         AramaServis aramaServis,
                         KullaniciServis kullaniciServis) {
        this.profilServis = profilServis;
        this.bildirimServis = bildirimServis;
        this.mesajServis = mesajServis;
        this.yapayZekaServis = yapayZekaServis;
        this.aramaServis = aramaServis;
        this.kullaniciServis = kullaniciServis;
    }

    @ModelAttribute
    public void ortakBilgiler(Principal principal, Model model) {
        doldur(principal == null ? null : principal.getName(), model.asMap());
    }

    public void doldur(String email, Map<String, Object> model) {
        model.put("aiEtkin", yapayZekaServis.etkinMi());
        if (email == null)
            return;
        try {
            ProfilYanit ben = profilServis.profilim(email);
            model.put("ben", ben);
            model.put("bildirimSayisi", bildirimServis.okunmamisSayisi(email).getSayi());
            model.put("mesajSayisi", mesajServis.okunmamisSayisi(email).getSayi());
        } catch (KayitBulunamadiIstisnasi e) {
        }
    }

    public void sagSutunuDoldur(String email, Model model) {
        sagSutunuDoldur(email, null, model);
    }

    public void sagSutunuDoldur(String email, String haric, Model model) {
        List<KullaniciOzetYanit> onerilenler = new ArrayList<>();
        for (KullaniciOzetYanit kullanici : kullaniciServis.onerilenHesaplar(email, ONERILEN_HESAP + 1)) {
            if (onerilenler.size() == ONERILEN_HESAP)
                break;
            if (!kullanici.getKullaniciAdi().equals(haric))
                onerilenler.add(kullanici);
        }
        model.addAttribute("trend", aramaServis.trendler());
        model.addAttribute("onerilenler", onerilenler);
    }

    public String geri(HttpServletRequest istek, String donus, String varsayilan) {
        if (gecerli(donus))
            return "redirect:" + donus;

        String referer = istek.getHeader("Referer");
        if (referer != null) {
            try {
                URI adres = URI.create(referer);
                String yol = adres.getRawPath();
                if (adres.getRawQuery() != null)
                    yol = yol + "?" + adres.getRawQuery();
                if (gecerli(yol) && (adres.getHost() == null || adres.getHost().equals(istek.getServerName())))
                    return "redirect:" + yol;
            } catch (IllegalArgumentException e) {
            }
        }
        return "redirect:" + varsayilan;
    }

    private boolean gecerli(String yol) {
        return yol != null && yol.startsWith("/") && !yol.startsWith("//") && !yol.contains("\\")
                && !yol.startsWith("/giris") && !yol.startsWith("/error");
    }
}
