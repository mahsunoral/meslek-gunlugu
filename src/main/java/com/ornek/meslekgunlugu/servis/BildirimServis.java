package com.ornek.meslekgunlugu.servis;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ornek.meslekgunlugu.dto.BildirimYanit;
import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.SayiYanit;
import com.ornek.meslekgunlugu.model.Bildirim;
import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.KullaniciAyar;
import com.ornek.meslekgunlugu.model.Yorum;
import com.ornek.meslekgunlugu.repository.BildirimRepository;
import com.ornek.meslekgunlugu.repository.KullaniciAyarRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BildirimServis {

    public static final String SOKET_ADRESI = "/queue/bildirimler";

    private final BildirimRepository bildirimRepository;
    private final KullaniciAyarRepository kullaniciAyarRepository;
    private final KullaniciServis kullaniciServis;
    private final Donusturucu donusturucu;
    private final SimpMessagingTemplate anlikIletici;

    public BildirimServis(BildirimRepository bildirimRepository,
                          KullaniciAyarRepository kullaniciAyarRepository,
                          KullaniciServis kullaniciServis,
                          Donusturucu donusturucu,
                          SimpMessagingTemplate anlikIletici) {
        this.bildirimRepository = bildirimRepository;
        this.kullaniciAyarRepository = kullaniciAyarRepository;
        this.kullaniciServis = kullaniciServis;
        this.donusturucu = donusturucu;
        this.anlikIletici = anlikIletici;
    }

    @Transactional
    public void takipBildirimiOlustur(Kullanici alici, Kullanici tetikleyen, String tur) {
        Bildirim bildirim = new Bildirim();
        bildirim.setAlici(alici);
        bildirim.setTetikleyen(tetikleyen);
        bildirim.setTur(tur);
        bildirimRepository.save(bildirim);
        anlikIlet(bildirim);
    }

    @Transactional
    public void takipBildirimleriniSil(Kullanici alici, Kullanici tetikleyen) {
        List<Bildirim> bildirimler = bildirimRepository.findByAliciAndTetikleyenAndTurIn(
                alici, tetikleyen, List.of(Bildirim.TUR_TAKIP, Bildirim.TUR_TAKIP_ISTEGI));
        bildirimRepository.deleteAll(bildirimler);
    }

    @Transactional
    public void takipIsteginiOnayaCevir(Kullanici alici, Kullanici tetikleyen) {
        List<Bildirim> bildirimler = bildirimRepository.findByAliciAndTetikleyenAndTurIn(
                alici, tetikleyen, List.of(Bildirim.TUR_TAKIP_ISTEGI));
        for (Bildirim bildirim : bildirimler) {
            bildirim.setTur(Bildirim.TUR_TAKIP);
            bildirim.setOlusturmaZamani(LocalDateTime.now());
        }
        bildirimRepository.saveAll(bildirimler);
    }

    @Transactional
    public void etkilesimBildirimiOlustur(Kullanici alici, Kullanici tetikleyen, String tur,
                                          Gunluk gunluk, Yorum yorum) {
        if (alici.getId().equals(tetikleyen.getId())) {
            return;
        }

        if (!tercihAcik(alici, tur)) {
            return;
        }

        if (!Bildirim.TUR_YORUM.equals(tur)) {
            List<Bildirim> mevcut =
                    bildirimRepository.findByAliciAndTetikleyenAndTurAndGunluk(alici, tetikleyen, tur, gunluk);
            if (!mevcut.isEmpty()) {
                return;
            }
        }

        Bildirim bildirim = new Bildirim();
        bildirim.setAlici(alici);
        bildirim.setTetikleyen(tetikleyen);
        bildirim.setTur(tur);
        bildirim.setGunluk(gunluk);
        bildirim.setYorum(yorum);
        bildirimRepository.save(bildirim);
        anlikIlet(bildirim);
    }

    @Transactional
    public void etkilesimBildirimiSil(Kullanici alici, Kullanici tetikleyen, String tur, Gunluk gunluk) {
        List<Bildirim> bildirimler =
                bildirimRepository.findByAliciAndTetikleyenAndTurAndGunluk(alici, tetikleyen, tur, gunluk);
        bildirimRepository.deleteAll(bildirimler);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<BildirimYanit> listele(String email, String filtre, int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);

        String tur = null;
        if ("yorumlar".equals(filtre))
            tur = Bildirim.TUR_YORUM;
        else if ("takdirler".equals(filtre))
            tur = Bildirim.TUR_TAKDIR;

        Pageable istek = SayfaYanit.sayfaIstegi(sayfa, boyut);
        Page<Bildirim> sonuc;
        if (tur == null)
            sonuc = bildirimRepository.findByAliciOrderByOlusturmaZamaniDesc(ben, istek);
        else
            sonuc = bildirimRepository.findByAliciAndTurOrderByOlusturmaZamaniDesc(ben, tur, istek);

        List<BildirimYanit> icerik = new ArrayList<>();
        for (Bildirim bildirim : sonuc.getContent()) {
            icerik.add(donusturucu.bildirimYanit(bildirim));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayiYanit okunmamisSayisi(String email) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        return new SayiYanit(bildirimRepository.countByAliciAndOkunduFalse(ben));
    }

    @Transactional
    public SayiYanit tumunuOkunduYap(String email) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        return new SayiYanit(bildirimRepository.tumunuOkunduYap(ben));
    }

    private boolean tercihAcik(Kullanici alici, String tur) {
        KullaniciAyar ayar = kullaniciAyarRepository.findByKullanici(alici);
        if (ayar == null) {
            return true;
        }
        if (Bildirim.TUR_YORUM.equals(tur)) {
            return ayar.isYorumBildirimi();
        }
        if (Bildirim.TUR_TAKDIR.equals(tur)) {
            return ayar.isTakdirBildirimi();
        }
        return true;
    }

    private void anlikIlet(Bildirim bildirim) {
        anlikIletici.convertAndSendToUser(
                bildirim.getAlici().getEmail(), SOKET_ADRESI, donusturucu.bildirimYanit(bildirim));
    }
}
