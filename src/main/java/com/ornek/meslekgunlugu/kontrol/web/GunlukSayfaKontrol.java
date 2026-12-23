package com.ornek.meslekgunlugu.kontrol.web;

import java.util.List;
import java.security.Principal;

import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.YorumYanit;
import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.servis.AramaServis;
import com.ornek.meslekgunlugu.servis.GunlukServis;
import com.ornek.meslekgunlugu.servis.EtkilesimServis;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GunlukSayfaKontrol {

    public static final String MOD_YENI = "YENI";
    public static final String MOD_TASLAK = "TASLAK";

    public static final String SEKME_TUMU = "tumu";
    public static final String SEKME_TAKIP = "takip";

    private static final int SAYFA_BOYUTU = 20;

    private final GunlukServis gunlukServis;
    private final AramaServis aramaServis;
    private final EtkilesimServis etkilesimServis;
    private final WebOrtakModel ortakModel;

    public GunlukSayfaKontrol(GunlukServis gunlukServis, AramaServis aramaServis, EtkilesimServis etkilesimServis,
                              WebOrtakModel ortakModel) {
        this.gunlukServis = gunlukServis;
        this.aramaServis = aramaServis;
        this.etkilesimServis = etkilesimServis;
        this.ortakModel = ortakModel;
    }

    @GetMapping("/")
    public String akis(@RequestParam(defaultValue = SEKME_TUMU) String sekme,
                       @RequestParam(defaultValue = "0") int sayfa,
                       @RequestParam(defaultValue = "false") boolean parca,
                       Principal principal, Model model) {
        if (principal == null)
            return "redirect:/kesfet";

        boolean takip = SEKME_TAKIP.equals(sekme);
        SayfaYanit<GunlukYanit> gunlukler;
        if (takip)
            gunlukler = gunlukServis.takipAkisi(principal.getName(), sayfa, SAYFA_BOYUTU);
        else
            gunlukler = aramaServis.gunlukAra(principal.getName(), "", null, AramaServis.SIRALAMA_YENI,
                    sayfa, SAYFA_BOYUTU);

        String seciliSekme = takip ? SEKME_TAKIP : SEKME_TUMU;
        model.addAttribute("gunlukler", gunlukler);
        model.addAttribute("sekme", seciliSekme);
        model.addAttribute("devamAdresi", "/?parca=true&sekme=" + seciliSekme + "&sayfa=" + (sayfa + 1));
        if (parca)
            return "uygulama/parcalar :: gunlukListesi";

        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/akis";
    }

    @GetMapping("/gunluk/{id}")
    public String detay(@PathVariable Integer id, Principal principal, Model model) {
        String email = principal == null ? null : principal.getName();
        GunlukYanit gunluk = gunlukServis.detay(email, id);
        if (Gunluk.DURUM_TASLAK.equals(gunluk.getDurum()))
            return "redirect:/taslak/" + id;

        SayfaYanit<YorumYanit> yorumlar = etkilesimServis.yorumlar(email, id, 0, 200);
        model.addAttribute("gunluk", gunluk);
        model.addAttribute("yorumlar", yorumlar);
        if (email != null)
            ortakModel.sagSutunuDoldur(email, model);
        return "uygulama/gunluk-detay";
    }

    @PostMapping("/gunluk/{id}/yorum")
    public String yorumYaz(@PathVariable Integer id, @RequestParam String icerik, Principal principal,
                           RedirectAttributes yonlendirme) {
        String metin = icerik.trim();
        if (metin.isEmpty()) {
            yonlendirme.addFlashAttribute("hata", "Yorum boş olamaz");
        } else if (metin.length() > 1000) {
            yonlendirme.addFlashAttribute("hata", "Yorum en fazla 1000 karakter olabilir");
        } else {
            etkilesimServis.yorumYaz(principal.getName(), id, metin);
        }
        return "redirect:/gunluk/" + id + "#yorumlar";
    }

    @PostMapping("/yorum/{id}/sil")
    public String yorumSil(@PathVariable Integer id, @RequestParam Integer gunlukId, Principal principal,
                           RedirectAttributes yonlendirme) {
        etkilesimServis.yorumSil(principal.getName(), id);
        yonlendirme.addFlashAttribute("bilgi", "Yorum silindi");
        return "redirect:/gunluk/" + gunlukId + "#yorumlar";
    }

    @GetMapping("/gunluk/yeni")
    public String yeniGunluk(Principal principal, Model model) {
        model.addAttribute("mod", MOD_YENI);
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/gunluk-yaz";
    }

    @PostMapping("/gunluk/yeni")
    public String paylas(@RequestParam(required = false) String icerik,
                         @RequestParam(required = false) List<MultipartFile> foto,
                         Principal principal, RedirectAttributes yonlendirme) {
        gunlukServis.paylas(principal.getName(), icerik, foto);
        yonlendirme.addFlashAttribute("bilgi", "Günlüğün paylaşıldı");
        return "redirect:/";
    }

    @PostMapping("/gunluk/{id}/sil")
    public String sil(@PathVariable Integer id, @RequestParam(required = false) String donus,
                      Principal principal, HttpServletRequest istek, RedirectAttributes yonlendirme) {
        gunlukServis.sil(principal.getName(), id);
        yonlendirme.addFlashAttribute("bilgi", "Günlük silindi");
        if (donus == null && istek.getHeader("Referer") != null && istek.getHeader("Referer").contains("/gunluk/" + id))
            return "redirect:/";
        return ortakModel.geri(istek, donus, "/");
    }

    @GetMapping("/taslaklar")
    public String taslaklar(Principal principal, Model model) {
        model.addAttribute("taslaklar", gunlukServis.taslaklarim(principal.getName()));
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/taslaklar";
    }

    @PostMapping("/taslak/kaydet")
    public String taslakKaydet(@RequestParam(required = false) String icerik,
                               @RequestParam(required = false) List<MultipartFile> foto,
                               Principal principal, RedirectAttributes yonlendirme) {
        gunlukServis.taslakKaydet(principal.getName(), icerik, foto);
        yonlendirme.addFlashAttribute("bilgi", "Taslak olarak kaydedildi");
        return "redirect:/taslaklar";
    }

    @GetMapping("/taslak/{id}")
    public String taslakSayfasi(@PathVariable Integer id, Principal principal, Model model) {
        GunlukYanit taslak = gunlukServis.detay(principal.getName(), id);
        if (!Gunluk.DURUM_TASLAK.equals(taslak.getDurum()))
            return "redirect:/gunluk/" + id;

        model.addAttribute("mod", MOD_TASLAK);
        model.addAttribute("gunluk", taslak);
        ortakModel.sagSutunuDoldur(principal.getName(), model);
        return "uygulama/gunluk-yaz";
    }

    @PostMapping("/taslak/{id}/kaydet")
    public String taslakGuncelle(@PathVariable Integer id,
                                 @RequestParam(required = false) String icerik,
                                 @RequestParam(required = false) List<MultipartFile> foto,
                                 @RequestParam(defaultValue = "false") boolean fotoKaldir,
                                 Principal principal, RedirectAttributes yonlendirme) {
        gunlukServis.taslakGuncelle(principal.getName(), id, icerik, foto, fotoKaldir);
        yonlendirme.addFlashAttribute("bilgi", "Taslak kaydedildi");
        return "redirect:/taslaklar";
    }

    @PostMapping("/taslak/{id}/yayinla")
    public String taslakYayinla(@PathVariable Integer id,
                                @RequestParam(required = false) String icerik,
                                @RequestParam(required = false) List<MultipartFile> foto,
                                @RequestParam(defaultValue = "false") boolean fotoKaldir,
                                Principal principal, RedirectAttributes yonlendirme) {
        gunlukServis.taslakGuncelle(principal.getName(), id, icerik, foto, fotoKaldir);
        gunlukServis.yayinla(principal.getName(), id);
        yonlendirme.addFlashAttribute("bilgi", "Günlüğün paylaşıldı");
        return "redirect:/";
    }

    @PostMapping("/taslak/{id}/sil")
    public String taslakSil(@PathVariable Integer id, Principal principal, RedirectAttributes yonlendirme) {
        gunlukServis.taslakSil(principal.getName(), id);
        yonlendirme.addFlashAttribute("bilgi", "Taslak silindi");
        return "redirect:/taslaklar";
    }
}
