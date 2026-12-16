package com.ornek.meslekgunlugu.servis;

import com.ornek.meslekgunlugu.dto.AyarYanit;
import com.ornek.meslekgunlugu.dto.BildirimAyarIstek;
import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.MesajliYanit;
import com.ornek.meslekgunlugu.dto.ProfilDuzenleIstek;
import com.ornek.meslekgunlugu.dto.ProfilYanit;
import com.ornek.meslekgunlugu.istisna.CakismaIstisnasi;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.KullaniciAyar;
import com.ornek.meslekgunlugu.model.Takip;
import com.ornek.meslekgunlugu.repository.KullaniciAyarRepository;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import com.ornek.meslekgunlugu.repository.TakipRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProfilServis {

    private final KullaniciRepository kullaniciRepository;
    private final KullaniciAyarRepository kullaniciAyarRepository;
    private final TakipRepository takipRepository;
    private final KullaniciServis kullaniciServis;
    private final MeslekServis meslekServis;
    private final DosyaServis dosyaServis;
    private final BildirimServis bildirimServis;
    private final Donusturucu donusturucu;
    private final PasswordEncoder passwordEncoder;

    public ProfilServis(KullaniciRepository kullaniciRepository,
                        KullaniciAyarRepository kullaniciAyarRepository,
                        TakipRepository takipRepository,
                        KullaniciServis kullaniciServis,
                        MeslekServis meslekServis,
                        DosyaServis dosyaServis,
                        BildirimServis bildirimServis,
                        Donusturucu donusturucu,
                        PasswordEncoder passwordEncoder) {
        this.kullaniciRepository = kullaniciRepository;
        this.kullaniciAyarRepository = kullaniciAyarRepository;
        this.takipRepository = takipRepository;
        this.kullaniciServis = kullaniciServis;
        this.meslekServis = meslekServis;
        this.dosyaServis = dosyaServis;
        this.bildirimServis = bildirimServis;
        this.donusturucu = donusturucu;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public ProfilYanit profilim(String email) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        return yanit(kullanici);
    }

    @Transactional
    public ProfilYanit duzenle(String email, ProfilDuzenleIstek istek) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);

        kullanici.setAdSoyad(istek.getAdSoyad().trim());
        kullanici.setBiyografi(bosIseNull(istek.getBiyografi()));
        kullanici.setKonum(bosIseNull(istek.getKonum()));
        kullanici.setDeneyimYili(istek.getDeneyimYili());
        if (istek.getUzmanlikAlanlari() != null) {
            kullanici.setUzmanlikAlanlari(uzmanlikTemizle(istek.getUzmanlikAlanlari()));
        }

        if (istek.getMeslekId() != null) {
            kullanici.setMeslek(meslekServis.idIleGetir(istek.getMeslekId()));
        }

        kullaniciRepository.save(kullanici);
        return yanit(kullanici);
    }

    @Transactional
    public ProfilYanit meslekSec(String email, Integer meslekId) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        kullanici.setMeslek(meslekServis.idIleGetir(meslekId));
        kullaniciRepository.save(kullanici);
        return yanit(kullanici);
    }

    @Transactional
    public ProfilYanit profilFotoYukle(String email, MultipartFile dosya) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);

        String eskiAdres = kullanici.getProfilFotoUrl();
        kullanici.setProfilFotoUrl(dosyaServis.kaydet(dosya, "profil"));
        kullaniciRepository.save(kullanici);
        dosyaServis.sil(eskiAdres);

        return yanit(kullanici);
    }

    @Transactional
    public ProfilYanit kapakFotoYukle(String email, MultipartFile dosya) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);

        String eskiAdres = kullanici.getKapakFotoUrl();
        kullanici.setKapakFotoUrl(dosyaServis.kaydet(dosya, "kapak"));
        kullaniciRepository.save(kullanici);
        dosyaServis.sil(eskiAdres);

        return yanit(kullanici);
    }

    private ProfilYanit yanit(Kullanici kullanici) {
        return donusturucu.profilYanit(kullanici, kullanici, true);
    }

    private String bosIseNull(String deger) {
        if (deger == null || deger.isBlank()) {
            return null;
        }
        return deger.trim();
    }

    private String uzmanlikTemizle(String ham) {
        List<String> etiketler = new ArrayList<>();
        for (String etiket : Donusturucu.uzmanlikListesi(ham)) {
            String temiz = etiket.replaceAll("\\s+", " ");
            if (temiz.length() > 40)
                throw new GecersizIstekIstisnasi("Her uzmanlık alanı en fazla 40 karakter olabilir");
            boolean varMi = false;
            for (String e : etiketler) {
                if (e.equalsIgnoreCase(temiz)) {
                    varMi = true;
                }
            }
            if (!varMi) {
                etiketler.add(temiz);
            }
        }
        if (etiketler.size() > 10)
            throw new GecersizIstekIstisnasi("En fazla 10 uzmanlık alanı eklenebilir");
        return etiketler.isEmpty() ? null : String.join(", ", etiketler);
    }

    @Transactional
    public AyarYanit getir(String email) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        return ayarYaniti(kullanici, ayarGetirVeyaOlustur(kullanici));
    }

    @Transactional
    public AyarYanit gizlilikGuncelle(String email, boolean gizliProfil) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        kullanici.setGizliProfil(gizliProfil);
        kullaniciRepository.save(kullanici);

        if (!gizliProfil) {
            List<Takip> bekleyenler = takipRepository
                    .findByTakipEdilenAndDurumOrderByOlusturmaZamaniDesc(kullanici, Takip.DURUM_BEKLIYOR);
            for (Takip takip : bekleyenler) {
                takip.setDurum(Takip.DURUM_ONAYLANDI);
                bildirimServis.takipIsteginiOnayaCevir(kullanici, takip.getTakipEden());
            }
            takipRepository.saveAll(bekleyenler);
        }

        return ayarYaniti(kullanici, ayarGetirVeyaOlustur(kullanici));
    }

    @Transactional
    public AyarYanit kullaniciAdiDegistir(String email, String yeniKullaniciAdi) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        String yeni = kullaniciServis.kullaniciAdiDogrula(yeniKullaniciAdi);

        if (!yeni.equals(kullanici.getKullaniciAdi())) {
            if (kullaniciRepository.existsByKullaniciAdi(yeni))
                throw new CakismaIstisnasi("Bu kullanıcı adı alınmış");

            kullanici.setKullaniciAdi(yeni);
            kullaniciRepository.save(kullanici);
        }

        return ayarYaniti(kullanici, ayarGetirVeyaOlustur(kullanici));
    }

    @Transactional
    public MesajliYanit sifreDegistir(String email, String mevcutSifre, String yeniSifre) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);

        if (!passwordEncoder.matches(mevcutSifre, kullanici.getSifre()))
            throw new GecersizIstekIstisnasi("Mevcut şifre hatalı");

        if (yeniSifre.equals(mevcutSifre))
            throw new GecersizIstekIstisnasi("Yeni şifre mevcut şifreyle aynı olamaz");

        kullanici.setSifre(passwordEncoder.encode(yeniSifre));
        kullaniciRepository.save(kullanici);

        return new MesajliYanit("Şifreniz güncellendi");
    }

    @Transactional
    public AyarYanit bildirimAyarGuncelle(String email, BildirimAyarIstek istek) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        KullaniciAyar ayar = ayarGetirVeyaOlustur(kullanici);

        if (istek.getYorumBildirimi() != null) {
            ayar.setYorumBildirimi(istek.getYorumBildirimi());
        }
        if (istek.getTakdirBildirimi() != null) {
            ayar.setTakdirBildirimi(istek.getTakdirBildirimi());
        }
        if (istek.getMesajBildirimi() != null) {
            ayar.setMesajBildirimi(istek.getMesajBildirimi());
        }
        kullaniciAyarRepository.save(ayar);

        return ayarYaniti(kullanici, ayar);
    }

    @Transactional
    public AyarYanit dilGuncelle(String email, String dil) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        KullaniciAyar ayar = ayarGetirVeyaOlustur(kullanici);
        ayar.setDil(dil);
        kullaniciAyarRepository.save(ayar);
        return ayarYaniti(kullanici, ayar);
    }

    @Transactional
    public void premiumSatinAl(String email) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        if (kullanici.isPremium())
            throw new GecersizIstekIstisnasi("Hesabın zaten Premium");
        if (!odemeTamamlandi(kullanici))
            throw new GecersizIstekIstisnasi("Ödeme altyapısı henüz bağlanmadığı için satın alma tamamlanamadı");
        kullanici.setPremium(true);
        kullaniciRepository.save(kullanici);
    }

    private boolean odemeTamamlandi(Kullanici kullanici) {
        return false;
    }

    @Transactional
    public KullaniciAyar ayarGetirVeyaOlustur(Kullanici kullanici) {
        KullaniciAyar ayar = kullaniciAyarRepository.findByKullanici(kullanici);
        if (ayar == null) {
            ayar = new KullaniciAyar();
            ayar.setKullanici(kullanici);
            ayar = kullaniciAyarRepository.save(ayar);
        }
        return ayar;
    }

    private AyarYanit ayarYaniti(Kullanici kullanici, KullaniciAyar ayar) {
        AyarYanit yanit = new AyarYanit();
        yanit.setGizliProfil(kullanici.isGizliProfil());
        yanit.setKullaniciAdi(kullanici.getKullaniciAdi());
        yanit.setYorumBildirimi(ayar.isYorumBildirimi());
        yanit.setTakdirBildirimi(ayar.isTakdirBildirimi());
        yanit.setMesajBildirimi(ayar.isMesajBildirimi());
        yanit.setDil(ayar.getDil());
        return yanit;
    }
}
