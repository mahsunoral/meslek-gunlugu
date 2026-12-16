package com.ornek.meslekgunlugu.servis;

import java.util.ArrayList;
import java.util.List;

import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.EtkilesimYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.YorumYanit;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.istisna.YetkisizIslemIstisnasi;
import com.ornek.meslekgunlugu.model.Bildirim;
import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kaydedilen;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Takdir;
import com.ornek.meslekgunlugu.model.YenidenPaylasim;
import com.ornek.meslekgunlugu.model.Yorum;
import com.ornek.meslekgunlugu.repository.BildirimRepository;
import com.ornek.meslekgunlugu.repository.GunlukRepository;
import com.ornek.meslekgunlugu.repository.KaydedilenRepository;
import com.ornek.meslekgunlugu.repository.TakdirRepository;
import com.ornek.meslekgunlugu.repository.YenidenPaylasimRepository;
import com.ornek.meslekgunlugu.repository.YorumRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EtkilesimServis {

    private final TakdirRepository takdirRepository;
    private final YenidenPaylasimRepository yenidenPaylasimRepository;
    private final KaydedilenRepository kaydedilenRepository;
    private final GunlukRepository gunlukRepository;
    private final YorumRepository yorumRepository;
    private final BildirimRepository bildirimRepository;
    private final KullaniciServis kullaniciServis;
    private final GunlukServis gunlukServis;
    private final BildirimServis bildirimServis;
    private final Donusturucu donusturucu;

    public EtkilesimServis(TakdirRepository takdirRepository,
                           YenidenPaylasimRepository yenidenPaylasimRepository,
                           KaydedilenRepository kaydedilenRepository,
                           GunlukRepository gunlukRepository,
                           YorumRepository yorumRepository,
                           BildirimRepository bildirimRepository,
                           KullaniciServis kullaniciServis,
                           GunlukServis gunlukServis,
                           BildirimServis bildirimServis,
                           Donusturucu donusturucu) {
        this.takdirRepository = takdirRepository;
        this.yenidenPaylasimRepository = yenidenPaylasimRepository;
        this.kaydedilenRepository = kaydedilenRepository;
        this.gunlukRepository = gunlukRepository;
        this.yorumRepository = yorumRepository;
        this.bildirimRepository = bildirimRepository;
        this.kullaniciServis = kullaniciServis;
        this.gunlukServis = gunlukServis;
        this.bildirimServis = bildirimServis;
        this.donusturucu = donusturucu;
    }

    @Transactional
    public EtkilesimYanit takdirEt(String email, Integer gunlukId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        if (!takdirRepository.existsByGunlukAndKullanici(gunluk, ben)) {
            Takdir takdir = new Takdir();
            takdir.setGunluk(gunluk);
            takdir.setKullanici(ben);
            takdirRepository.save(takdir);

            takdirSayisiniGuncelle(gunluk);
            bildirimServis.etkilesimBildirimiOlustur(gunluk.getYazar(), ben, Bildirim.TUR_TAKDIR, gunluk, null);
        }
        return donusturucu.etkilesimYanit(gunluk, ben);
    }

    @Transactional
    public EtkilesimYanit takdirGeriAl(String email, Integer gunlukId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        Takdir takdir = takdirRepository.findByGunlukAndKullanici(gunluk, ben);
        if (takdir != null) {
            takdirRepository.delete(takdir);

            takdirSayisiniGuncelle(gunluk);
            bildirimServis.etkilesimBildirimiSil(gunluk.getYazar(), ben, Bildirim.TUR_TAKDIR, gunluk);
        }
        return donusturucu.etkilesimYanit(gunluk, ben);
    }

    @Transactional
    public EtkilesimYanit yenidenPaylas(String email, Integer gunlukId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        if (!yenidenPaylasimRepository.existsByGunlukAndKullanici(gunluk, ben)) {
            YenidenPaylasim paylasim = new YenidenPaylasim();
            paylasim.setGunluk(gunluk);
            paylasim.setKullanici(ben);
            yenidenPaylasimRepository.save(paylasim);

            yenidenPaylasimSayisiniGuncelle(gunluk);
            bildirimServis.etkilesimBildirimiOlustur(
                    gunluk.getYazar(), ben, Bildirim.TUR_YENIDEN_PAYLASIM, gunluk, null);
        }
        return donusturucu.etkilesimYanit(gunluk, ben);
    }

    @Transactional
    public EtkilesimYanit yenidenPaylasimGeriAl(String email, Integer gunlukId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        YenidenPaylasim paylasim = yenidenPaylasimRepository.findByGunlukAndKullanici(gunluk, ben);
        if (paylasim != null) {
            yenidenPaylasimRepository.delete(paylasim);

            yenidenPaylasimSayisiniGuncelle(gunluk);
            bildirimServis.etkilesimBildirimiSil(gunluk.getYazar(), ben, Bildirim.TUR_YENIDEN_PAYLASIM, gunluk);
        }
        return donusturucu.etkilesimYanit(gunluk, ben);
    }

    @Transactional
    public EtkilesimYanit kaydet(String email, Integer gunlukId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        if (!kaydedilenRepository.existsByGunlukAndKullanici(gunluk, ben)) {
            Kaydedilen kayit = new Kaydedilen();
            kayit.setGunluk(gunluk);
            kayit.setKullanici(ben);
            kaydedilenRepository.save(kayit);
        }
        return donusturucu.etkilesimYanit(gunluk, ben);
    }

    @Transactional
    public EtkilesimYanit kayitKaldir(String email, Integer gunlukId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        Kaydedilen kayit = kaydedilenRepository.findByGunlukAndKullanici(gunluk, ben);
        if (kayit != null) {
            kaydedilenRepository.delete(kayit);
        }
        return donusturucu.etkilesimYanit(gunluk, ben);
    }

    private void takdirSayisiniGuncelle(Gunluk gunluk) {
        gunluk.setTakdirSayisi((int) takdirRepository.countByGunluk(gunluk));
        gunlukRepository.save(gunluk);
    }

    private void yenidenPaylasimSayisiniGuncelle(Gunluk gunluk) {
        gunluk.setYenidenPaylasimSayisi((int) yenidenPaylasimRepository.countByGunluk(gunluk));
        gunlukRepository.save(gunluk);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<YorumYanit> yorumlar(String email, Integer gunlukId, int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.izleyenGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        Page<Yorum> sonuc = yorumRepository.findByGunlukOrderByOlusturmaZamaniAsc(
                gunluk, SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<YorumYanit> icerik = new ArrayList<>();
        for (Yorum yorum : sonuc.getContent()) {
            icerik.add(donusturucu.yorumYanit(yorum, ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional
    public YorumYanit yorumYaz(String email, Integer gunlukId, String icerik) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = gunlukServis.yayindakiGunlukGetir(ben, gunlukId);

        Yorum yorum = new Yorum();
        yorum.setGunluk(gunluk);
        yorum.setYazar(ben);
        yorum.setIcerik(icerik.trim());
        yorum = yorumRepository.save(yorum);

        yorumSayisiniGuncelle(gunluk);

        bildirimServis.etkilesimBildirimiOlustur(gunluk.getYazar(), ben, Bildirim.TUR_YORUM, gunluk, yorum);

        return donusturucu.yorumYanit(yorum, ben);
    }

    @Transactional
    public EtkilesimYanit yorumSil(String email, Integer yorumId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);

        Yorum yorum = yorumRepository.findById(yorumId).orElse(null);
        if (yorum == null)
            throw new KayitBulunamadiIstisnasi("Yorum bulunamadı");
        Gunluk gunluk = yorum.getGunluk();

        boolean yorumSahibi = yorum.getYazar().getId().equals(ben.getId());
        boolean gunlukSahibi = gunluk.getYazar().getId().equals(ben.getId());
        if (!yorumSahibi && !gunlukSahibi)
            throw new YetkisizIslemIstisnasi("Bu yorumu silemezsiniz");

        bildirimRepository.deleteByYorum(yorum);
        yorumRepository.delete(yorum);

        yorumSayisiniGuncelle(gunluk);
        return donusturucu.etkilesimYanit(gunluk, ben);
    }

    private void yorumSayisiniGuncelle(Gunluk gunluk) {
        gunluk.setYorumSayisi((int) yorumRepository.countByGunluk(gunluk));
        gunlukRepository.save(gunluk);
    }
}
