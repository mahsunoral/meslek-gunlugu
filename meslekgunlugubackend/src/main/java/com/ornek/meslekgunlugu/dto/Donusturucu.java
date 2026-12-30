package com.ornek.meslekgunlugu.dto;

import java.util.ArrayList;
import java.util.List;

import com.ornek.meslekgunlugu.model.Bildirim;
import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Mesaj;
import com.ornek.meslekgunlugu.model.Meslek;
import com.ornek.meslekgunlugu.model.Sohbet;
import com.ornek.meslekgunlugu.model.Takip;
import com.ornek.meslekgunlugu.model.YenidenPaylasim;
import com.ornek.meslekgunlugu.model.Yorum;
import com.ornek.meslekgunlugu.repository.GunlukRepository;
import com.ornek.meslekgunlugu.repository.KaydedilenRepository;
import com.ornek.meslekgunlugu.repository.MesajRepository;
import com.ornek.meslekgunlugu.repository.TakdirRepository;
import com.ornek.meslekgunlugu.repository.TakipRepository;
import com.ornek.meslekgunlugu.repository.YenidenPaylasimRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class Donusturucu {

    public static final String TAKIP_YOK = "YOK";
    private static final int GUNLUK_OZET_UZUNLUGU = 80;
    private static final int YORUM_OZET_UZUNLUGU = 120;

    private final TakipRepository takipRepository;
    private final GunlukRepository gunlukRepository;
    private final TakdirRepository takdirRepository;
    private final YenidenPaylasimRepository yenidenPaylasimRepository;
    private final KaydedilenRepository kaydedilenRepository;
    private final MesajRepository mesajRepository;

    public Donusturucu(TakipRepository takipRepository,
                       GunlukRepository gunlukRepository,
                       TakdirRepository takdirRepository,
                       YenidenPaylasimRepository yenidenPaylasimRepository,
                       KaydedilenRepository kaydedilenRepository,
                       MesajRepository mesajRepository) {
        this.takipRepository = takipRepository;
        this.gunlukRepository = gunlukRepository;
        this.takdirRepository = takdirRepository;
        this.yenidenPaylasimRepository = yenidenPaylasimRepository;
        this.kaydedilenRepository = kaydedilenRepository;
        this.mesajRepository = mesajRepository;
    }

    public MeslekYanit meslekYanit(Meslek meslek) {
        if (meslek == null) {
            return null;
        }
        MeslekYanit yanit = new MeslekYanit();
        yanit.setId(meslek.getId());
        yanit.setAd(meslek.getAd());
        return yanit;
    }

    public ProfilYanit profilYanit(Kullanici hedef, Kullanici izleyen, boolean icerikGorunur) {
        boolean kendisi = izleyen != null && hedef.getId().equals(izleyen.getId());

        ProfilYanit yanit = new ProfilYanit();
        yanit.setId(hedef.getId());
        yanit.setAdSoyad(hedef.getAdSoyad());
        yanit.setKullaniciAdi(hedef.getKullaniciAdi());
        yanit.setMeslek(meslekYanit(hedef.getMeslek()));
        yanit.setDeneyimYili(hedef.getDeneyimYili());
        yanit.setBiyografi(hedef.getBiyografi());
        yanit.setKonum(hedef.getKonum());
        yanit.setUzmanlikAlanlari(uzmanlikListesi(hedef.getUzmanlikAlanlari()));
        yanit.setProfilFotoUrl(hedef.getProfilFotoUrl());
        yanit.setKapakFotoUrl(hedef.getKapakFotoUrl());
        yanit.setGizliProfil(hedef.isGizliProfil());
        yanit.setPremium(hedef.isPremium());

        yanit.setGunlukSayisi(gunlukRepository.countByYazarAndDurum(hedef, Gunluk.DURUM_YAYINDA));
        yanit.setTakipciSayisi(takipRepository.countByTakipEdilenAndDurum(hedef, Takip.DURUM_ONAYLANDI));
        yanit.setTakipEdilenSayisi(takipRepository.countByTakipEdenAndDurum(hedef, Takip.DURUM_ONAYLANDI));

        yanit.setKendisi(kendisi);
        yanit.setIcerikGorunur(icerikGorunur);

        if (kendisi) {
            yanit.setEmail(hedef.getEmail());
            yanit.setTakipDurumu(TAKIP_YOK);
            yanit.setBeniTakipEdiyor(false);
        } else {
            yanit.setTakipDurumu(takipDurumu(izleyen, hedef));
            yanit.setBeniTakipEdiyor(Takip.DURUM_ONAYLANDI.equals(takipDurumu(hedef, izleyen)));
        }
        return yanit;
    }

    public KullaniciOzetYanit ozetYanit(Kullanici hedef, Kullanici izleyen) {
        boolean kendisi = izleyen != null && hedef.getId().equals(izleyen.getId());

        KullaniciOzetYanit yanit = new KullaniciOzetYanit();
        yanit.setId(hedef.getId());
        yanit.setAdSoyad(hedef.getAdSoyad());
        yanit.setKullaniciAdi(hedef.getKullaniciAdi());
        yanit.setMeslekAdi(hedef.getMeslek() != null ? hedef.getMeslek().getAd() : null);
        yanit.setProfilFotoUrl(hedef.getProfilFotoUrl());
        yanit.setPremium(hedef.isPremium());
        yanit.setKendisi(kendisi);
        yanit.setTakipDurumu(kendisi ? TAKIP_YOK : takipDurumu(izleyen, hedef));
        return yanit;
    }

    public String takipDurumu(Kullanici takipEden, Kullanici takipEdilen) {
        if (takipEden == null || takipEdilen == null) {
            return TAKIP_YOK;
        }
        Takip takip = takipRepository.findByTakipEdenAndTakipEdilen(takipEden, takipEdilen);
        if (takip == null) {
            return TAKIP_YOK;
        }
        return takip.getDurum();
    }

    public static List<String> uzmanlikListesi(String metin) {
        List<String> liste = new ArrayList<>();
        if (metin == null) {
            return liste;
        }
        for (String parca : metin.split(",")) {
            String etiket = parca.trim();
            if (!etiket.isEmpty()) {
                liste.add(etiket);
            }
        }
        return liste;
    }

    public GunlukYanit gunlukYanit(Gunluk gunluk, Kullanici izleyen) {
        GunlukYanit yanit = new GunlukYanit();
        yanit.setId(gunluk.getId());
        yanit.setYazar(ozetYanit(gunluk.getYazar(), izleyen));
        yanit.setIcerik(gunluk.getIcerik());
        yanit.setFotoUrl(gunluk.getFotoUrl());
        yanit.setEkFotolar(new ArrayList<>(gunluk.getEkFotolar()));
        yanit.setDurum(gunluk.getDurum());
        yanit.setYayinZamani(gunluk.getYayinZamani());
        yanit.setOlusturmaZamani(gunluk.getOlusturmaZamani());
        yanit.setGuncellemeZamani(gunluk.getGuncellemeZamani());
        yanit.setTakdirSayisi(gunluk.getTakdirSayisi());
        yanit.setYorumSayisi(gunluk.getYorumSayisi());
        yanit.setYenidenPaylasimSayisi(gunluk.getYenidenPaylasimSayisi());
        if (izleyen != null) {
            yanit.setTakdirEdildi(takdirRepository.existsByGunlukAndKullanici(gunluk, izleyen));
            yanit.setYenidenPaylasildi(yenidenPaylasimRepository.existsByGunlukAndKullanici(gunluk, izleyen));
            yanit.setKaydedildi(kaydedilenRepository.existsByGunlukAndKullanici(gunluk, izleyen));
            yanit.setKendisininMi(gunluk.getYazar().getId().equals(izleyen.getId()));
        }
        yanit.setDuzenlendi(duzenlendiMi(gunluk));
        return yanit;
    }

    public GunlukYanit akisGunlukYanit(Gunluk gunluk, Kullanici izleyen) {
        GunlukYanit yanit = gunlukYanit(gunluk, izleyen);

        List<YenidenPaylasim> paylasimlar =
                yenidenPaylasimRepository.akistakiPaylasimlar(gunluk, izleyen, PageRequest.of(0, 1));
        if (!paylasimlar.isEmpty()) {
            yanit.setYenidenPaylasan(ozetYanit(paylasimlar.get(0).getKullanici(), izleyen));
        }
        return yanit;
    }

    public GunlukYanit takipAkisiGunlukYanit(Gunluk gunluk, Kullanici izleyen) {
        GunlukYanit yanit = gunlukYanit(gunluk, izleyen);

        List<YenidenPaylasim> paylasimlar =
                yenidenPaylasimRepository.takiptekiPaylasimlar(gunluk, izleyen, PageRequest.of(0, 1));
        if (!paylasimlar.isEmpty()) {
            yanit.setYenidenPaylasan(ozetYanit(paylasimlar.get(0).getKullanici(), izleyen));
        }
        return yanit;
    }

    public EtkilesimYanit etkilesimYanit(Gunluk gunluk, Kullanici izleyen) {
        EtkilesimYanit yanit = new EtkilesimYanit();
        yanit.setTakdirSayisi(gunluk.getTakdirSayisi());
        yanit.setYorumSayisi(gunluk.getYorumSayisi());
        yanit.setYenidenPaylasimSayisi(gunluk.getYenidenPaylasimSayisi());
        yanit.setTakdirEdildi(takdirRepository.existsByGunlukAndKullanici(gunluk, izleyen));
        yanit.setYenidenPaylasildi(yenidenPaylasimRepository.existsByGunlukAndKullanici(gunluk, izleyen));
        yanit.setKaydedildi(kaydedilenRepository.existsByGunlukAndKullanici(gunluk, izleyen));
        return yanit;
    }

    public boolean duzenlendiMi(Gunluk gunluk) {
        return gunluk.getYayinZamani() != null && gunluk.getGuncellemeZamani() != null
                && gunluk.getGuncellemeZamani().isAfter(gunluk.getYayinZamani().plusSeconds(1));
    }

    public YorumYanit yorumYanit(Yorum yorum, Kullanici izleyen) {
        boolean yorumSahibi = izleyen != null && yorum.getYazar().getId().equals(izleyen.getId());
        boolean gunlukSahibi = izleyen != null && yorum.getGunluk().getYazar().getId().equals(izleyen.getId());

        YorumYanit yanit = new YorumYanit();
        yanit.setId(yorum.getId());
        yanit.setGunlukId(yorum.getGunluk().getId());
        yanit.setYazar(ozetYanit(yorum.getYazar(), izleyen));
        yanit.setIcerik(yorum.getIcerik());
        yanit.setOlusturmaZamani(yorum.getOlusturmaZamani());
        yanit.setSilebilir(yorumSahibi || gunlukSahibi);
        return yanit;
    }

    public BildirimYanit bildirimYanit(Bildirim bildirim) {
        BildirimYanit yanit = new BildirimYanit();
        yanit.setId(bildirim.getId());
        yanit.setTur(bildirim.getTur());
        yanit.setTetikleyen(ozetYanit(bildirim.getTetikleyen(), bildirim.getAlici()));
        yanit.setOkundu(bildirim.isOkundu());
        yanit.setOlusturmaZamani(bildirim.getOlusturmaZamani());

        if (bildirim.getGunluk() != null) {
            yanit.setGunlukId(bildirim.getGunluk().getId());
            yanit.setGunlukOzeti(kisalt(bildirim.getGunluk().getIcerik(), GUNLUK_OZET_UZUNLUGU));
        }
        if (bildirim.getYorum() != null) {
            yanit.setYorumIcerigi(kisalt(bildirim.getYorum().getIcerik(), YORUM_OZET_UZUNLUGU));
        }

        if (Bildirim.TUR_TAKIP_ISTEGI.equals(bildirim.getTur())) {
            Takip takip = takipRepository.findByTakipEdenAndTakipEdilen(bildirim.getTetikleyen(), bildirim.getAlici());
            if (takip != null && Takip.DURUM_BEKLIYOR.equals(takip.getDurum())) {
                yanit.setTakipIstegiId(takip.getId());
            }
        }
        return yanit;
    }

    private String kisalt(String metin, int uzunluk) {
        if (metin == null) {
            return null;
        }
        if (metin.length() <= uzunluk) {
            return metin;
        }
        return metin.substring(0, uzunluk).trim() + "…";
    }

    public Kullanici karsiTaraf(Sohbet sohbet, Kullanici ben) {
        if (sohbet.getKullanici1().getId().equals(ben.getId())) {
            return sohbet.getKullanici2();
        }
        return sohbet.getKullanici1();
    }

    public MesajYanit mesajYanit(Mesaj mesaj, Kullanici bakan) {
        Kullanici gonderen = mesaj.getGonderen();
        Kullanici alici = karsiTaraf(mesaj.getSohbet(), gonderen);

        MesajYanit yanit = new MesajYanit();
        yanit.setId(mesaj.getId());
        yanit.setSohbetId(mesaj.getSohbet().getId());
        yanit.setGonderen(ozetYanit(gonderen, bakan));
        yanit.setAliciKullaniciAdi(alici.getKullaniciAdi());
        yanit.setIcerik(mesaj.getIcerik());
        yanit.setBenden(gonderen.getId().equals(bakan.getId()));
        yanit.setOkundu(mesaj.isOkundu());
        yanit.setBildirimGoster(true);
        yanit.setOlusturmaZamani(mesaj.getOlusturmaZamani());
        return yanit;
    }

    public SohbetYanit sohbetYanit(Sohbet sohbet, Kullanici ben) {
        SohbetYanit yanit = new SohbetYanit();
        yanit.setId(sohbet.getId());
        yanit.setKarsiKullanici(ozetYanit(karsiTaraf(sohbet, ben), ben));
        yanit.setSonMesajZamani(sohbet.getSonMesajZamani());
        yanit.setOkunmamisSayisi(mesajRepository.countBySohbetAndGonderenNotAndOkunduFalse(sohbet, ben));

        Mesaj sonMesaj = mesajRepository.findFirstBySohbetOrderByOlusturmaZamaniDescIdDesc(sohbet);
        if (sonMesaj != null) {
            yanit.setSonMesaj(sonMesaj.getIcerik());
            yanit.setSonMesajBenden(sonMesaj.getGonderen().getId().equals(ben.getId()));
        }
        return yanit;
    }
}
