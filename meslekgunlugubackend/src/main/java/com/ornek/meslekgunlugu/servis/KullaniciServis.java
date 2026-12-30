package com.ornek.meslekgunlugu.servis;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.KullaniciOzetYanit;
import com.ornek.meslekgunlugu.dto.ProfilYanit;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.istisna.YetkisizIslemIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Takip;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import com.ornek.meslekgunlugu.repository.TakipRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KullaniciServis implements UserDetailsService {

    private final KullaniciRepository kullaniciRepository;
    private final TakipRepository takipRepository;
    private final Donusturucu donusturucu;

    public KullaniciServis(KullaniciRepository kullaniciRepository,
                           TakipRepository takipRepository,
                           Donusturucu donusturucu) {
        this.kullaniciRepository = kullaniciRepository;
        this.takipRepository = takipRepository;
        this.donusturucu = donusturucu;
    }

    public Kullanici emailIleGetir(String email) {
        Kullanici kullanici = kullaniciRepository.findByEmail(email);
        if (kullanici == null)
            throw new KayitBulunamadiIstisnasi("Kullanıcı bulunamadı");
        return kullanici;
    }

    public Kullanici izleyenGetir(String email) {
        if (email == null)
            return null;
        return emailIleGetir(email);
    }

    @Transactional(readOnly = true)
    public List<KullaniciOzetYanit> onerilenHesaplar(String email, int adet) {
        Kullanici ben = emailIleGetir(email);
        Integer meslekId = ben.getMeslek() != null ? ben.getMeslek().getId() : 0;

        List<KullaniciOzetYanit> liste = new ArrayList<>();
        for (Kullanici kullanici : kullaniciRepository.onerilenler(ben, meslekId, PageRequest.of(0, adet))) {
            liste.add(donusturucu.ozetYanit(kullanici, ben));
        }
        return liste;
    }

    public Kullanici kullaniciAdiIleGetir(String kullaniciAdi) {
        String temiz = kullaniciAdiTemizle(kullaniciAdi);
        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(temiz);
        if (kullanici == null)
            throw new KayitBulunamadiIstisnasi("Kullanıcı bulunamadı: @" + temiz);
        return kullanici;
    }

    public String kullaniciAdiTemizle(String ham) {
        if (ham == null) {
            return "";
        }
        String temiz = ham.trim();
        if (temiz.startsWith("@")) {
            temiz = temiz.substring(1);
        }
        return temiz.toLowerCase(Locale.ROOT);
    }

    public String kullaniciAdiDogrula(String ham) {
        String temiz = kullaniciAdiTemizle(ham);
        if (!temiz.matches("[a-z0-9._]{3,30}"))
            throw new GecersizIstekIstisnasi(
                    "Kullanıcı adı 3-30 karakter olmalı; yalnızca İngilizce küçük harf, rakam, nokta ve alt çizgi içerebilir");
        return temiz;
    }

    public String emailTemizle(String ham) {
        if (ham == null) {
            return "";
        }
        return ham.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public ProfilYanit profilGetir(String izleyenEmail, String kullaniciAdi) {
        Kullanici izleyen = izleyenGetir(izleyenEmail);
        Kullanici hedef = kullaniciAdiIleGetir(kullaniciAdi);
        boolean icerikGorunur = icerikGorebilirMi(izleyen, hedef);
        return donusturucu.profilYanit(hedef, izleyen, icerikGorunur);
    }

    public boolean icerikGorebilirMi(Kullanici izleyen, Kullanici hedef) {
        if (izleyen == null) {
            return !hedef.isGizliProfil();
        }
        if (hedef.getId().equals(izleyen.getId())) {
            return true;
        }
        if (!hedef.isGizliProfil()) {
            return true;
        }
        Takip takip = takipRepository.findByTakipEdenAndTakipEdilen(izleyen, hedef);
        return takip != null && Takip.DURUM_ONAYLANDI.equals(takip.getDurum());
    }

    public void icerikGorebilmeli(Kullanici izleyen, Kullanici hedef) {
        if (!icerikGorebilirMi(izleyen, hedef))
            throw new YetkisizIslemIstisnasi("Bu profil gizli; içeriğini yalnızca takipçileri görebilir");
    }

    @Override
    public UserDetails loadUserByUsername(String kimlik) {
        String temiz = kimlik == null ? "" : kimlik.trim();

        Kullanici kullanici;
        if (temiz.indexOf('@') > 0) {
            kullanici = kullaniciRepository.findByEmail(temiz.toLowerCase(Locale.ROOT));
        } else {
            String kullaniciAdi = temiz.startsWith("@") ? temiz.substring(1) : temiz;
            kullanici = kullaniciRepository.findByKullaniciAdi(kullaniciAdi.toLowerCase(Locale.ROOT));
        }
        if (kullanici == null)
            throw new UsernameNotFoundException("Kullanıcı bulunamadı");

        return User.builder()
                .username(kullanici.getEmail())
                .password(kullanici.getSifre())
                .authorities(kullanici.getRol())
                .build();
    }
}
