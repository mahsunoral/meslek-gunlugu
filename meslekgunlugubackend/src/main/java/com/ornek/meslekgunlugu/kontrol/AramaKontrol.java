package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;
import java.util.List;

import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.KullaniciOzetYanit;
import com.ornek.meslekgunlugu.dto.MeslekYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.TrendListesiYanit;
import com.ornek.meslekgunlugu.servis.AramaServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.MeslekServis;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AramaKontrol {

    private final AramaServis aramaServis;
    private final KullaniciServis kullaniciServis;
    private final MeslekServis meslekServis;

    public AramaKontrol(AramaServis aramaServis, KullaniciServis kullaniciServis, MeslekServis meslekServis) {
        this.aramaServis = aramaServis;
        this.kullaniciServis = kullaniciServis;
        this.meslekServis = meslekServis;
    }

    @GetMapping("/arama/trendler")
    public TrendListesiYanit trendler() {
        return aramaServis.trendler();
    }

    @GetMapping("/arama/onerilen-hesaplar")
    public List<KullaniciOzetYanit> onerilenHesaplar(@RequestParam(defaultValue = "3") int adet, Principal principal) {
        return kullaniciServis.onerilenHesaplar(principal.getName(), Math.max(1, Math.min(adet, 20)));
    }

    @GetMapping("/arama/gunlukler")
    public SayfaYanit<GunlukYanit> gunlukAra(@RequestParam(required = false) String q,
                                             @RequestParam(required = false) Integer meslekId,
                                             @RequestParam(required = false) String siralama,
                                             @RequestParam(defaultValue = "0") int sayfa,
                                             @RequestParam(defaultValue = "20") int boyut,
                                             Principal principal) {
        return aramaServis.gunlukAra(principal == null ? null : principal.getName(), q, meslekId, siralama, sayfa, boyut);
    }

    @GetMapping("/arama/kullanicilar")
    public SayfaYanit<KullaniciOzetYanit> kullaniciAra(@RequestParam(required = false) String q,
                                                       @RequestParam(required = false) Integer meslekId,
                                                       @RequestParam(defaultValue = "0") int sayfa,
                                                       @RequestParam(defaultValue = "20") int boyut,
                                                       Principal principal) {
        return aramaServis.kullaniciAra(principal == null ? null : principal.getName(), q, meslekId, sayfa, boyut);
    }

    @GetMapping("/meslekler")
    public List<MeslekYanit> meslekler(@RequestParam(required = false) String ara) {
        return meslekServis.meslekleriAra(ara);
    }
}
