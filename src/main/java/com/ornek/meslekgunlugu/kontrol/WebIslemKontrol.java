package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.validation.Valid;

import com.ornek.meslekgunlugu.dto.EtkilesimYanit;
import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.MesajIstek;
import com.ornek.meslekgunlugu.dto.MesajYanit;
import com.ornek.meslekgunlugu.dto.YapayZekaIstek;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.servis.BildirimServis;
import com.ornek.meslekgunlugu.servis.EtkilesimServis;
import com.ornek.meslekgunlugu.servis.GunlukServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import com.ornek.meslekgunlugu.servis.MesajServis;
import com.ornek.meslekgunlugu.servis.YapayZekaServis;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/islem")
public class WebIslemKontrol {

    private final EtkilesimServis etkilesimServis;
    private final MesajServis mesajServis;
    private final BildirimServis bildirimServis;
    private final GunlukServis gunlukServis;
    private final KullaniciServis kullaniciServis;
    private final YapayZekaServis yapayZekaServis;

    public WebIslemKontrol(EtkilesimServis etkilesimServis, MesajServis mesajServis, BildirimServis bildirimServis,
                           GunlukServis gunlukServis, KullaniciServis kullaniciServis,
                           YapayZekaServis yapayZekaServis) {
        this.etkilesimServis = etkilesimServis;
        this.mesajServis = mesajServis;
        this.bildirimServis = bildirimServis;
        this.gunlukServis = gunlukServis;
        this.kullaniciServis = kullaniciServis;
        this.yapayZekaServis = yapayZekaServis;
    }

    @PostMapping("/gunluk/{id}/duzenle")
    public Map<String, Object> duzenle(@PathVariable Integer id, @RequestBody Map<String, String> govde,
                                       Principal principal) {
        GunlukYanit gunluk = gunlukServis.duzenle(principal.getName(), id, govde.get("icerik"), null, false);
        Map<String, Object> yanit = new LinkedHashMap<>();
        yanit.put("icerik", gunluk.getIcerik());
        yanit.put("duzenlendi", gunluk.isDuzenlendi());
        return yanit;
    }

    @PostMapping("/yapay-zeka")
    public Map<String, Object> yapayZeka(@RequestBody YapayZekaIstek istek, Principal principal) {
        Kullanici ben = kullaniciServis.emailIleGetir(principal.getName());
        Map<String, Object> yanit = new LinkedHashMap<>();
        yanit.put("yanit", yapayZekaServis.yanitla(ben, istek));
        yanit.put("etkin", yapayZekaServis.etkinMi());
        return yanit;
    }

    @PostMapping("/gunluk/{id}/takdir")
    public EtkilesimYanit takdirEt(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.takdirEt(principal.getName(), id);
    }

    @DeleteMapping("/gunluk/{id}/takdir")
    public EtkilesimYanit takdirGeriAl(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.takdirGeriAl(principal.getName(), id);
    }

    @PostMapping("/gunluk/{id}/yeniden-paylasim")
    public EtkilesimYanit yenidenPaylas(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.yenidenPaylas(principal.getName(), id);
    }

    @DeleteMapping("/gunluk/{id}/yeniden-paylasim")
    public EtkilesimYanit yenidenPaylasimGeriAl(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.yenidenPaylasimGeriAl(principal.getName(), id);
    }

    @PostMapping("/gunluk/{id}/kayit")
    public EtkilesimYanit kaydet(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.kaydet(principal.getName(), id);
    }

    @DeleteMapping("/gunluk/{id}/kayit")
    public EtkilesimYanit kayitKaldir(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.kayitKaldir(principal.getName(), id);
    }

    @PostMapping("/mesajlar/{kullaniciAdi}")
    @ResponseStatus(HttpStatus.CREATED)
    public MesajYanit mesajGonder(@PathVariable String kullaniciAdi, @Valid @RequestBody MesajIstek istek,
                                  Principal principal) {
        return mesajServis.gonder(principal.getName(), kullaniciAdi, istek.getIcerik());
    }

    @PostMapping("/mesajlar/{kullaniciAdi}/okundu")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void okundu(@PathVariable String kullaniciAdi, Principal principal) {
        mesajServis.mesajlar(principal.getName(), kullaniciAdi, 0, 1);
    }

    @GetMapping("/sayilar")
    public Map<String, Long> sayilar(Principal principal) {
        return Map.of(
                "bildirim", bildirimServis.okunmamisSayisi(principal.getName()).getSayi(),
                "mesaj", mesajServis.okunmamisSayisi(principal.getName()).getSayi());
    }
}
