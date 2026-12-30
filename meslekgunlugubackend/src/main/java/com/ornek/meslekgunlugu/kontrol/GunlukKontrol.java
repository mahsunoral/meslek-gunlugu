package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;
import java.util.List;

import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.MesajliYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.servis.GunlukServis;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class GunlukKontrol {

    private final GunlukServis gunlukServis;

    public GunlukKontrol(GunlukServis gunlukServis) {
        this.gunlukServis = gunlukServis;
    }

    @GetMapping("/gunlukler/akis")
    public SayfaYanit<GunlukYanit> akis(@RequestParam(defaultValue = "0") int sayfa,
                                        @RequestParam(defaultValue = "20") int boyut,
                                        Principal principal) {
        return gunlukServis.akis(principal.getName(), sayfa, boyut);
    }

    @GetMapping("/gunlukler/takip-akisi")
    public SayfaYanit<GunlukYanit> takipAkisi(@RequestParam(defaultValue = "0") int sayfa,
                                              @RequestParam(defaultValue = "20") int boyut,
                                              Principal principal) {
        return gunlukServis.takipAkisi(principal.getName(), sayfa, boyut);
    }

    @PostMapping(value = "/gunlukler", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public GunlukYanit paylas(@RequestParam(required = false) String icerik,
                              @RequestParam(required = false) List<MultipartFile> foto,
                              Principal principal) {
        return gunlukServis.paylas(principal.getName(), icerik, foto);
    }

    @GetMapping("/gunlukler/{id}")
    public GunlukYanit detay(@PathVariable Integer id, Principal principal) {
        return gunlukServis.detay(principal == null ? null : principal.getName(), id);
    }

    @PutMapping(value = "/gunlukler/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public GunlukYanit duzenle(@PathVariable Integer id,
                               @RequestParam(required = false) String icerik,
                               @RequestParam(required = false) List<MultipartFile> foto,
                               @RequestParam(defaultValue = "false") boolean fotoKaldir,
                               Principal principal) {
        return gunlukServis.duzenle(principal.getName(), id, icerik, foto, fotoKaldir);
    }

    @DeleteMapping("/gunlukler/{id}")
    public MesajliYanit sil(@PathVariable Integer id, Principal principal) {
        gunlukServis.sil(principal.getName(), id);
        return new MesajliYanit("Günlük silindi");
    }

    @GetMapping("/taslaklar")
    public List<GunlukYanit> taslaklarim(Principal principal) {
        return gunlukServis.taslaklarim(principal.getName());
    }

    @PostMapping(value = "/taslaklar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public GunlukYanit taslakKaydet(@RequestParam(required = false) String icerik,
                                    @RequestParam(required = false) List<MultipartFile> foto,
                                    Principal principal) {
        return gunlukServis.taslakKaydet(principal.getName(), icerik, foto);
    }

    @PutMapping(value = "/taslaklar/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public GunlukYanit taslakGuncelle(@PathVariable Integer id,
                                      @RequestParam(required = false) String icerik,
                                      @RequestParam(required = false) List<MultipartFile> foto,
                                      @RequestParam(defaultValue = "false") boolean fotoKaldir,
                                      Principal principal) {
        return gunlukServis.taslakGuncelle(principal.getName(), id, icerik, foto, fotoKaldir);
    }

    @DeleteMapping("/taslaklar/{id}")
    public MesajliYanit taslakSil(@PathVariable Integer id, Principal principal) {
        gunlukServis.taslakSil(principal.getName(), id);
        return new MesajliYanit("Taslak silindi");
    }

    @PostMapping("/taslaklar/{id}/yayinla")
    public GunlukYanit yayinla(@PathVariable Integer id, Principal principal) {
        return gunlukServis.yayinla(principal.getName(), id);
    }

    @GetMapping("/takdirler")
    public SayfaYanit<GunlukYanit> takdirler(@RequestParam(defaultValue = "0") int sayfa,
                                             @RequestParam(defaultValue = "20") int boyut,
                                             Principal principal) {
        return gunlukServis.takdirEttiklerim(principal.getName(), sayfa, boyut);
    }

    @GetMapping("/kaydedilenler")
    public SayfaYanit<GunlukYanit> kaydedilenler(@RequestParam(defaultValue = "0") int sayfa,
                                                 @RequestParam(defaultValue = "20") int boyut,
                                                 Principal principal) {
        return gunlukServis.kaydedilenler(principal.getName(), sayfa, boyut);
    }
}
