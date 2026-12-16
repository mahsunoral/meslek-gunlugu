package com.ornek.meslekgunlugu.servis;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Service
public class DosyaServis implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(DosyaServis.class);

    private static final String ADRES_ONEKI = "/dosyalar/";

    private final Path kokKlasor;

    public DosyaServis(@Value("${uygulama.yukleme.klasor}") String klasor) {
        this.kokKlasor = Path.of(klasor).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String konum = kokKlasor.toUri().toString();
        if (!konum.endsWith("/")) {
            konum = konum + "/";
        }
        registry.addResourceHandler(ADRES_ONEKI + "**")
                .addResourceLocations(konum);
    }

    public String kaydet(MultipartFile dosya, String altKlasor) {
        if (dosya == null || dosya.isEmpty())
            throw new GecersizIstekIstisnasi("Dosya boş olamaz");

        try {
            byte[] icerik = dosya.getBytes();
            String uzanti = uzantiBul(icerik);
            if (uzanti == null)
                throw new GecersizIstekIstisnasi("Yalnızca JPEG, PNG veya WebP fotoğraf yüklenebilir");

            Path hedefKlasor = kokKlasor.resolve(altKlasor);
            Files.createDirectories(hedefKlasor);

            String dosyaAdi = UUID.randomUUID() + uzanti;
            Files.write(hedefKlasor.resolve(dosyaAdi), icerik);

            return ADRES_ONEKI + altKlasor + "/" + dosyaAdi;
        } catch (IOException e) {
            log.error("Dosya kaydedilemedi", e);
            throw new GecersizIstekIstisnasi("Dosya kaydedilemedi");
        }
    }

    public void sil(String adres) {
        if (adres == null || !adres.startsWith(ADRES_ONEKI)) {
            return;
        }
        Path dosya = kokKlasor.resolve(adres.substring(ADRES_ONEKI.length())).normalize();
        if (!dosya.startsWith(kokKlasor)) {
            return;
        }
        try {
            Files.deleteIfExists(dosya);
        } catch (IOException e) {
            log.warn("Eski dosya silinemedi: {}", dosya);
        }
    }

    private String uzantiBul(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return ".png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return ".webp";
        }
        return null;
    }
}
