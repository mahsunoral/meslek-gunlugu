package com.ornek.meslekgunlugu.servis;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.MeslekYanit;
import com.ornek.meslekgunlugu.istisna.CakismaIstisnasi;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.model.Meslek;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import com.ornek.meslekgunlugu.repository.MeslekRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MeslekServis {

    private final MeslekRepository meslekRepository;
    private final KullaniciRepository kullaniciRepository;
    private final Donusturucu donusturucu;

    public MeslekServis(MeslekRepository meslekRepository,
                        KullaniciRepository kullaniciRepository,
                        Donusturucu donusturucu) {
        this.meslekRepository = meslekRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.donusturucu = donusturucu;
    }

    private static final Collator TURKCE = Collator.getInstance(Locale.forLanguageTag("tr-TR"));

    private static List<Meslek> sirala(List<Meslek> meslekler) {
        List<Meslek> sirali = new ArrayList<>(meslekler);
        sirali.sort(new Comparator<Meslek>() {
            @Override
            public int compare(Meslek a, Meslek b) {
                return TURKCE.compare(a.getAd(), b.getAd());
            }
        });
        return sirali;
    }

    public List<Meslek> tumMeslekleriGetir() {
        return sirala(meslekRepository.findAll());
    }

    public List<MeslekYanit> meslekleriAra(String ara) {
        List<Meslek> meslekler;
        if (ara == null || ara.isBlank()) {
            meslekler = meslekRepository.findAll();
        } else {
            meslekler = meslekRepository.findByAdContainingIgnoreCaseOrderByAdAsc(ara.trim());
        }
        meslekler = sirala(meslekler);

        List<MeslekYanit> yanit = new ArrayList<>();
        for (Meslek meslek : meslekler) {
            yanit.add(donusturucu.meslekYanit(meslek));
        }
        return yanit;
    }

    public Meslek idIleGetir(Integer id) {
        Meslek meslek = meslekRepository.findById(id).orElse(null);
        if (meslek == null)
            throw new KayitBulunamadiIstisnasi("Meslek bulunamadı");
        return meslek;
    }

    @Transactional
    public Meslek kaydet(Meslek meslek) {
        if (meslek.getAd() == null || meslek.getAd().isBlank())
            throw new GecersizIstekIstisnasi("Meslek adı boş olamaz");

        meslek.setAd(meslek.getAd().trim());

        Meslek ayniAdli = meslekRepository.findByAd(meslek.getAd());
        if (ayniAdli != null && !ayniAdli.getId().equals(meslek.getId()))
            throw new CakismaIstisnasi("Bu meslek zaten kayıtlı: " + meslek.getAd());

        return meslekRepository.save(meslek);
    }

    @Transactional
    public Meslek guncelle(Integer id, String yeniAd) {
        Meslek meslek = idIleGetir(id);
        meslek.setAd(yeniAd);
        return kaydet(meslek);
    }

    @Transactional
    public void sil(Integer id) {
        Meslek meslek = idIleGetir(id);

        long kullananSayisi = kullaniciRepository.countByMeslek(meslek);
        if (kullananSayisi > 0)
            throw new CakismaIstisnasi("Bu mesleği seçmiş " + kullananSayisi + " kullanıcı var; silinemez");

        meslekRepository.delete(meslek);
    }
}
