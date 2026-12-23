package com.ornek.meslekgunlugu.kontrol;

import com.ornek.meslekgunlugu.dto.GirisIstek;
import com.ornek.meslekgunlugu.dto.GirisYanit;
import com.ornek.meslekgunlugu.dto.KayitIstek;
import com.ornek.meslekgunlugu.dto.MesajliYanit;
import com.ornek.meslekgunlugu.dto.SifreSifirlamaKodIstek;
import com.ornek.meslekgunlugu.dto.SifreSifirlamaOnayIstek;
import com.ornek.meslekgunlugu.servis.KimlikServis;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kimlik")
public class KimlikKontrol {

    private final KimlikServis kimlikServis;

    public KimlikKontrol(KimlikServis kimlikServis) {
        this.kimlikServis = kimlikServis;
    }

    @PostMapping("/kayit")
    @ResponseStatus(HttpStatus.CREATED)
    public GirisYanit kayit(@Valid @RequestBody KayitIstek istek) {
        return kimlikServis.kayit(istek);
    }

    @PostMapping("/giris")
    public GirisYanit giris(@Valid @RequestBody GirisIstek istek) {
        return kimlikServis.giris(istek);
    }

    @PostMapping("/sifre-sifirlama/kod")
    public MesajliYanit sifreSifirlamaKodu(@Valid @RequestBody SifreSifirlamaKodIstek istek) {
        kimlikServis.kodGonder(istek.getEmail(), null);
        return new MesajliYanit("Bu e-posta adresi kayıtlıysa doğrulama kodu gönderildi");
    }

    @PostMapping("/sifre-sifirlama/onay")
    public MesajliYanit sifreSifirlamaOnay(@Valid @RequestBody SifreSifirlamaOnayIstek istek) {
        kimlikServis.onayla(istek);
        return new MesajliYanit("Şifreniz güncellendi; yeni şifrenizle giriş yapabilirsiniz");
    }
}
