package com.ornek.meslekgunlugu.kontrol.web;

import java.security.Principal;
import java.util.List;

import com.ornek.meslekgunlugu.dto.BildirimAyarIstek;
import com.ornek.meslekgunlugu.dto.ProfilDuzenleIstek;
import com.ornek.meslekgunlugu.dto.ProfilYanit;
import com.ornek.meslekgunlugu.servis.GunlukServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.MeslekServis;
import com.ornek.meslekgunlugu.servis.OdemeServis;
import com.ornek.meslekgunlugu.servis.ProfilServis;
import com.ornek.meslekgunlugu.servis.TakipServis;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfilSayfaKontrol {

    public static final List<String> SEKMELER = List.of("gunlukler", "yorumlar", "yeniden", "takdirler");

    private static final int SAYFA_BOYUTU = 20;

    private final KullaniciServis kullaniciServis;
    private final ProfilServis profilServis;
    private final GunlukServis gunlukServis;
    private final TakipServis takipServis;
    private final MeslekServis meslekServis;
    private final OdemeServis odemeServis;
    private final WebOrtakModel ortakModel;

    public ProfilSayfaKontrol(KullaniciServis kullaniciServis, ProfilServis profilServis, GunlukServis gunlukServis,
                              TakipServis takipServis, MeslekServis meslekServis, OdemeServis odemeServis,
                              WebOrtakModel ortakModel) {
        this.kullaniciServis = kullaniciServis;
        this.profilServis = profilServis;
        this.gunlukServis = gunlukServis;
        this.takipServis = takipServis;
        this.meslekServis = meslekServis;
        this.odemeServis = odemeServis;
        this.ortakModel = ortakModel;
    }

    @GetMapping("/profil")
    public String profilim(Principal principal) {
        return "redirect:/kullanici/" + profilServis.profilim(principal.getName()).getKullaniciAdi();
    }

    @GetMapping("/kullanici/{kullaniciAdi}")
    public String profil(@PathVariable String kullaniciAdi,
                         @RequestParam(defaultValue = "gunlukler") String sekme,
                         @RequestParam(defaultValue = "0") int sayfa,
                         @RequestParam(defaultValue = "false") boolean parca,
                         Principal principal, Model model) {
        String email = principal == null ? null : principal.getName();
        ProfilYanit profil = kullaniciServis.profilGetir(email, kullaniciAdi);

        String secili = SEKMELER.contains(sekme) ? sekme : "gunlukler";
        if ("takdirler".equals(secili) && !profil.isKendisi())
            secili = "gunlukler";

        String parcaAdi = "gunlukListesi";
        if (profil.isIcerikGorunur()) {
            if ("yorumlar".equals(secili)) {
                model.addAttribute("yorumlar",
                        gunlukServis.kullaniciYorumlari(email, kullaniciAdi, sayfa, SAYFA_BOYUTU));
                parcaAdi = "profilYorumListesi";
            } else if ("yeniden".equals(secili)) {
                model.addAttribute("gunlukler",
                        gunlukServis.kullaniciYenidenPaylasimlari(email, kullaniciAdi, sayfa, SAYFA_BOYUTU));
            } else if ("takdirler".equals(secili)) {
                model.addAttribute("gunlukler",
                        gunlukServis.takdirEttiklerim(email, sayfa, SAYFA_BOYUTU));
            } else {
                model.addAttribute("gunlukler",
                        gunlukServis.kullaniciGunlukleri(email, kullaniciAdi, sayfa, SAYFA_BOYUTU));
            }
        }
        model.addAttribute("profil", profil);
        model.addAttribute("sekme", secili);
        model.addAttribute("devamAdresi", "/kullanici/" + profil.getKullaniciAdi() + "?parca=true&sekme="
                + secili + "&sayfa=" + (sayfa + 1));
        if (parca) {
            if (principal == null && !"yorumlar".equals(secili))
                return "uygulama/parcalar :: misafirListesi";
            return "uygulama/parcalar :: " + parcaAdi;
        }
        if (principal == null)
            return "uygulama/misafir-profil";
        ortakModel.sagSutunuDoldur(principal.getName(), profil.getKullaniciAdi(), model);
        return "uygulama/profil";
    }

    @PostMapping("/kullanici/{kullaniciAdi}/takip")
    public String takip(@PathVariable String kullaniciAdi, @RequestParam String islem,
                        @RequestParam(required = false) String donus,
                        Principal principal, HttpServletRequest istek) {
        if ("cik".equals(islem))
            takipServis.takiptenCik(principal.getName(), kullaniciAdi);
        else
            takipServis.takipEt(principal.getName(), kullaniciAdi);
        return ortakModel.geri(istek, donus, "/kullanici/" + kullaniciAdi);
    }

    @GetMapping("/kullanici/{kullaniciAdi}/takipciler")
    public String takipciler(@PathVariable String kullaniciAdi, Principal principal, Model model) {
        return takipListesi(kullaniciAdi, false, principal, model);
    }

    @GetMapping("/kullanici/{kullaniciAdi}/takip-edilenler")
    public String takipEdilenler(@PathVariable String kullaniciAdi, Principal principal, Model model) {
        return takipListesi(kullaniciAdi, true, principal, model);
    }

    private String takipListesi(String kullaniciAdi, boolean edilenler, Principal principal, Model model) {
        ProfilYanit profil = kullaniciServis.profilGetir(principal.getName(), kullaniciAdi);
        model.addAttribute("profil", profil);
        model.addAttribute("edilenler", edilenler);
        if (edilenler)
            model.addAttribute("kisiler", takipServis.takipEdilenler(principal.getName(), kullaniciAdi, null, 0, 200));
        else
            model.addAttribute("kisiler", takipServis.takipciler(principal.getName(), kullaniciAdi, null, 0, 200));
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/takip-listesi";
    }

    @GetMapping("/profil/duzenle")
    public String duzenleSayfasi(Principal principal, Model model) {
        model.addAttribute("profil", profilServis.profilim(principal.getName()));
        model.addAttribute("meslekler", meslekServis.meslekleriAra(null));
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/profil-duzenle";
    }

    @PostMapping("/profil/duzenle")
    public String duzenle(@Valid @ModelAttribute ProfilDuzenleIstek duzenleme, BindingResult sonuc,
                          Principal principal, RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            yonlendirme.addFlashAttribute("hata", sonuc.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/profil/duzenle";
        }
        duzenleme.setKonum(profilServis.profilim(principal.getName()).getKonum());
        if (duzenleme.getUzmanlikAlanlari() == null)
            duzenleme.setUzmanlikAlanlari("");
        ProfilYanit profil = profilServis.duzenle(principal.getName(), duzenleme);
        yonlendirme.addFlashAttribute("bilgi", "Profil güncellendi");
        return "redirect:/kullanici/" + profil.getKullaniciAdi();
    }

    @PostMapping("/profil/foto")
    public String profilFoto(@RequestParam MultipartFile dosya, Principal principal, RedirectAttributes yonlendirme) {
        profilServis.profilFotoYukle(principal.getName(), dosya);
        yonlendirme.addFlashAttribute("bilgi", "Profil fotoğrafı güncellendi");
        return "redirect:/profil/duzenle";
    }

    @PostMapping("/profil/kapak")
    public String kapakFoto(@RequestParam MultipartFile dosya, Principal principal, RedirectAttributes yonlendirme) {
        profilServis.kapakFotoYukle(principal.getName(), dosya);
        yonlendirme.addFlashAttribute("bilgi", "Kapak fotoğrafı güncellendi");
        return "redirect:/profil/duzenle";
    }

    @GetMapping("/kaydedilenler")
    public String kaydedilenler(@RequestParam(defaultValue = "0") int sayfa,
                                @RequestParam(defaultValue = "false") boolean parca,
                                Principal principal, Model model) {
        model.addAttribute("gunlukler", gunlukServis.kaydedilenler(principal.getName(), sayfa, SAYFA_BOYUTU));
        model.addAttribute("devamAdresi", "/kaydedilenler?parca=true&sayfa=" + (sayfa + 1));
        if (parca)
            return "uygulama/parcalar :: gunlukListesi";
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/kaydedilenler";
    }

    @GetMapping("/ayarlar")
    public String ayarlar(Principal principal, Model model) {
        return ayarSayfasi("uygulama/ayarlar", principal, model);
    }

    @GetMapping("/ayarlar/gizlilik")
    public String gizlilik(Principal principal, Model model) {
        return ayarSayfasi("uygulama/ayarlar-gizlilik", principal, model);
    }

    @PostMapping("/ayarlar/gizlilik")
    public String gizlilikGuncelle(@RequestParam(defaultValue = "false") boolean gizliProfil, Principal principal,
                                   RedirectAttributes yonlendirme) {
        profilServis.gizlilikGuncelle(principal.getName(), gizliProfil);
        yonlendirme.addFlashAttribute("bilgi", gizliProfil ? "Profilin artık gizli" : "Profilin artık herkese açık");
        return "redirect:/ayarlar/gizlilik";
    }

    @PostMapping("/ayarlar/kullanici-adi")
    public String kullaniciAdiDegistir(@RequestParam String yeniKullaniciAdi, Principal principal,
                                       RedirectAttributes yonlendirme) {
        profilServis.kullaniciAdiDegistir(principal.getName(), yeniKullaniciAdi);
        yonlendirme.addFlashAttribute("bilgi", "Kullanıcı adın değiştirildi");
        return "redirect:/ayarlar/gizlilik";
    }

    @PostMapping("/ayarlar/sifre")
    public String sifreDegistir(@RequestParam String mevcutSifre, @RequestParam String yeniSifre,
                                @RequestParam String yeniSifreTekrar, Principal principal,
                                RedirectAttributes yonlendirme) {
        if (yeniSifre.length() < 6 || yeniSifre.length() > 72) {
            yonlendirme.addFlashAttribute("hata", "Şifre 6 ile 72 karakter arasında olmalıdır");
        } else if (!yeniSifre.equals(yeniSifreTekrar)) {
            yonlendirme.addFlashAttribute("hata", "Şifreler eşleşmiyor");
        } else {
            String mesaj = profilServis.sifreDegistir(principal.getName(), mevcutSifre, yeniSifre).getMesaj();
            yonlendirme.addFlashAttribute("bilgi", mesaj);
        }
        return "redirect:/ayarlar/gizlilik";
    }

    @GetMapping("/ayarlar/bildirimler")
    public String bildirimler(Principal principal, Model model) {
        return ayarSayfasi("uygulama/ayarlar-bildirimler", principal, model);
    }

    @PostMapping("/ayarlar/bildirimler")
    public String bildirimGuncelle(@RequestParam String tur, @RequestParam(defaultValue = "false") boolean acik,
                                   Principal principal) {
        BildirimAyarIstek istek = new BildirimAyarIstek();
        if ("yorum".equals(tur)) {
            istek.setYorumBildirimi(acik);
        } else if ("takdir".equals(tur)) {
            istek.setTakdirBildirimi(acik);
        } else if ("mesaj".equals(tur)) {
            istek.setMesajBildirimi(acik);
        } else {
            return "redirect:/ayarlar/bildirimler";
        }
        profilServis.bildirimAyarGuncelle(principal.getName(), istek);
        return "redirect:/ayarlar/bildirimler";
    }

    @GetMapping("/ayarlar/dil")
    public String dil(Principal principal, Model model) {
        return ayarSayfasi("uygulama/ayarlar-dil", principal, model);
    }

    @PostMapping("/ayarlar/dil")
    public String dilGuncelle(@RequestParam String dil, Principal principal) {
        profilServis.dilGuncelle(principal.getName(), dil);
        return "redirect:/ayarlar/dil";
    }

    @GetMapping("/premium")
    public String premium(@RequestParam(required = false) String odeme, Principal principal, Model model) {
        if ("basarili".equals(odeme))
            model.addAttribute("bilgi", "Ödemen alındı, Premium üyeliğin etkinleştirildi");
        else if ("hata".equals(odeme))
            model.addAttribute("hata", "Ödeme tamamlanamadı, kartından ücret alınmadıysa tekrar deneyebilirsin");
        model.addAttribute("profil", profilServis.profilim(principal.getName()));
        model.addAttribute("premiumFiyati", odemeServis.getPremiumFiyati());
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/premium";
    }

    @PostMapping("/premium/satin-al")
    public String premiumSatinAl(@RequestParam(required = false) String tcKimlikNo,
                                 @RequestParam(required = false) String telefon,
                                 @RequestParam(required = false) String adres,
                                 @RequestParam(required = false) String sehir,
                                 Principal principal, HttpServletRequest istek) {
        String donusAdresi = ServletUriComponentsBuilder.fromContextPath(istek)
                .path("/premium/odeme-sonuc").toUriString();
        return "redirect:" + odemeServis.premiumOdemeBaslat(principal.getName(), tcKimlikNo, telefon, adres, sehir,
                donusAdresi, istek.getRemoteAddr());
    }

    @PostMapping("/premium/odeme-sonuc")
    public String premiumOdemeSonuc(@RequestParam(required = false) String token) {
        return odemeServis.premiumOdemeTamamla(token) ? "redirect:/premium?odeme=basarili" : "redirect:/premium?odeme=hata";
    }

    @GetMapping("/ayarlar/destek")
    public String destek(Principal principal, Model model) {
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/ayarlar-destek";
    }

    private String ayarSayfasi(String gorunum, Principal principal, Model model) {
        model.addAttribute("ayar", profilServis.getir(principal.getName()));
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return gorunum;
    }
}
