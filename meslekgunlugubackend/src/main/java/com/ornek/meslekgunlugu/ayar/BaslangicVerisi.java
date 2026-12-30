package com.ornek.meslekgunlugu.ayar;

import java.util.List;

import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.KullaniciAyar;
import com.ornek.meslekgunlugu.model.Meslek;
import com.ornek.meslekgunlugu.repository.KullaniciAyarRepository;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import com.ornek.meslekgunlugu.repository.MeslekRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BaslangicVerisi implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BaslangicVerisi.class);

    private static final List<String> MESLEKLER = List.of(
            "Yazılım Mühendisi",
            "Hekim",
            "Cerrah",
            "Diş Hekimi",
            "Eczacı",
            "Hemşire",
            "Veteriner",
            "Veri Bilimcisi",
            "Siber Güvenlik Analisti",
            "Makine Mühendisi",
            "İnşaat Mühendisi",
            "Elektrik Mühendisi",
            "Havacılık Mühendisi",
            "Kimya Mühendisi",
            "Endüstri Mühendisi",
            "Mimar",
            "Avukat",
            "Hakim",
            "Savcı",
            "Muhasebeci",
            "Finans Analisti",
            "Bankacı",
            "Ekonomist",
            "İnsan Kaynakları Yöneticisi",
            "Pazarlamacı",
            "Proje Yöneticisi",
            "Akademisyen",
            "Öğretmen",
            "Bilim İnsanı",
            "Diplomat",
            "Psikolog",
            "Psikiyatrist",
            "Fizyoterapist",
            "Diyetisyen",
            "Biyolog",
            "Çevre Bilimcisi",
            "Şehir Plancısı",
            "Pilot",
            "Hava Trafik Kontrolörü",
            "Kaptan",
            "Lojistikçi",
            "Gazeteci",
            "Çevirmen",
            "Halkla İlişkiler Uzmanı",
            "Sistem Yöneticisi",
            "Veritabanı Yöneticisi",
            "Ziraat Mühendisi",
            "Grafik Tasarımcı",
            "Aşçı",
            "İç Mimar",
            "Ebe",
            "Radyolog",
            "Anesteziyolog",
            "Patolog",
            "Dermatolog",
            "Pediatrist",
            "Kardiyolog",
            "Nörolog",
            "Ürolog",
            "Jinekolog",
            "Ortopedist",
            "Odyolog",
            "Optisyen",
            "Paramedik",
            "Elektronik Mühendisi",
            "Bilgisayar Mühendisi",
            "Uzay Mühendisi",
            "Gıda Mühendisi",
            "Çevre Mühendisi",
            "Biyomedikal Mühendisi",
            "Mekatronik Mühendisi",
            "Metalürji Mühendisi",
            "Malzeme Mühendisi",
            "Petrol Mühendisi",
            "Maden Mühendisi",
            "Harita Mühendisi",
            "Gemi İnşaatı Mühendisi",
            "Ağ Yöneticisi",
            "Yapay Zeka Mühendisi",
            "Oyun Geliştirici",
            "Web Geliştirici",
            "Mobil Uygulama Geliştirici",
            "Noter",
            "Mali Müşavir",
            "Aktüer",
            "Denetçi",
            "Borsa Brokerı",
            "Satış Temsilcisi",
            "Gümrük Müşaviri",
            "Emlak Danışmanı",
            "Sigortacı",
            "Müfettiş",
            "Girişimci",
            "Yönetim Danışmanı",
            "İstatistikçi",
            "Vergi Müfettişi",
            "Fizikçi",
            "Kimyager",
            "Genetikçi",
            "Astronom",
            "Matematikçi",
            "Tarihçi",
            "Arkeolog",
            "Sosyolog",
            "Antropolog",
            "Felsefeci",
            "Coğrafyacı",
            "Jeolog",
            "Meteorolog",
            "Botanikçi",
            "Zoolog",
            "Kütüphaneci",
            "Arşivci",
            "Okul Müdürü",
            "Peyzaj Mimarı",
            "Endüstriyel Tasarımcı",
            "Moda Tasarımcısı",
            "Tekstil Tasarımcısı",
            "Takı Tasarımcısı",
            "Fotoğrafçı",
            "Yönetmen",
            "Senarist",
            "Oyuncu",
            "Müzisyen",
            "Besteci",
            "Yazar",
            "Editör",
            "Spiker",
            "Sunucu",
            "Animatör",
            "İllüstratör",
            "Ses Mühendisi",
            "Kurgucu",
            "Kameraman",
            "Sanat Yönetmeni",
            "Koreograf",
            "Heykeltıraş",
            "Ressam",
            "Kabin Memuru",
            "Uçak Teknisyeni",
            "Makine Zabiti",
            "Güverte Zabiti",
            "Gemi Brokerı",
            "Makinist",
            "Kondüktör",
            "Şoför",
            "Kurye",
            "Fırıncı",
            "Pastacı",
            "Barmen",
            "Barista",
            "Garson",
            "Otel Yöneticisi",
            "Tur Rehberi",
            "Kuaför",
            "Berber",
            "Güzellik Uzmanı",
            "Terzi",
            "Marangoz",
            "Tesisatçı",
            "Elektrikçi",
            "Kaynakçı",
            "Torna Tesviyeci",
            "Boyacı",
            "İnşaat Ustası",
            "Çilingir",
            "Saatçi",
            "Kuyumcu",
            "Çiçekçi",
            "Kasap",
            "Manav",
            "Bahçıvan",
            "Polis",
            "Asker",
            "İtfaiyeci",
            "Zabıta",
            "Gardiyan",
            "Gümrük Memuru",
            "Sahil Güvenlik",
            "İstihbarat Uzmanı",
            "Kaymakam",
            "Vali",
            "Konsolos",
            "Sosyal Hizmet Uzmanı",
            "Cankurtaran",
            "Sporcu",
            "Antrenör",
            "Hakem",
            "Dedektif",
            "Çiftçi",
            "Ormancı",
            "Balıkçı",
            "Madenci",
            "Din Adamı",
            "Odyometrist",
            "Acil Tıp Teknisyeni",
            "Siyasetçi",
            "Vinç Operatörü",
            "Gümrük Müşavir Yardımcısı",
            "Güvenlik Görevlisi"
    );

    private final MeslekRepository meslekRepository;
    private final KullaniciRepository kullaniciRepository;
    private final KullaniciAyarRepository kullaniciAyarRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminSifre;

    private final JdbcTemplate jdbcTemplate;

    public BaslangicVerisi(JdbcTemplate jdbcTemplate,
                           MeslekRepository meslekRepository,
                           KullaniciRepository kullaniciRepository,
                           KullaniciAyarRepository kullaniciAyarRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${uygulama.admin.email}") String adminEmail,
                           @Value("${uygulama.admin.sifre}") String adminSifre) {
        this.jdbcTemplate = jdbcTemplate;
        this.meslekRepository = meslekRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.kullaniciAyarRepository = kullaniciAyarRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminSifre = adminSifre;
    }

    @Override
    @Transactional
    public void run(String... args) {
        jdbcTemplate.execute("ALTER TABLE gunluk MODIFY icerik VARCHAR(10000) NOT NULL");
        meslekleriTamamla();

        if (!kullaniciRepository.existsByRol(Kullanici.ROL_ADMIN)) {
            Kullanici admin = new Kullanici();
            admin.setAdSoyad("Yönetici");
            admin.setKullaniciAdi("admin");
            admin.setEmail(adminEmail);
            admin.setSifre(passwordEncoder.encode(adminSifre));
            admin.setRol(Kullanici.ROL_ADMIN);
            admin = kullaniciRepository.save(admin);

            KullaniciAyar ayar = new KullaniciAyar();
            ayar.setKullanici(admin);
            kullaniciAyarRepository.save(ayar);

            log.info("Baslangic verisi: yonetici hesabi olusturuldu ({})", adminEmail);
        }
    }

    private void meslekleriTamamla() {
        int eklenen = 0;
        for (String ad : MESLEKLER) {
            if (meslekRepository.findByAd(ad) == null) {
                Meslek meslek = new Meslek();
                meslek.setAd(ad);
                meslekRepository.save(meslek);
                eklenen++;
            }
        }
        if (eklenen > 0)
            log.info("Baslangic verisi: {} meslek eklendi", eklenen);
    }
}
