package com.ornek.meslekgunlugu.kontrol.web;

import java.security.Principal;
import java.util.Set;

import com.ornek.meslekgunlugu.servis.BildirimServis;
import com.ornek.meslekgunlugu.servis.TakipServis;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BildirimSayfaKontrol {

    private static final int SAYFA_BOYUTU = 30;

    private static final Set<String> WEB_FILTRELERI = Set.of("tumu", "yorumlar", "takdirler");

    private final BildirimServis bildirimServis;
    private final TakipServis takipServis;
    private final WebOrtakModel ortakModel;

    public BildirimSayfaKontrol(BildirimServis bildirimServis, TakipServis takipServis, WebOrtakModel ortakModel) {
        this.bildirimServis = bildirimServis;
        this.takipServis = takipServis;
        this.ortakModel = ortakModel;
    }

    @GetMapping("/bildirimler")
    public String bildirimler(@RequestParam(defaultValue = "tumu") String filtre,
                              @RequestParam(defaultValue = "0") int sayfa,
                              @RequestParam(defaultValue = "false") boolean parca,
                              Principal principal, Model model) {
        String secili = WEB_FILTRELERI.contains(filtre) ? filtre : "tumu";
        model.addAttribute("bildirimler", bildirimServis.listele(principal.getName(), secili, sayfa, SAYFA_BOYUTU));
        model.addAttribute("filtre", secili);
        model.addAttribute("devamAdresi", "/bildirimler?parca=true&filtre=" + secili + "&sayfa=" + (sayfa + 1));
        if (parca)
            return "uygulama/parcalar :: bildirimListesi";
        bildirimServis.tumunuOkunduYap(principal.getName());
        model.addAttribute("bildirimSayisi", 0);
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/bildirimler";
    }

    @PostMapping("/bildirimler/okundu")
    public String tumunuOkunduYap(Principal principal, HttpServletRequest istek) {
        bildirimServis.tumunuOkunduYap(principal.getName());
        return ortakModel.geri(istek, null, "/bildirimler");
    }

    @PostMapping("/takip-istegi/{id}/onayla")
    public String istegiOnayla(@PathVariable Integer id, Principal principal, HttpServletRequest istek,
                               RedirectAttributes yonlendirme) {
        yonlendirme.addFlashAttribute("bilgi", takipServis.istekOnayla(principal.getName(), id).getMesaj());
        return ortakModel.geri(istek, null, "/bildirimler");
    }

    @PostMapping("/takip-istegi/{id}/reddet")
    public String istegiReddet(@PathVariable Integer id, Principal principal, HttpServletRequest istek,
                               RedirectAttributes yonlendirme) {
        yonlendirme.addFlashAttribute("bilgi", takipServis.istekReddet(principal.getName(), id).getMesaj());
        return ortakModel.geri(istek, null, "/bildirimler");
    }
}
