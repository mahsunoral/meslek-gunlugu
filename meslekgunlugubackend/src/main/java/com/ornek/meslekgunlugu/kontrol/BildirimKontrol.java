package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;

import com.ornek.meslekgunlugu.dto.BildirimYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.SayiYanit;
import com.ornek.meslekgunlugu.servis.BildirimServis;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bildirimler")
public class BildirimKontrol {

    private final BildirimServis bildirimServis;

    public BildirimKontrol(BildirimServis bildirimServis) {
        this.bildirimServis = bildirimServis;
    }

    @GetMapping
    public SayfaYanit<BildirimYanit> bildirimler(@RequestParam(required = false) String filtre,
                                                 @RequestParam(defaultValue = "0") int sayfa,
                                                 @RequestParam(defaultValue = "20") int boyut,
                                                 Principal principal) {
        return bildirimServis.listele(principal.getName(), filtre, sayfa, boyut);
    }

    @GetMapping("/okunmamis-sayisi")
    public SayiYanit okunmamisSayisi(Principal principal) {
        return bildirimServis.okunmamisSayisi(principal.getName());
    }

    @PutMapping("/okundu")
    public SayiYanit tumunuOkunduYap(Principal principal) {
        return bildirimServis.tumunuOkunduYap(principal.getName());
    }
}
