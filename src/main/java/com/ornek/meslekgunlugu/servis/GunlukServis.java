package com.ornek.meslekgunlugu.servis;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.GunlukYanit;
import com.ornek.meslekgunlugu.dto.ProfilYorumYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.istisna.YetkisizIslemIstisnasi;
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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GunlukServis {

    public static int karakterSiniri(boolean premium) {
        return premium ? 10000 : 5000;
    }

    public static int fotoSiniri(boolean premium) {
        return premium ? 4 : 1;
    }

    private final GunlukRepository gunlukRepository;
    private final YorumRepository yorumRepository;
    private final TakdirRepository takdirRepository;
    private final YenidenPaylasimRepository yenidenPaylasimRepository;
    private final KaydedilenRepository kaydedilenRepository;
    private final BildirimRepository bildirimRepository;
    private final KullaniciServis kullaniciServis;
    private final DosyaServis dosyaServis;
    private final Donusturucu donusturucu;

    public GunlukServis(GunlukRepository gunlukRepository,
                        YorumRepository yorumRepository,
                        TakdirRepository takdirRepository,
                        YenidenPaylasimRepository yenidenPaylasimRepository,
                        KaydedilenRepository kaydedilenRepository,
                        BildirimRepository bildirimRepository,
                        KullaniciServis kullaniciServis,
                        DosyaServis dosyaServis,
                        Donusturucu donusturucu) {
        this.gunlukRepository = gunlukRepository;
        this.yorumRepository = yorumRepository;
        this.takdirRepository = takdirRepository;
        this.yenidenPaylasimRepository = yenidenPaylasimRepository;
        this.kaydedilenRepository = kaydedilenRepository;
        this.bildirimRepository = bildirimRepository;
        this.kullaniciServis = kullaniciServis;
        this.dosyaServis = dosyaServis;
        this.donusturucu = donusturucu;
    }

    @Transactional(readOnly = true)
    public SayfaYanit<GunlukYanit> akis(String email, int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Pageable istek = SayfaYanit.sayfaIstegi(sayfa, boyut);

        Page<Gunluk> sonuc = gunlukRepository.akis(ben, istek);

        List<GunlukYanit> icerik = new ArrayList<>();
        if (sonuc.getTotalElements() == 0) {
            sonuc = gunlukRepository.kesfet(istek);
            for (Gunluk gunluk : sonuc.getContent()) {
                icerik.add(donusturucu.gunlukYanit(gunluk, ben));
            }
        } else {
            for (Gunluk gunluk : sonuc.getContent()) {
                icerik.add(donusturucu.akisGunlukYanit(gunluk, ben));
            }
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<GunlukYanit> kullaniciGunlukleri(String izleyenEmail, String kullaniciAdi,
                                                       int sayfa, int boyut) {
        Kullanici izleyen = kullaniciServis.izleyenGetir(izleyenEmail);
        Kullanici hedef = kullaniciServis.kullaniciAdiIleGetir(kullaniciAdi);
        kullaniciServis.icerikGorebilmeli(izleyen, hedef);

        Page<Gunluk> sonuc = gunlukRepository.findByYazarAndDurumOrderByYayinZamaniDesc(
                hedef, Gunluk.DURUM_YAYINDA, SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<GunlukYanit> icerik = new ArrayList<>();
        for (Gunluk gunluk : sonuc.getContent()) {
            icerik.add(donusturucu.gunlukYanit(gunluk, izleyen));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<ProfilYorumYanit> kullaniciYorumlari(String izleyenEmail, String kullaniciAdi,
                                                           int sayfa, int boyut) {
        Kullanici izleyen = kullaniciServis.izleyenGetir(izleyenEmail);
        Kullanici hedef = kullaniciServis.kullaniciAdiIleGetir(kullaniciAdi);
        kullaniciServis.icerikGorebilmeli(izleyen, hedef);

        Page<Yorum> sonuc = yorumRepository.kullanicininYorumlari(hedef, izleyen, SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<ProfilYorumYanit> icerik = new ArrayList<>();
        for (Yorum yorum : sonuc.getContent()) {
            icerik.add(new ProfilYorumYanit(donusturucu.yorumYanit(yorum, izleyen),
                    donusturucu.gunlukYanit(yorum.getGunluk(), izleyen)));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<GunlukYanit> kullaniciYenidenPaylasimlari(String izleyenEmail, String kullaniciAdi,
                                                                int sayfa, int boyut) {
        Kullanici izleyen = kullaniciServis.izleyenGetir(izleyenEmail);
        Kullanici hedef = kullaniciServis.kullaniciAdiIleGetir(kullaniciAdi);
        kullaniciServis.icerikGorebilmeli(izleyen, hedef);

        Page<YenidenPaylasim> sonuc = yenidenPaylasimRepository.kullanicininPaylasimlari(
                hedef, izleyen, SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<GunlukYanit> icerik = new ArrayList<>();
        for (YenidenPaylasim paylasim : sonuc.getContent()) {
            icerik.add(donusturucu.gunlukYanit(paylasim.getGunluk(), izleyen));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<GunlukYanit> takdirEttiklerim(String email, int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Page<Takdir> sonuc = takdirRepository.takdirEttiklerim(ben, SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<GunlukYanit> icerik = new ArrayList<>();
        for (Takdir takdir : sonuc.getContent()) {
            icerik.add(donusturucu.gunlukYanit(takdir.getGunluk(), ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<GunlukYanit> kaydedilenler(String email, int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Page<Kaydedilen> sonuc = kaydedilenRepository.kaydedilenler(ben, SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<GunlukYanit> icerik = new ArrayList<>();
        for (Kaydedilen kayit : sonuc.getContent()) {
            icerik.add(donusturucu.gunlukYanit(kayit.getGunluk(), ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<GunlukYanit> takipAkisi(String email, int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Page<Gunluk> sonuc = gunlukRepository.takipAkisi(ben, SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<GunlukYanit> icerik = new ArrayList<>();
        for (Gunluk gunluk : sonuc.getContent()) {
            icerik.add(donusturucu.takipAkisiGunlukYanit(gunluk, ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional
    public GunlukYanit paylas(String email, String icerik, List<MultipartFile> foto) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = olustur(ben, icerik, foto, Gunluk.DURUM_YAYINDA);
        return donusturucu.gunlukYanit(gunluk, ben);
    }

    @Transactional(readOnly = true)
    public GunlukYanit detay(String email, Integer id) {
        Kullanici ben = kullaniciServis.izleyenGetir(email);
        Gunluk gunluk = gorunurGunlukGetir(ben, id);
        return donusturucu.gunlukYanit(gunluk, ben);
    }

    @Transactional
    public GunlukYanit duzenle(String email, Integer id, String icerik, List<MultipartFile> foto,
                               boolean fotoKaldir) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = kendiGunlugunuGetir(ben, id);

        if (!Gunluk.DURUM_YAYINDA.equals(gunluk.getDurum()))
            throw new GecersizIstekIstisnasi("Taslaklar /api/taslaklar adresinden düzenlenir");

        icerikGuncelle(gunluk, icerik, foto, fotoKaldir);
        return donusturucu.gunlukYanit(gunluk, ben);
    }

    @Transactional
    public void sil(String email, Integer id) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk gunluk = kendiGunlugunuGetir(ben, id);
        tumuyleSil(gunluk);
    }

    public Gunluk olustur(Kullanici yazar, String icerik, List<MultipartFile> fotolar, String durum) {
        List<MultipartFile> yeni = doluDosyalar(fotolar);
        fotoSayisiDogrula(yazar, yeni.size());
        String metin = icerikDogrula(yazar, icerik, !yeni.isEmpty());

        Gunluk gunluk = new Gunluk();
        gunluk.setYazar(yazar);
        gunluk.setIcerik(metin);
        gunluk.setDurum(durum);
        gunluk.setFotolar(fotolariKaydet(yeni));
        if (Gunluk.DURUM_YAYINDA.equals(durum)) {
            gunluk.setYayinZamani(LocalDateTime.now());
        } else {
            gunluk.setGuncellemeZamani(LocalDateTime.now());
        }
        return gunlukRepository.save(gunluk);
    }

    public void icerikGuncelle(Gunluk gunluk, String icerik, List<MultipartFile> fotolar, boolean fotoKaldir) {
        Kullanici yazar = gunluk.getYazar();
        List<MultipartFile> yeni = doluDosyalar(fotolar);
        List<String> eski = gunluk.getFotolar();
        boolean eskilerSilinecek = fotoKaldir || (!yeni.isEmpty() && fotoSiniri(yazar.isPremium()) == 1);
        List<String> kalan = new ArrayList<>(eskilerSilinecek ? List.of() : eski);

        if (!yeni.isEmpty())
            fotoSayisiDogrula(yazar, kalan.size() + yeni.size());

        gunluk.setIcerik(icerikDogrula(yazar, icerik, !kalan.isEmpty() || !yeni.isEmpty()));
        kalan.addAll(fotolariKaydet(yeni));
        gunluk.setFotolar(kalan);
        gunluk.setGuncellemeZamani(LocalDateTime.now());
        gunlukRepository.save(gunluk);

        if (eskilerSilinecek)
            eski.forEach(dosyaServis::sil);
    }

    private List<MultipartFile> doluDosyalar(List<MultipartFile> dosyalar) {
        if (dosyalar == null)
            return List.of();
        return dosyalar.stream().filter(dosya -> !dosya.isEmpty()).toList();
    }

    private List<String> fotolariKaydet(List<MultipartFile> dosyalar) {
        List<String> adresler = new ArrayList<>();
        try {
            for (MultipartFile dosya : dosyalar) {
                adresler.add(dosyaServis.kaydet(dosya, "gunluk"));
            }
        } catch (GecersizIstekIstisnasi e) {
            adresler.forEach(dosyaServis::sil);
            throw e;
        }
        return adresler;
    }

    public void tumuyleSil(Gunluk gunluk) {
        bildirimRepository.deleteByGunluk(gunluk);
        yorumRepository.deleteByGunluk(gunluk);
        takdirRepository.deleteByGunluk(gunluk);
        yenidenPaylasimRepository.deleteByGunluk(gunluk);
        kaydedilenRepository.deleteByGunluk(gunluk);

        List<String> fotolar = gunluk.getFotolar();
        gunlukRepository.delete(gunluk);
        fotolar.forEach(dosyaServis::sil);
    }

    public Gunluk gorunurGunlukGetir(Kullanici izleyen, Integer id) {
        Gunluk gunluk = gunlukRepository.findById(id).orElse(null);
        if (gunluk == null)
            throw new KayitBulunamadiIstisnasi("Günlük bulunamadı");

        boolean sahibi = izleyen != null && gunluk.getYazar().getId().equals(izleyen.getId());
        if (Gunluk.DURUM_TASLAK.equals(gunluk.getDurum()) && !sahibi)
            throw new KayitBulunamadiIstisnasi("Günlük bulunamadı");

        kullaniciServis.icerikGorebilmeli(izleyen, gunluk.getYazar());
        return gunluk;
    }

    public Gunluk yayindakiGunlukGetir(Kullanici izleyen, Integer id) {
        Gunluk gunluk = gorunurGunlukGetir(izleyen, id);
        if (!Gunluk.DURUM_YAYINDA.equals(gunluk.getDurum()))
            throw new GecersizIstekIstisnasi("Bu işlem taslaklar için yapılamaz");
        return gunluk;
    }

    public Gunluk kendiGunlugunuGetir(Kullanici ben, Integer id) {
        Gunluk gunluk = gorunurGunlukGetir(ben, id);
        if (!gunluk.getYazar().getId().equals(ben.getId()))
            throw new YetkisizIslemIstisnasi("Yalnızca kendi günlüğünüz üzerinde işlem yapabilirsiniz");
        return gunluk;
    }

    private void fotoSayisiDogrula(Kullanici yazar, int sayi) {
        int sinir = fotoSiniri(yazar.isPremium());
        if (sayi > sinir)
            throw new GecersizIstekIstisnasi("Bir günlüğe en fazla " + sinir + " fotoğraf eklenebilir");
    }

    private String icerikDogrula(Kullanici yazar, String icerik, boolean fotoVar) {
        String metin = icerik == null ? "" : icerik.trim();

        if (metin.isEmpty() && !fotoVar)
            throw new GecersizIstekIstisnasi("Günlük boş olamaz; bir metin yazın veya fotoğraf ekleyin");

        int sinir = karakterSiniri(yazar.isPremium());
        if (metin.length() > sinir)
            throw new GecersizIstekIstisnasi("Günlük en fazla " + sinir + " karakter olabilir");

        return metin;
    }

    @Transactional(readOnly = true)
    public List<GunlukYanit> taslaklarim(String email) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);

        List<Gunluk> taslaklar = gunlukRepository
                .findByYazarAndDurumOrderByGuncellemeZamaniDesc(ben, Gunluk.DURUM_TASLAK);

        List<GunlukYanit> yanit = new ArrayList<>();
        for (Gunluk taslak : taslaklar) {
            yanit.add(donusturucu.gunlukYanit(taslak, ben));
        }
        return yanit;
    }

    @Transactional
    public GunlukYanit taslakKaydet(String email, String icerik, List<MultipartFile> foto) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk taslak = olustur(ben, icerik, foto, Gunluk.DURUM_TASLAK);
        return donusturucu.gunlukYanit(taslak, ben);
    }

    @Transactional
    public GunlukYanit taslakGuncelle(String email, Integer id, String icerik, List<MultipartFile> foto,
                                      boolean fotoKaldir) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk taslak = taslakGetir(ben, id);
        icerikGuncelle(taslak, icerik, foto, fotoKaldir);
        return donusturucu.gunlukYanit(taslak, ben);
    }

    @Transactional
    public void taslakSil(String email, Integer id) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk taslak = taslakGetir(ben, id);
        tumuyleSil(taslak);
    }

    @Transactional
    public GunlukYanit yayinla(String email, Integer id) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Gunluk taslak = taslakGetir(ben, id);

        taslak.setDurum(Gunluk.DURUM_YAYINDA);
        taslak.setYayinZamani(LocalDateTime.now());
        taslak.setGuncellemeZamani(null);
        gunlukRepository.save(taslak);

        return donusturucu.gunlukYanit(taslak, ben);
    }

    private Gunluk taslakGetir(Kullanici ben, Integer id) {
        Gunluk gunluk = gunlukRepository.findById(id).orElse(null);
        if (gunluk == null)
            throw new KayitBulunamadiIstisnasi("Taslak bulunamadı");

        if (!gunluk.getYazar().getId().equals(ben.getId())
                || !Gunluk.DURUM_TASLAK.equals(gunluk.getDurum()))
            throw new KayitBulunamadiIstisnasi("Taslak bulunamadı");

        return gunluk;
    }
}
