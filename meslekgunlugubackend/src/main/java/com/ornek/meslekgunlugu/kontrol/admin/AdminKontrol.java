package com.ornek.meslekgunlugu.kontrol.admin;

import com.ornek.meslekgunlugu.istisna.CakismaIstisnasi;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.model.Meslek;
import com.ornek.meslekgunlugu.repository.GunlukRepository;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import com.ornek.meslekgunlugu.servis.MeslekServis;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminKontrol {

    private final MeslekServis meslekServis;
    private final KullaniciRepository kullaniciRepository;
    private final GunlukRepository gunlukRepository;

    public AdminKontrol(MeslekServis meslekServis,
                        KullaniciRepository kullaniciRepository,
                        GunlukRepository gunlukRepository) {
        this.meslekServis = meslekServis;
        this.kullaniciRepository = kullaniciRepository;
        this.gunlukRepository = gunlukRepository;
    }

    @GetMapping("/admin/giris")
    public String girisSayfasi() {
        return "admin/giris";
    }

    @GetMapping("/admin")
    public String anasayfa(Model model) {
        model.addAttribute("meslekSayisi", meslekServis.tumMeslekleriGetir().size());
        model.addAttribute("kullaniciSayisi", kullaniciRepository.count());
        model.addAttribute("gunlukSayisi", gunlukRepository.count());
        return "admin/anasayfa";
    }

    @GetMapping("/admin/meslek/ekle")
    public String meslekFormu(Model model) {
        model.addAttribute("meslek", new Meslek());
        model.addAttribute("meslekler", meslekServis.tumMeslekleriGetir());
        return "admin/meslek_form";
    }

    @PostMapping("/admin/meslek/ekle")
    public String meslekKaydet(@ModelAttribute Meslek meslek, RedirectAttributes yonlendirme) {
        try {
            meslekServis.kaydet(meslek);
            yonlendirme.addFlashAttribute("basari", "Meslek eklendi: " + meslek.getAd());
        } catch (GecersizIstekIstisnasi | CakismaIstisnasi e) {
            yonlendirme.addFlashAttribute("hata", e.getMessage());
        }
        return "redirect:/admin/meslek/ekle";
    }

    @GetMapping("/admin/meslek/duzenle/{id}")
    public String duzenleFormu(@PathVariable Integer id, Model model, RedirectAttributes yonlendirme) {
        try {
            model.addAttribute("meslek", meslekServis.idIleGetir(id));
        } catch (KayitBulunamadiIstisnasi e) {
            yonlendirme.addFlashAttribute("hata", e.getMessage());
            return "redirect:/admin/meslek/ekle";
        }
        return "admin/meslek_duzenle";
    }

    @PostMapping("/admin/meslek/duzenle/{id}")
    public String meslekGuncelle(@PathVariable Integer id, @ModelAttribute Meslek meslek,
                                 RedirectAttributes yonlendirme) {
        try {
            meslekServis.guncelle(id, meslek.getAd());
            yonlendirme.addFlashAttribute("basari", "Meslek güncellendi");
        } catch (GecersizIstekIstisnasi | CakismaIstisnasi e) {
            yonlendirme.addFlashAttribute("hata", e.getMessage());
            return "redirect:/admin/meslek/duzenle/" + id;
        } catch (KayitBulunamadiIstisnasi e) {
            yonlendirme.addFlashAttribute("hata", e.getMessage());
        }
        return "redirect:/admin/meslek/ekle";
    }

    @PostMapping("/admin/meslek/sil/{id}")
    public String meslekSil(@PathVariable Integer id, RedirectAttributes yonlendirme) {
        try {
            meslekServis.sil(id);
            yonlendirme.addFlashAttribute("basari", "Meslek silindi");
        } catch (CakismaIstisnasi | KayitBulunamadiIstisnasi e) {
            yonlendirme.addFlashAttribute("hata", e.getMessage());
        }
        return "redirect:/admin/meslek/ekle";
    }
}
