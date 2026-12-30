package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;
import java.util.List;

import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.KullaniciOzetYanit;
import com.ornek.meslekgunlugu.dto.MesajliYanit;
import com.ornek.meslekgunlugu.dto.ProfilYanit;
import com.ornek.meslekgunlugu.dto.ProfilYorumYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.TakipIstegiYanit;
import com.ornek.meslekgunlugu.dto.TakipYanit;
import com.ornek.meslekgunlugu.servis.GunlukServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.TakipServis;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class KullaniciKontrol {

    private final KullaniciServis kullaniciServis;
    private final GunlukServis gunlukServis;
    private final TakipServis takipServis;

    public KullaniciKontrol(KullaniciServis kullaniciServis,
                            GunlukServis gunlukServis,
                            TakipServis takipServis) {
        this.kullaniciServis = kullaniciServis;
        this.gunlukServis = gunlukServis;
        this.takipServis = takipServis;
    }

    @GetMapping("/kullanicilar/{kullaniciAdi}")
    public ProfilYanit profil(@PathVariable String kullaniciAdi, Principal principal) {
        return kullaniciServis.profilGetir(principal == null ? null : principal.getName(), kullaniciAdi);
    }

    @GetMapping("/kullanicilar/{kullaniciAdi}/gunlukler")
    public SayfaYanit<GunlukYanit> gunlukler(@PathVariable String kullaniciAdi,
                                             @RequestParam(defaultValue = "0") int sayfa,
                                             @RequestParam(defaultValue = "20") int boyut,
                                             Principal principal) {
        return gunlukServis.kullaniciGunlukleri(principal == null ? null : principal.getName(), kullaniciAdi, sayfa, boyut);
    }

    @GetMapping("/kullanicilar/{kullaniciAdi}/yorumlar")
    public SayfaYanit<ProfilYorumYanit> yorumlar(@PathVariable String kullaniciAdi,
                                                 @RequestParam(defaultValue = "0") int sayfa,
                                                 @RequestParam(defaultValue = "20") int boyut,
                                                 Principal principal) {
        return gunlukServis.kullaniciYorumlari(principal == null ? null : principal.getName(), kullaniciAdi, sayfa, boyut);
    }

    @GetMapping("/kullanicilar/{kullaniciAdi}/yeniden-paylasimlar")
    public SayfaYanit<GunlukYanit> yenidenPaylasimlar(@PathVariable String kullaniciAdi,
                                                      @RequestParam(defaultValue = "0") int sayfa,
                                                      @RequestParam(defaultValue = "20") int boyut,
                                                      Principal principal) {
        return gunlukServis.kullaniciYenidenPaylasimlari(principal == null ? null : principal.getName(), kullaniciAdi, sayfa, boyut);
    }

    @PostMapping("/kullanicilar/{kullaniciAdi}/takip")
    public TakipYanit takipEt(@PathVariable String kullaniciAdi, Principal principal) {
        return takipServis.takipEt(principal.getName(), kullaniciAdi);
    }

    @DeleteMapping("/kullanicilar/{kullaniciAdi}/takip")
    public TakipYanit takiptenCik(@PathVariable String kullaniciAdi, Principal principal) {
        return takipServis.takiptenCik(principal.getName(), kullaniciAdi);
    }

    @GetMapping("/kullanicilar/{kullaniciAdi}/takipciler")
    public SayfaYanit<KullaniciOzetYanit> takipciler(@PathVariable String kullaniciAdi,
                                                     @RequestParam(required = false) String ara,
                                                     @RequestParam(defaultValue = "0") int sayfa,
                                                     @RequestParam(defaultValue = "20") int boyut,
                                                     Principal principal) {
        return takipServis.takipciler(principal.getName(), kullaniciAdi, ara, sayfa, boyut);
    }

    @GetMapping("/kullanicilar/{kullaniciAdi}/takip-edilenler")
    public SayfaYanit<KullaniciOzetYanit> takipEdilenler(@PathVariable String kullaniciAdi,
                                                         @RequestParam(required = false) String ara,
                                                         @RequestParam(defaultValue = "0") int sayfa,
                                                         @RequestParam(defaultValue = "20") int boyut,
                                                         Principal principal) {
        return takipServis.takipEdilenler(principal.getName(), kullaniciAdi, ara, sayfa, boyut);
    }

    @GetMapping("/takip-istekleri")
    public List<TakipIstegiYanit> bekleyenIstekler(Principal principal) {
        return takipServis.bekleyenIstekler(principal.getName());
    }

    @PostMapping("/takip-istekleri/{id}/onayla")
    public MesajliYanit istekOnayla(@PathVariable Integer id, Principal principal) {
        return takipServis.istekOnayla(principal.getName(), id);
    }

    @DeleteMapping("/takip-istekleri/{id}")
    public MesajliYanit istekReddet(@PathVariable Integer id, Principal principal) {
        return takipServis.istekReddet(principal.getName(), id);
    }
}
