package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;

import com.ornek.meslekgunlugu.dto.EtkilesimYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.YorumIstek;
import com.ornek.meslekgunlugu.dto.YorumYanit;
import com.ornek.meslekgunlugu.servis.EtkilesimServis;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EtkilesimKontrol {

    private final EtkilesimServis etkilesimServis;

    public EtkilesimKontrol(EtkilesimServis etkilesimServis) {
        this.etkilesimServis = etkilesimServis;
    }

    @PostMapping("/gunlukler/{id}/takdir")
    public EtkilesimYanit takdirEt(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.takdirEt(principal.getName(), id);
    }

    @DeleteMapping("/gunlukler/{id}/takdir")
    public EtkilesimYanit takdirGeriAl(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.takdirGeriAl(principal.getName(), id);
    }

    @PostMapping("/gunlukler/{id}/yeniden-paylasim")
    public EtkilesimYanit yenidenPaylas(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.yenidenPaylas(principal.getName(), id);
    }

    @DeleteMapping("/gunlukler/{id}/yeniden-paylasim")
    public EtkilesimYanit yenidenPaylasimGeriAl(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.yenidenPaylasimGeriAl(principal.getName(), id);
    }

    @PostMapping("/gunlukler/{id}/kayit")
    public EtkilesimYanit kaydet(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.kaydet(principal.getName(), id);
    }

    @DeleteMapping("/gunlukler/{id}/kayit")
    public EtkilesimYanit kayitKaldir(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.kayitKaldir(principal.getName(), id);
    }

    @GetMapping("/gunlukler/{gunlukId}/yorumlar")
    public SayfaYanit<YorumYanit> yorumlar(@PathVariable Integer gunlukId,
                                           @RequestParam(defaultValue = "0") int sayfa,
                                           @RequestParam(defaultValue = "20") int boyut,
                                           Principal principal) {
        return etkilesimServis.yorumlar(principal == null ? null : principal.getName(), gunlukId, sayfa, boyut);
    }

    @PostMapping("/gunlukler/{gunlukId}/yorumlar")
    @ResponseStatus(HttpStatus.CREATED)
    public YorumYanit yorumYaz(@PathVariable Integer gunlukId, @Valid @RequestBody YorumIstek istek,
                               Principal principal) {
        return etkilesimServis.yorumYaz(principal.getName(), gunlukId, istek.getIcerik());
    }

    @DeleteMapping("/yorumlar/{id}")
    public EtkilesimYanit yorumSil(@PathVariable Integer id, Principal principal) {
        return etkilesimServis.yorumSil(principal.getName(), id);
    }
}
