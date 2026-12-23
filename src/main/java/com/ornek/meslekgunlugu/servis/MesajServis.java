package com.ornek.meslekgunlugu.servis;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.MesajYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.SayiYanit;
import com.ornek.meslekgunlugu.dto.SohbetYanit;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.YetkisizIslemIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.KullaniciAyar;
import com.ornek.meslekgunlugu.model.Mesaj;
import com.ornek.meslekgunlugu.model.Sohbet;
import com.ornek.meslekgunlugu.repository.KullaniciAyarRepository;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import com.ornek.meslekgunlugu.repository.MesajRepository;
import com.ornek.meslekgunlugu.repository.SohbetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MesajServis {

    public static final String SOKET_ADRESI = "/queue/mesajlar";

    public static final int MESAJ_SINIRI = 2000;

    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    private final SohbetRepository sohbetRepository;
    private final MesajRepository mesajRepository;
    private final KullaniciAyarRepository kullaniciAyarRepository;
    private final KullaniciRepository kullaniciRepository;
    private final KullaniciServis kullaniciServis;
    private final Donusturucu donusturucu;
    private final SimpMessagingTemplate anlikIletici;
    private final SimpUserRegistry kullaniciKaydi;

    public MesajServis(SohbetRepository sohbetRepository,
                       MesajRepository mesajRepository,
                       KullaniciAyarRepository kullaniciAyarRepository,
                       KullaniciRepository kullaniciRepository,
                       KullaniciServis kullaniciServis,
                       Donusturucu donusturucu,
                       SimpMessagingTemplate anlikIletici,
                       SimpUserRegistry kullaniciKaydi) {
        this.sohbetRepository = sohbetRepository;
        this.mesajRepository = mesajRepository;
        this.kullaniciAyarRepository = kullaniciAyarRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.kullaniciServis = kullaniciServis;
        this.donusturucu = donusturucu;
        this.anlikIletici = anlikIletici;
        this.kullaniciKaydi = kullaniciKaydi;
    }

    @Transactional(readOnly = true)
    public List<SohbetYanit> sohbetler(String email, String ara) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        String aranan = ara == null ? "" : ara.trim().toLowerCase(TURKCE);
        if (aranan.startsWith("@")) {
            aranan = aranan.substring(1);
        }

        List<SohbetYanit> yanit = new ArrayList<>();
        for (Sohbet sohbet : sohbetRepository.kullanicininSohbetleri(ben)) {
            Kullanici karsi = donusturucu.karsiTaraf(sohbet, ben);

            boolean eslesiyor = aranan.isEmpty()
                    || karsi.getAdSoyad().toLowerCase(TURKCE).contains(aranan)
                    || karsi.getKullaniciAdi().contains(aranan);
            if (eslesiyor) {
                yanit.add(donusturucu.sohbetYanit(sohbet, ben));
            }
        }
        return yanit;
    }

    @Transactional
    public SayfaYanit<MesajYanit> mesajlar(String email, String kullaniciAdi, int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Kullanici karsi = kullaniciServis.kullaniciAdiIleGetir(kullaniciAdi);
        Pageable istek = SayfaYanit.sayfaIstegi(sayfa, boyut);

        Sohbet sohbet = sohbetGetir(ben, karsi);
        if (sohbet == null) {
            return SayfaYanit.olustur(Page.empty(istek), new ArrayList<>());
        }

        mesajRepository.okunduYap(sohbet, ben);

        Page<Mesaj> sonuc = mesajRepository.findBySohbetOrderByOlusturmaZamaniDescIdDesc(sohbet, istek);

        List<MesajYanit> icerik = new ArrayList<>();
        for (Mesaj mesaj : sonuc.getContent()) {
            icerik.add(donusturucu.mesajYanit(mesaj, ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional
    public MesajYanit gonder(String email, String aliciKullaniciAdi, String icerik) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Kullanici alici = kullaniciServis.kullaniciAdiIleGetir(aliciKullaniciAdi);

        if (ben.getId().equals(alici.getId()))
            throw new GecersizIstekIstisnasi("Kendinize mesaj gönderemezsiniz");

        String metin = icerik == null ? "" : icerik.trim();
        if (metin.isEmpty())
            throw new GecersizIstekIstisnasi("Mesaj boş olamaz");
        if (metin.length() > MESAJ_SINIRI)
            throw new GecersizIstekIstisnasi("Mesaj en fazla " + MESAJ_SINIRI + " karakter olabilir");

        Sohbet sohbet = sohbetGetir(ben, alici);

        if (sohbet == null && !kullaniciServis.icerikGorebilirMi(ben, alici))
            throw new YetkisizIslemIstisnasi(
                    "Bu profil gizli; mesaj gönderebilmek için takip isteğinizin onaylanması gerekir");

        if (sohbet == null) {
            sohbet = new Sohbet();
            if (ben.getId() < alici.getId()) {
                sohbet.setKullanici1(ben);
                sohbet.setKullanici2(alici);
            } else {
                sohbet.setKullanici1(alici);
                sohbet.setKullanici2(ben);
            }
        }
        sohbet.setSonMesajZamani(LocalDateTime.now());
        sohbet = sohbetRepository.save(sohbet);

        Mesaj mesaj = new Mesaj();
        mesaj.setSohbet(sohbet);
        mesaj.setGonderen(ben);
        mesaj.setIcerik(metin);
        mesaj = mesajRepository.save(mesaj);

        MesajYanit aliciIcin = donusturucu.mesajYanit(mesaj, alici);
        aliciIcin.setBildirimGoster(mesajBildirimiAcik(alici));
        anlikIletici.convertAndSendToUser(alici.getEmail(), SOKET_ADRESI, aliciIcin);

        MesajYanit gonderenIcin = donusturucu.mesajYanit(mesaj, ben);
        gonderenIcin.setBildirimGoster(false);
        anlikIletici.convertAndSendToUser(ben.getEmail(), SOKET_ADRESI, gonderenIcin);

        return gonderenIcin;
    }

    @Transactional(readOnly = true)
    public SayiYanit okunmamisSayisi(String email) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        return new SayiYanit(mesajRepository.toplamOkunmamis(ben));
    }

    private Sohbet sohbetGetir(Kullanici a, Kullanici b) {
        if (a.getId() < b.getId()) {
            return sohbetRepository.findByKullanici1AndKullanici2(a, b);
        }
        return sohbetRepository.findByKullanici1AndKullanici2(b, a);
    }

    private boolean mesajBildirimiAcik(Kullanici kullanici) {
        KullaniciAyar ayar = kullaniciAyarRepository.findByKullanici(kullanici);
        return ayar == null || ayar.isMesajBildirimi();
    }

    public boolean cevrimiciMi(String kullaniciAdi) {
        if (kullaniciAdi == null) {
            return false;
        }
        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(kullaniciAdi);
        return kullanici != null && kullaniciKaydi.getUser(kullanici.getEmail()) != null;
    }
}
