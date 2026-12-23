package com.ornek.meslekgunlugu.kontrol.web;

import java.security.Principal;

import com.ornek.meslekgunlugu.dto.OdemeIstek;
import com.ornek.meslekgunlugu.model.Siparis;
import com.ornek.meslekgunlugu.servis.OdemeServis;
import com.ornek.meslekgunlugu.servis.ProfilServis;
import com.ornek.meslekgunlugu.servis.SiparisServis;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Controller
public class OdemeKontrol {

    private final OdemeServis odemeServis;
    private final SiparisServis siparisServis;
    private final ProfilServis profilServis;
    private final WebOrtakModel ortakModel;

    public OdemeKontrol(OdemeServis odemeServis, SiparisServis siparisServis, ProfilServis profilServis,
                        WebOrtakModel ortakModel) {
        this.odemeServis = odemeServis;
        this.siparisServis = siparisServis;
        this.profilServis = profilServis;
        this.ortakModel = ortakModel;
    }

    @GetMapping("/odeme")
    public String sayfa(@RequestParam(required = false) String durum, Principal principal, Model model) {
        if ("basarili".equals(durum))
            model.addAttribute("bilgi", "Ödemen alındı, Premium üyeliğin etkinleştirildi");
        else if ("hata".equals(durum))
            model.addAttribute("hata", "Ödeme tamamlanamadı, kartından ücret alınmadıysa tekrar deneyebilirsin");
        model.addAttribute("profil", profilServis.profilim(principal.getName()));
        model.addAttribute("premiumFiyati", siparisServis.getPremiumFiyati());
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/odeme";
    }

    @PostMapping("/odeme")
    public String odeme(@Valid @ModelAttribute OdemeIstek bilgiler, BindingResult sonuc, Principal principal,
                        HttpServletRequest istek, Model model, RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            yonlendirme.addFlashAttribute("hata", sonuc.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/odeme";
        }
        String donusAdresi = ServletUriComponentsBuilder.fromContextPath(istek).path("/odeme/sonuc").toUriString();
        Siparis siparis = siparisServis.siparisOlustur(principal.getName());
        String odemeFormu = odemeServis.odemeFormuOlustur(siparis, bilgiler, donusAdresi, istek.getRemoteAddr());
        model.addAttribute("siparis", siparis);
        model.addAttribute("urunler", siparisServis.siparisUrunleri(siparis));
        model.addAttribute("odemeFormu", odemeFormu);
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/odeme";
    }

    @PostMapping("/odeme/sonuc")
    public String odemeSonucu(@RequestParam(required = false) String token) {
        return odemeServis.odemeyiDogrula(token) ? "redirect:/odeme?durum=basarili" : "redirect:/odeme?durum=hata";
    }
}
