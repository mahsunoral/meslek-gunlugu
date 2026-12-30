package com.ornek.meslekgunlugu.kontrol;

import java.security.Principal;
import java.util.List;

import com.ornek.meslekgunlugu.dto.MesajIstek;
import com.ornek.meslekgunlugu.dto.MesajSoketIstek;
import com.ornek.meslekgunlugu.dto.MesajYanit;
import com.ornek.meslekgunlugu.dto.MesajliYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.SayiYanit;
import com.ornek.meslekgunlugu.dto.SohbetYanit;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.istisna.YetkisizIslemIstisnasi;
import com.ornek.meslekgunlugu.servis.MesajServis;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sohbetler")
public class MesajKontrol {

    private static final Logger log = LoggerFactory.getLogger(MesajKontrol.class);

    private final MesajServis mesajServis;

    public MesajKontrol(MesajServis mesajServis) {
        this.mesajServis = mesajServis;
    }

    @GetMapping
    public List<SohbetYanit> sohbetler(@RequestParam(required = false) String ara, Principal principal) {
        return mesajServis.sohbetler(principal.getName(), ara);
    }

    @GetMapping("/okunmamis-sayisi")
    public SayiYanit okunmamisSayisi(Principal principal) {
        return mesajServis.okunmamisSayisi(principal.getName());
    }

    @GetMapping("/{kullaniciAdi}/cevrimici")
    public boolean cevrimici(@PathVariable String kullaniciAdi) {
        return mesajServis.cevrimiciMi(kullaniciAdi);
    }

    @GetMapping("/{kullaniciAdi}/mesajlar")
    public SayfaYanit<MesajYanit> mesajlar(@PathVariable String kullaniciAdi,
                                           @RequestParam(defaultValue = "0") int sayfa,
                                           @RequestParam(defaultValue = "30") int boyut,
                                           Principal principal) {
        return mesajServis.mesajlar(principal.getName(), kullaniciAdi, sayfa, boyut);
    }

    @PostMapping("/{kullaniciAdi}/mesajlar")
    @ResponseStatus(HttpStatus.CREATED)
    public MesajYanit mesajGonder(@PathVariable String kullaniciAdi, @Valid @RequestBody MesajIstek istek,
                                  Principal principal) {
        return mesajServis.gonder(principal.getName(), kullaniciAdi, istek.getIcerik());
    }

    @MessageMapping("/mesaj.gonder")
    public void soketMesajGonder(@Payload MesajSoketIstek istek, Principal principal) {
        mesajServis.gonder(principal.getName(), istek.getAlici(), istek.getIcerik());
    }

    @MessageExceptionHandler({GecersizIstekIstisnasi.class, KayitBulunamadiIstisnasi.class, YetkisizIslemIstisnasi.class})
    @SendToUser("/queue/hatalar")
    public MesajliYanit isKuraliHatasi(RuntimeException istisna) {
        return new MesajliYanit(istisna.getMessage());
    }

    @MessageExceptionHandler
    @SendToUser("/queue/hatalar")
    public MesajliYanit beklenmeyenHata(Exception istisna) {
        log.error("WebSocket mesaji islenemedi", istisna);
        return new MesajliYanit("Mesaj gönderilemedi");
    }
}
