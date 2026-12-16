package com.ornek.meslekgunlugu.kontrol.web;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.MesajYanit;
import com.ornek.meslekgunlugu.dto.ProfilYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.servis.GunlukServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.MesajServis;
import com.ornek.meslekgunlugu.servis.TakipServis;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MesajSayfaKontrol {

    private static final int MESAJ_SAYISI = 50;
    private static final int PAYLAS_KISI_SAYISI = 50;

    private final MesajServis mesajServis;
    private final KullaniciServis kullaniciServis;
    private final GunlukServis gunlukServis;
    private final TakipServis takipServis;
    private final Gorunum gorunum;

    public MesajSayfaKontrol(MesajServis mesajServis, KullaniciServis kullaniciServis, GunlukServis gunlukServis,
                             TakipServis takipServis, Gorunum gorunum) {
        this.mesajServis = mesajServis;
        this.kullaniciServis = kullaniciServis;
        this.gunlukServis = gunlukServis;
        this.takipServis = takipServis;
        this.gorunum = gorunum;
    }

    @GetMapping("/mesajlar")
    public String sohbetler(@RequestParam(required = false) String ara, Principal principal, Model model) {
        model.addAttribute("sohbetler", mesajServis.sohbetler(principal.getName(), ara));
        model.addAttribute("ara", ara == null ? "" : ara);
        return "uygulama/mesajlar";
    }

    @GetMapping("/mesajlar/{kullaniciAdi}")
    public String sohbet(@PathVariable String kullaniciAdi, @RequestParam(required = false) String ara,
                         @RequestParam(defaultValue = "0") int sayfa, Principal principal, Model model) {
        ProfilYanit karsi = kullaniciServis.profilGetir(principal.getName(), kullaniciAdi);
        model.addAttribute("karsi", karsi);
        model.addAttribute("cevrimici", mesajServis.cevrimiciMi(karsi.getKullaniciAdi()));

        SayfaYanit<MesajYanit> sayfaSonucu = mesajServis.mesajlar(principal.getName(), kullaniciAdi, sayfa, MESAJ_SAYISI);
        List<MesajYanit> mesajlar = new ArrayList<>(sayfaSonucu.getIcerik());
        Collections.reverse(mesajlar);
        model.addAttribute("mesajlar", mesajlar);
        model.addAttribute("paylasilanlar", paylasilanGunlukler(principal.getName(), mesajlar));
        model.addAttribute("dahaEskiVar", !sayfaSonucu.isSonSayfa());
        model.addAttribute("sayfa", sayfa);

        model.addAttribute("mesajSayisi", mesajServis.okunmamisSayisi(principal.getName()).getSayi());

        model.addAttribute("sohbetler", mesajServis.sohbetler(principal.getName(), ara));
        model.addAttribute("ara", ara == null ? "" : ara);
        return "uygulama/mesajlar";
    }

    @PostMapping("/mesajlar/{kullaniciAdi}")
    public String mesajGonder(@PathVariable String kullaniciAdi, @RequestParam String icerik, Principal principal,
                              RedirectAttributes yonlendirme) {
        if (icerik.isBlank()) {
            yonlendirme.addFlashAttribute("hata", "Mesaj boş olamaz");
        } else if (icerik.length() > 2000) {
            yonlendirme.addFlashAttribute("hata", "Mesaj en fazla 2000 karakter olabilir");
        } else {
            mesajServis.gonder(principal.getName(), kullaniciAdi, icerik);
        }
        return "redirect:/mesajlar/" + kullaniciAdi;
    }

    @GetMapping("/mesajlar/paylasilan/{id}")
    public String paylasilanKart(@PathVariable Integer id, Principal principal, Model model) {
        model.addAttribute("g", gorunurGunluk(principal.getName(), id));
        model.addAttribute("gid", id);
        return "uygulama/parcalar :: paylasilanGunluk";
    }

    @GetMapping("/paylas/kisiler")
    public String paylasKisileri(@RequestParam(required = false) String ara, Principal principal, Model model) {
        String ben = kullaniciServis.emailIleGetir(principal.getName()).getKullaniciAdi();
        String aranan = ara == null ? "" : ara.trim().replaceFirst("^@", "");
        model.addAttribute("kisiler",
                takipServis.takipEdilenler(principal.getName(), ben, aranan, 0, PAYLAS_KISI_SAYISI).getIcerik());
        model.addAttribute("ara", aranan);
        return "uygulama/parcalar :: paylasKisileri";
    }

    private Map<Integer, GunlukYanit> paylasilanGunlukler(String email, List<MesajYanit> mesajlar) {
        Map<Integer, GunlukYanit> sonuc = new HashMap<>();
        for (MesajYanit m : mesajlar) {
            Integer id = gorunum.paylasilanGunlukId(m.getIcerik());
            if (id != null && !sonuc.containsKey(id)) {
                GunlukYanit g = gorunurGunluk(email, id);
                if (g != null)
                    sonuc.put(id, g);
            }
        }
        return sonuc;
    }

    private GunlukYanit gorunurGunluk(String email, Integer id) {
        try {
            GunlukYanit g = gunlukServis.detay(email, id);
            return "TASLAK".equals(g.getDurum()) ? null : g;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
