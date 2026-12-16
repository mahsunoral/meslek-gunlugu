package com.ornek.meslekgunlugu.kontrol.web;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

import com.ornek.meslekgunlugu.dto.MeslekYanit;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.servis.AramaServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.MeslekServis;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AramaSayfaKontrol {

    private static final int SAYFA_BOYUTU = 20;
    private static final int ONERI_SAYISI = 6;

    private final AramaServis aramaServis;
    private final MeslekServis meslekServis;
    private final WebOrtakModel ortakModel;
    private final KullaniciServis kullaniciServis;

    public AramaSayfaKontrol(AramaServis aramaServis, MeslekServis meslekServis, WebOrtakModel ortakModel,
                             KullaniciServis kullaniciServis) {
        this.aramaServis = aramaServis;
        this.meslekServis = meslekServis;
        this.ortakModel = ortakModel;
        this.kullaniciServis = kullaniciServis;
    }

    @GetMapping("/arama")
    public String arama(@RequestParam(defaultValue = "populer") String sekme,
                        @RequestParam(required = false) String q,
                        @RequestParam(required = false) Integer meslekId,
                        @RequestParam(defaultValue = "0") int sayfa,
                        @RequestParam(defaultValue = "false") boolean parca,
                        Principal principal, Model model) {
        if (principal == null)
            return "redirect:" + adres("/kesfet", sekme, q, meslekId);

        if (!parca && meslekId == null && (q == null || q.isBlank())) {
            Kullanici ben = kullaniciServis.emailIleGetir(principal.getName());
            if (ben.getMeslek() != null)
                return "redirect:" + adres("/arama", sekme, null, ben.getMeslek().getId());
        }
        if (!parca) {
            ortakModel.sagSutunuDoldur(principal.getName(), model);
        }
        return sayfa("/arama", principal.getName(), sekme, q, meslekId, sayfa, parca, model, "uygulama/arama");
    }

    @GetMapping("/arama/oneriler")
    public String oneriler(@RequestParam(required = false) String q, Principal principal, Model model) {
        String email = principal == null ? null : principal.getName();
        model.addAttribute("oneriler", aramaServis.kullaniciOnerileri(email, q, ONERI_SAYISI));
        model.addAttribute("q", q == null ? "" : q.trim());
        return "uygulama/parcalar :: aramaOnerileri";
    }

    @GetMapping("/kesfet")
    public String kesfet(@RequestParam(defaultValue = "populer") String sekme,
                         @RequestParam(required = false) String q,
                         @RequestParam(required = false) Integer meslekId,
                         @RequestParam(defaultValue = "0") int sayfa,
                         @RequestParam(defaultValue = "false") boolean parca,
                         Principal principal, Model model) {
        if (principal != null)
            return "redirect:" + adres("/arama", sekme, q, meslekId);

        return sayfa("/kesfet", null, sekme, q, meslekId, sayfa, parca, model, "uygulama/kesfet");
    }

    private String sayfa(String yol, String email, String sekme, String q, Integer meslekId, int sayfa,
                         boolean parca, Model model, String sablon) {
        boolean kisiler = "kisiler".equals(sekme);

        List<MeslekYanit> meslekler = meslekServis.meslekleriAra(null);
        MeslekYanit seciliMeslek = null;
        for (MeslekYanit meslek : meslekler) {
            if (meslek.getId().equals(meslekId)) {
                seciliMeslek = meslek;
                break;
            }
        }
        Integer filtre = seciliMeslek == null ? null : seciliMeslek.getId();

        if (kisiler) {
            model.addAttribute("kisiler", aramaServis.kullaniciAra(email, q, filtre, sayfa, SAYFA_BOYUTU));
        } else {
            model.addAttribute("gunlukler",
                    aramaServis.gunlukAra(email, q, filtre, AramaServis.SIRALAMA_POPULER, sayfa, SAYFA_BOYUTU));
        }

        String seciliSekme = kisiler ? "kisiler" : "populer";
        model.addAttribute("sekme", seciliSekme);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("meslekler", meslekler);
        model.addAttribute("seciliMeslek", seciliMeslek);
        model.addAttribute("aramaYolu", yol);
        Integer adresteki = filtre;
        if (filtre == null && "/arama".equals(yol))
            adresteki = 0;
        model.addAttribute("meslekParametresi", adresteki);
        model.addAttribute("devamAdresi", adres(yol, seciliSekme, q, adresteki) + "&parca=true&sayfa=" + (sayfa + 1));

        if (parca)
            return kisiler ? "uygulama/parcalar :: kisiListesi" : "uygulama/parcalar :: aramaListesi";
        return sablon;
    }

    private String adres(String yol, String sekme, String q, Integer meslekId) {
        String secili = "kisiler".equals(sekme) ? "kisiler" : "populer";
        String adres = yol + "?sekme=" + secili;
        if (meslekId != null)
            adres += "&meslekId=" + meslekId;
        if (q != null && !q.isBlank())
            adres += "&q=" + URLEncoder.encode(q, StandardCharsets.UTF_8);
        return adres;
    }
}
