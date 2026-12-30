package com.ornek.meslekgunlugu.kontrol;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Map;

import com.ornek.meslekgunlugu.dto.OdemeIstek;
import com.ornek.meslekgunlugu.model.Siparis;
import com.ornek.meslekgunlugu.servis.OdemeServis;
import com.ornek.meslekgunlugu.servis.SiparisServis;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/premium")
public class PremiumKontrol {

    private final OdemeServis odemeServis;
    private final SiparisServis siparisServis;

    public PremiumKontrol(OdemeServis odemeServis, SiparisServis siparisServis) {
        this.odemeServis = odemeServis;
        this.siparisServis = siparisServis;
    }

    @GetMapping
    public Map<String, BigDecimal> fiyat() {
        return Map.of("fiyat", siparisServis.getPremiumFiyati());
    }

    @PostMapping
    public Map<String, String> odeme(@Valid @RequestBody OdemeIstek bilgiler, Principal principal,
                                     HttpServletRequest istek) {
        String donusAdresi = ServletUriComponentsBuilder.fromContextPath(istek).path("/odeme/sonuc").toUriString();
        Siparis siparis = siparisServis.siparisOlustur(principal.getName());
        return Map.of("odemeFormu",
                odemeServis.odemeFormuOlustur(siparis, bilgiler, donusAdresi, istek.getRemoteAddr()));
    }
}
