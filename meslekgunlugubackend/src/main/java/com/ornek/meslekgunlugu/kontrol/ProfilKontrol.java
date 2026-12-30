package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;

import com.ornek.meslekgunlugu.dto.AyarYanit;
import com.ornek.meslekgunlugu.dto.BildirimAyarIstek;
import com.ornek.meslekgunlugu.dto.DilIstek;
import com.ornek.meslekgunlugu.dto.GizlilikIstek;
import com.ornek.meslekgunlugu.dto.KullaniciAdiDegistirIstek;
import com.ornek.meslekgunlugu.dto.MesajliYanit;
import com.ornek.meslekgunlugu.dto.MeslekSecIstek;
import com.ornek.meslekgunlugu.dto.ProfilDuzenleIstek;
import com.ornek.meslekgunlugu.dto.ProfilYanit;
import com.ornek.meslekgunlugu.dto.SifreDegistirIstek;
import com.ornek.meslekgunlugu.servis.ProfilServis;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class ProfilKontrol {

    private final ProfilServis profilServis;

    public ProfilKontrol(ProfilServis profilServis) {
        this.profilServis = profilServis;
    }

    @GetMapping("/profil")
    public ProfilYanit profilim(Principal principal) {
        return profilServis.profilim(principal.getName());
    }

    @PutMapping("/profil")
    public ProfilYanit duzenle(@Valid @RequestBody ProfilDuzenleIstek istek, Principal principal) {
        return profilServis.duzenle(principal.getName(), istek);
    }

    @PutMapping("/profil/meslek")
    public ProfilYanit meslekSec(@Valid @RequestBody MeslekSecIstek istek, Principal principal) {
        return profilServis.meslekSec(principal.getName(), istek.getMeslekId());
    }

    @PostMapping(value = "/profil/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProfilYanit profilFotoYukle(@RequestParam("dosya") MultipartFile dosya, Principal principal) {
        return profilServis.profilFotoYukle(principal.getName(), dosya);
    }

    @PostMapping(value = "/profil/kapak", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProfilYanit kapakFotoYukle(@RequestParam("dosya") MultipartFile dosya, Principal principal) {
        return profilServis.kapakFotoYukle(principal.getName(), dosya);
    }

    @GetMapping("/ayarlar")
    public AyarYanit ayarlar(Principal principal) {
        return profilServis.getir(principal.getName());
    }

    @PutMapping("/ayarlar/gizlilik")
    public AyarYanit gizlilik(@Valid @RequestBody GizlilikIstek istek, Principal principal) {
        return profilServis.gizlilikGuncelle(principal.getName(), istek.getGizliProfil());
    }

    @PutMapping("/ayarlar/kullanici-adi")
    public AyarYanit kullaniciAdi(@Valid @RequestBody KullaniciAdiDegistirIstek istek, Principal principal) {
        return profilServis.kullaniciAdiDegistir(principal.getName(), istek.getYeniKullaniciAdi());
    }

    @PutMapping("/ayarlar/sifre")
    public MesajliYanit sifre(@Valid @RequestBody SifreDegistirIstek istek, Principal principal) {
        return profilServis.sifreDegistir(principal.getName(), istek.getMevcutSifre(), istek.getYeniSifre());
    }

    @PutMapping("/ayarlar/bildirimler")
    public AyarYanit bildirimler(@RequestBody BildirimAyarIstek istek, Principal principal) {
        return profilServis.bildirimAyarGuncelle(principal.getName(), istek);
    }

    @PutMapping("/ayarlar/dil")
    public AyarYanit dil(@Valid @RequestBody DilIstek istek, Principal principal) {
        return profilServis.dilGuncelle(principal.getName(), istek.getDil());
    }
}
