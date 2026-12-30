package com.ornek.meslekgunlugu.kontrol.web;

import java.security.Principal;

import com.ornek.meslekgunlugu.dto.BekleyenKayit;
import com.ornek.meslekgunlugu.dto.GirisYanit;
import com.ornek.meslekgunlugu.dto.KayitIstek;
import com.ornek.meslekgunlugu.dto.SifreSifirlamaOnayIstek;
import com.ornek.meslekgunlugu.istisna.CakismaIstisnasi;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.istisna.KimlikDogrulamaIstisnasi;
import com.ornek.meslekgunlugu.servis.KimlikServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.MeslekServis;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Controller
public class GirisSayfaKontrol {

    private static final String BEKLEYEN_KAYIT = "bekleyenKayit";

    private final KimlikServis kimlikServis;
    private final KullaniciServis kullaniciServis;
    private final MeslekServis meslekServis;
    private final SecurityContextRepository oturumDeposu = new HttpSessionSecurityContextRepository();

    public GirisSayfaKontrol(KimlikServis kimlikServis, KullaniciServis kullaniciServis,
                             MeslekServis meslekServis) {
        this.kimlikServis = kimlikServis;
        this.kullaniciServis = kullaniciServis;
        this.meslekServis = meslekServis;
    }

    @GetMapping("/giris")
    public String girisSayfasi(@RequestParam(required = false) String hata,
                               @RequestParam(required = false) String cikis,
                               @RequestParam(required = false) String sekme,
                               Principal principal, Model model) {
        if (principal != null)
            return "redirect:/";
        if (hata != null)
            model.addAttribute("hata", "E-posta/kullanıcı adı veya şifre hatalı");
        if (cikis != null)
            model.addAttribute("bilgi", "Çıkış yaptın");
        if (!model.containsAttribute("kayit"))
            model.addAttribute("kayit", new KayitIstek());
        if ("kayit".equals(sekme))
            model.addAttribute("kayitSekmesi", true);
        return "uygulama/giris";
    }

    @PostMapping("/kayit")
    public String kayitOl(@Valid @ModelAttribute("kayit") KayitIstek kayit, BindingResult sonuc,
                          HttpSession oturum, Model model) {
        String hata = null;
        for (FieldError e : sonuc.getFieldErrors()) {
            if (!e.getField().equals("meslekId")) {
                hata = e.getDefaultMessage();
                break;
            }
        }
        if (hata == null) {
            try {
                oturum.setAttribute(BEKLEYEN_KAYIT, kimlikServis.kayitHazirla(kayit));
                return "redirect:/meslek-sec";
            } catch (GecersizIstekIstisnasi | CakismaIstisnasi e) {
                hata = e.getMessage();
            }
        }
        model.addAttribute("hata", hata);
        model.addAttribute("kayitSekmesi", true);
        return "uygulama/giris";
    }

    @GetMapping("/meslek-sec")
    public String meslekSecSayfasi(HttpSession oturum, Principal principal, Model model) {
        if (principal != null)
            return "redirect:/";
        if (oturum.getAttribute(BEKLEYEN_KAYIT) == null)
            return "redirect:/giris?sekme=kayit";
        model.addAttribute("meslekler", meslekServis.meslekleriAra(null));
        return "uygulama/meslek-sec";
    }

    @PostMapping("/meslek-sec")
    public String meslekSec(@RequestParam(required = false) Integer meslekId, HttpSession oturum,
                            HttpServletRequest istek, HttpServletResponse yanit, Model model,
                            RedirectAttributes yonlendirme) {
        BekleyenKayit bekleyen = (BekleyenKayit) oturum.getAttribute(BEKLEYEN_KAYIT);
        if (bekleyen == null)
            return "redirect:/giris?sekme=kayit";
        try {
            GirisYanit giris = kimlikServis.kayitTamamla(bekleyen, meslekId);
            oturum.removeAttribute(BEKLEYEN_KAYIT);
            oturumAc(giris.getKullanici().getEmail(), istek, yanit);
            yonlendirme.addFlashAttribute("bilgi", "Hoş geldin! Hesabın oluşturuldu.");
            return "redirect:/";
        } catch (CakismaIstisnasi e) {
            oturum.removeAttribute(BEKLEYEN_KAYIT);
            yonlendirme.addFlashAttribute("hata", e.getMessage());
            return "redirect:/giris?sekme=kayit";
        } catch (GecersizIstekIstisnasi | KayitBulunamadiIstisnasi e) {
            model.addAttribute("hata", e.getMessage());
            model.addAttribute("meslekler", meslekServis.meslekleriAra(null));
            return "uygulama/meslek-sec";
        }
    }

    private void oturumAc(String email, HttpServletRequest istek, HttpServletResponse yanit) {
        UserDetails kullanici = kullaniciServis.loadUserByUsername(email);
        UsernamePasswordAuthenticationToken kimlik =
                UsernamePasswordAuthenticationToken.authenticated(kullanici, null, kullanici.getAuthorities());

        SecurityContext baglam = SecurityContextHolder.createEmptyContext();
        baglam.setAuthentication(kimlik);
        SecurityContextHolder.setContext(baglam);
        istek.getSession(true);
        istek.changeSessionId();
        oturumDeposu.saveContext(baglam, istek, yanit);
    }

    @GetMapping("/sifre-sifirlama")
    public String sifreSifirlamaSayfasi() {
        return "uygulama/sifre-sifirlama";
    }

    @PostMapping("/sifre-sifirlama")
    public String baglantiGonder(@RequestParam String email, Model model) {
        try {
            String taban = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
            kimlikServis.kodGonder(email, taban);
        } catch (GecersizIstekIstisnasi e) {
            model.addAttribute("hata", e.getMessage());
            model.addAttribute("email", email);
            return "uygulama/sifre-sifirlama";
        }
        model.addAttribute("email", email.trim());
        model.addAttribute("gonderildi", true);
        return "uygulama/sifre-sifirlama";
    }

    @GetMapping("/sifre-sifirlama/yeni")
    public String yeniSifreSayfasi(@RequestParam(required = false) String email,
                                   @RequestParam(required = false) String kod, Model model) {
        model.addAttribute("email", email == null ? "" : email);
        model.addAttribute("kod", kod == null ? "" : kod);
        return "uygulama/sifre-yeni";
    }

    @PostMapping("/sifre-sifirlama/onay")
    public String sifreyiSifirla(@Valid @ModelAttribute SifreSifirlamaOnayIstek onay, BindingResult sonuc,
                                 @RequestParam String yeniSifreTekrar,
                                 Model model, RedirectAttributes yonlendirme) {
        String hata = null;
        if (sonuc.hasErrors()) {
            hata = sonuc.getAllErrors().get(0).getDefaultMessage();
        } else if (!onay.getYeniSifre().equals(yeniSifreTekrar)) {
            hata = "Şifreler eşleşmiyor";
        } else {
            try {
                kimlikServis.onayla(onay);
                yonlendirme.addFlashAttribute("bilgi", "Şifren değiştirildi. Yeni şifrenle giriş yapabilirsin.");
                return "redirect:/giris";
            } catch (GecersizIstekIstisnasi | KayitBulunamadiIstisnasi | KimlikDogrulamaIstisnasi e) {
                hata = e.getMessage();
            }
        }
        model.addAttribute("hata", hata);
        model.addAttribute("email", onay.getEmail());
        model.addAttribute("kod", onay.getKod());
        return "uygulama/sifre-yeni";
    }
}
