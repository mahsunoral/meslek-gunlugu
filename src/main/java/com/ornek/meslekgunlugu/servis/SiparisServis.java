package com.ornek.meslekgunlugu.servis;

import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Siparis;
import com.ornek.meslekgunlugu.model.SiparisUrun;
import com.ornek.meslekgunlugu.repository.SiparisRepository;
import com.ornek.meslekgunlugu.repository.SiparisUrunRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SiparisServis {

    private final SiparisRepository siparisRepository;
    private final SiparisUrunRepository siparisUrunRepository;
    private final KullaniciServis kullaniciServis;
    private final BigDecimal premiumFiyati;

    public SiparisServis(SiparisRepository siparisRepository,
                         SiparisUrunRepository siparisUrunRepository,
                         KullaniciServis kullaniciServis,
                         @Value("${uygulama.premium.fiyat:100}") BigDecimal premiumFiyati) {
        this.siparisRepository = siparisRepository;
        this.siparisUrunRepository = siparisUrunRepository;
        this.kullaniciServis = kullaniciServis;
        this.premiumFiyati = premiumFiyati;
    }

    public BigDecimal getPremiumFiyati() {
        return premiumFiyati;
    }

    @Transactional
    public Siparis siparisOlustur(String email) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        if (kullanici.isPremium())
            throw new GecersizIstekIstisnasi("Hesabın zaten Premium");

        Siparis siparis = new Siparis();
        siparis.setKullanici(kullanici);
        siparis.setToplamTutar(premiumFiyati);
        siparisRepository.save(siparis);

        SiparisUrun urun = new SiparisUrun();
        urun.setSiparis(siparis);
        urun.setUrunAdi("Meslek Günlüğü Premium");
        urun.setAdet(1);
        urun.setBirimFiyat(premiumFiyati);
        siparisUrunRepository.save(urun);
        return siparis;
    }

    public List<SiparisUrun> siparisUrunleri(Siparis siparis) {
        return siparisUrunRepository.findBySiparis(siparis);
    }

    public Siparis tokenIleGetir(String token) {
        return siparisRepository.findByToken(token);
    }

    public void tokenKaydet(Siparis siparis, String token) {
        siparis.setToken(token);
        siparisRepository.save(siparis);
    }

    public void basarisizYap(Siparis siparis) {
        siparis.setDurum(Siparis.BASARISIZ);
        siparisRepository.save(siparis);
    }

    @Transactional
    public void tamamla(Integer siparisId) {
        Siparis siparis = siparisRepository.findById(siparisId).orElseThrow();
        siparis.setDurum(Siparis.ODENDI);
        siparis.getKullanici().setPremium(true);
    }
}
