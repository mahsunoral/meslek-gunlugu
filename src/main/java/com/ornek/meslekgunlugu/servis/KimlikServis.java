package com.ornek.meslekgunlugu.servis;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import com.ornek.meslekgunlugu.dto.BekleyenKayit;
import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.GirisIstek;
import com.ornek.meslekgunlugu.dto.GirisYanit;
import com.ornek.meslekgunlugu.dto.KayitIstek;
import com.ornek.meslekgunlugu.dto.SifreSifirlamaOnayIstek;
import com.ornek.meslekgunlugu.guvenlik.JwtServis;
import com.ornek.meslekgunlugu.istisna.CakismaIstisnasi;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KimlikDogrulamaIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.KullaniciAyar;
import com.ornek.meslekgunlugu.model.Meslek;
import com.ornek.meslekgunlugu.model.SifreSifirlamaKodu;
import com.ornek.meslekgunlugu.repository.KullaniciAyarRepository;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import com.ornek.meslekgunlugu.repository.SifreSifirlamaKoduRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KimlikServis {

    private static final String HATALI_GIRIS = "E-posta, kullanıcı adı veya şifre hatalı";

    private static final Logger log = LoggerFactory.getLogger(KimlikServis.class);

    private static final int EN_FAZLA_DENEME = 5;
    private static final String GECERSIZ_KOD = "Doğrulama kodu geçersiz veya süresi dolmuş";

    private final KullaniciRepository kullaniciRepository;
    private final KullaniciAyarRepository kullaniciAyarRepository;
    private final SifreSifirlamaKoduRepository kodRepository;
    private final KullaniciServis kullaniciServis;
    private final MeslekServis meslekServis;
    private final Donusturucu donusturucu;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtServis jwtServis;
    private final ObjectProvider<JavaMailSender> mailGonderici;
    private final String gonderenAdres;
    private final long gecerlilikDakika;
    private final SecureRandom rastgele = new SecureRandom();

    public KimlikServis(KullaniciRepository kullaniciRepository,
                        KullaniciAyarRepository kullaniciAyarRepository,
                        SifreSifirlamaKoduRepository kodRepository,
                        KullaniciServis kullaniciServis,
                        MeslekServis meslekServis,
                        Donusturucu donusturucu,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtServis jwtServis,
                        ObjectProvider<JavaMailSender> mailGonderici,
                        @Value("${uygulama.mail.gonderen:}") String gonderenAdres,
                        @Value("${uygulama.sifre-sifirlama.gecerlilik-dakika:15}") long gecerlilikDakika) {
        this.kullaniciRepository = kullaniciRepository;
        this.kullaniciAyarRepository = kullaniciAyarRepository;
        this.kodRepository = kodRepository;
        this.kullaniciServis = kullaniciServis;
        this.meslekServis = meslekServis;
        this.donusturucu = donusturucu;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtServis = jwtServis;
        this.mailGonderici = mailGonderici;
        this.gonderenAdres = gonderenAdres;
        this.gecerlilikDakika = gecerlilikDakika;
    }

    @Transactional
    public GirisYanit kayit(KayitIstek istek) {
        return kayitTamamla(kayitHazirla(istek), istek.getMeslekId());
    }

    @Transactional(readOnly = true)
    public BekleyenKayit kayitHazirla(KayitIstek istek) {
        String email = kullaniciServis.emailTemizle(istek.getEmail());
        String kullaniciAdi = kullaniciServis.kullaniciAdiDogrula(istek.getKullaniciAdi());

        if (kullaniciRepository.existsByEmail(email))
            throw new CakismaIstisnasi("Bu e-posta adresi zaten kayıtlı");

        if (kullaniciRepository.existsByKullaniciAdi(kullaniciAdi))
            throw new CakismaIstisnasi("Bu kullanıcı adı alınmış");

        return new BekleyenKayit(istek.getAdSoyad().trim(), kullaniciAdi, email,
                passwordEncoder.encode(istek.getSifre()));
    }

    @Transactional
    public GirisYanit kayitTamamla(BekleyenKayit bekleyen, Integer meslekId) {
        if (kullaniciRepository.existsByEmail(bekleyen.getEmail()))
            throw new CakismaIstisnasi("Bu e-posta adresi zaten kayıtlı");

        if (kullaniciRepository.existsByKullaniciAdi(bekleyen.getKullaniciAdi()))
            throw new CakismaIstisnasi("Bu kullanıcı adı alınmış");

        if (meslekId == null)
            throw new GecersizIstekIstisnasi("Meslek seçilmelidir");
        Meslek meslek = meslekServis.idIleGetir(meslekId);

        Kullanici kullanici = new Kullanici();
        kullanici.setAdSoyad(bekleyen.getAdSoyad());
        kullanici.setKullaniciAdi(bekleyen.getKullaniciAdi());
        kullanici.setEmail(bekleyen.getEmail());
        kullanici.setSifre(bekleyen.getSifreOzeti());
        kullanici.setMeslek(meslek);
        kullanici = kullaniciRepository.save(kullanici);

        KullaniciAyar ayar = new KullaniciAyar();
        ayar.setKullanici(kullanici);
        kullaniciAyarRepository.save(ayar);

        return girisYaniti(kullanici);
    }

    @Transactional(readOnly = true)
    public GirisYanit giris(GirisIstek istek) {
        String kimlik = istek.getKimlik().trim();

        Kullanici kullanici;
        if (kimlik.indexOf('@') > 0) {
            kullanici = kullaniciRepository.findByEmail(kullaniciServis.emailTemizle(kimlik));
        } else {
            kullanici = kullaniciRepository.findByKullaniciAdi(kullaniciServis.kullaniciAdiTemizle(kimlik));
        }

        if (kullanici == null)
            throw new KimlikDogrulamaIstisnasi(HATALI_GIRIS);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(kullanici.getEmail(), istek.getSifre()));
        } catch (AuthenticationException e) {
            throw new KimlikDogrulamaIstisnasi(HATALI_GIRIS);
        }

        return girisYaniti(kullanici);
    }

    private GirisYanit girisYaniti(Kullanici kullanici) {
        GirisYanit yanit = new GirisYanit();
        yanit.setToken(jwtServis.tokenUret(kullanici.getEmail()));
        yanit.setGecerlilikSaniye(jwtServis.getGecerlilikSaniye());
        yanit.setKullanici(donusturucu.profilYanit(kullanici, kullanici, true));
        return yanit;
    }

    @Transactional
    public void kodGonder(String hamEmail, String baglantiTabani) {
        String email = kullaniciServis.emailTemizle(hamEmail);
        Kullanici kullanici = kullaniciRepository.findByEmail(email);

        if (kullanici == null) {
            return;
        }

        List<SifreSifirlamaKodu> eskiKodlar = kodRepository.findByKullaniciAndKullanildiFalse(kullanici);
        for (SifreSifirlamaKodu eski : eskiKodlar) {
            eski.setKullanildi(true);
        }
        kodRepository.saveAll(eskiKodlar);

        String kod = String.format(Locale.ROOT, "%06d", rastgele.nextInt(1_000_000));

        SifreSifirlamaKodu kayit = new SifreSifirlamaKodu();
        kayit.setKullanici(kullanici);
        kayit.setKod(passwordEncoder.encode(kod));
        kayit.setSonKullanmaZamani(LocalDateTime.now().plusMinutes(gecerlilikDakika));
        kodRepository.save(kayit);

        kodIlet(kullanici, kod, baglanti(baglantiTabani, kullanici.getEmail(), kod));
    }

    @Transactional(noRollbackFor = KimlikDogrulamaIstisnasi.class)
    public void onayla(SifreSifirlamaOnayIstek istek) {
        String email = kullaniciServis.emailTemizle(istek.getEmail());
        Kullanici kullanici = kullaniciRepository.findByEmail(email);
        if (kullanici == null)
            throw new KimlikDogrulamaIstisnasi(GECERSIZ_KOD);

        SifreSifirlamaKodu kayit =
                kodRepository.findFirstByKullaniciAndKullanildiFalseOrderByOlusturmaZamaniDesc(kullanici);

        if (kayit == null
                || kayit.getSonKullanmaZamani().isBefore(LocalDateTime.now())
                || kayit.getDenemeSayisi() >= EN_FAZLA_DENEME)
            throw new KimlikDogrulamaIstisnasi(GECERSIZ_KOD);

        if (!passwordEncoder.matches(istek.getKod(), kayit.getKod())) {
            kayit.setDenemeSayisi(kayit.getDenemeSayisi() + 1);
            kodRepository.save(kayit);
            throw new KimlikDogrulamaIstisnasi(GECERSIZ_KOD);
        }

        kullanici.setSifre(passwordEncoder.encode(istek.getYeniSifre()));
        kullaniciRepository.save(kullanici);

        kayit.setKullanildi(true);
        kodRepository.save(kayit);
    }

    private void kodIlet(Kullanici kullanici, String kod, String baglanti) {
        JavaMailSender gonderici = mailGonderici.getIfAvailable();
        if (gonderici == null) {
            log.info("[GELISTIRME] {} icin sifre sifirlama kodu: {}", kullanici.getEmail(), kod);
            if (baglanti != null) {
                log.info("[GELISTIRME] Sifre sifirlama baglantisi: {}", baglanti);
            }
            return;
        }

        SimpleMailMessage ileti = new SimpleMailMessage();
        if (gonderenAdres != null && !gonderenAdres.isBlank()) {
            ileti.setFrom(gonderenAdres);
        }
        ileti.setTo(kullanici.getEmail());
        ileti.setSubject("Meslek Günlüğü - Şifre sıfırlama");
        String metin = "Merhaba " + kullanici.getAdSoyad() + ",\n\n";
        String gecerlilik = "Bu kod ";
        if (baglanti != null) {
            metin += "Yeni şifreni belirlemek için bu bağlantıya tıkla:\n" + baglanti + "\n\n";
            gecerlilik = "Bu bağlantı ve kod ";
        }
        metin += "Şifre sıfırlama kodun: " + kod + "\n";
        metin += gecerlilik + gecerlilikDakika + " dakika geçerlidir.\n\n";
        metin += "Bu isteği sen yapmadıysan bu e-postayı dikkate alma.";
        ileti.setText(metin);
        try {
            gonderici.send(ileti);
        } catch (MailException e) {
            log.error("Sifre sifirlama e-postasi gonderilemedi: {}", kullanici.getEmail(), e);
        }
    }

    private String baglanti(String taban, String email, String kod) {
        if (taban == null || taban.isBlank()) {
            return null;
        }
        return taban + "/sifre-sifirlama/yeni?email=" + URLEncoder.encode(email, StandardCharsets.UTF_8)
                + "&kod=" + kod;
    }
}
