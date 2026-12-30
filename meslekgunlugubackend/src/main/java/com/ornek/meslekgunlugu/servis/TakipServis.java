package com.ornek.meslekgunlugu.servis;

import java.util.ArrayList;
import java.util.List;

import com.ornek.meslekgunlugu.dto.Donusturucu;
import com.ornek.meslekgunlugu.dto.KullaniciOzetYanit;
import com.ornek.meslekgunlugu.dto.MesajliYanit;
import com.ornek.meslekgunlugu.dto.SayfaYanit;
import com.ornek.meslekgunlugu.dto.TakipIstegiYanit;
import com.ornek.meslekgunlugu.dto.TakipYanit;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.model.Bildirim;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Takip;
import com.ornek.meslekgunlugu.repository.TakipRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TakipServis {

    private final TakipRepository takipRepository;
    private final KullaniciServis kullaniciServis;
    private final BildirimServis bildirimServis;
    private final Donusturucu donusturucu;

    public TakipServis(TakipRepository takipRepository,
                       KullaniciServis kullaniciServis,
                       BildirimServis bildirimServis,
                       Donusturucu donusturucu) {
        this.takipRepository = takipRepository;
        this.kullaniciServis = kullaniciServis;
        this.bildirimServis = bildirimServis;
        this.donusturucu = donusturucu;
    }

    @Transactional
    public TakipYanit takipEt(String email, String hedefKullaniciAdi) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Kullanici hedef = kullaniciServis.kullaniciAdiIleGetir(hedefKullaniciAdi);

        if (ben.getId().equals(hedef.getId()))
            throw new GecersizIstekIstisnasi("Kendinizi takip edemezsiniz");

        Takip takip = takipRepository.findByTakipEdenAndTakipEdilen(ben, hedef);

        if (takip == null) {
            takip = new Takip();
            takip.setTakipEden(ben);
            takip.setTakipEdilen(hedef);

            if (hedef.isGizliProfil()) {
                takip.setDurum(Takip.DURUM_BEKLIYOR);
                takipRepository.save(takip);
                bildirimServis.takipBildirimiOlustur(hedef, ben, Bildirim.TUR_TAKIP_ISTEGI);
            } else {
                takip.setDurum(Takip.DURUM_ONAYLANDI);
                takipRepository.save(takip);
                bildirimServis.takipBildirimiOlustur(hedef, ben, Bildirim.TUR_TAKIP);
            }
        }

        return takipYaniti(takip.getDurum(), hedef);
    }

    @Transactional
    public TakipYanit takiptenCik(String email, String hedefKullaniciAdi) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Kullanici hedef = kullaniciServis.kullaniciAdiIleGetir(hedefKullaniciAdi);

        Takip takip = takipRepository.findByTakipEdenAndTakipEdilen(ben, hedef);
        if (takip != null) {
            takipRepository.delete(takip);
            bildirimServis.takipBildirimleriniSil(hedef, ben);
        }

        return takipYaniti(Donusturucu.TAKIP_YOK, hedef);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<KullaniciOzetYanit> takipciler(String email, String kullaniciAdi, String ara,
                                                     int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Kullanici hedef = kullaniciServis.kullaniciAdiIleGetir(kullaniciAdi);
        kullaniciServis.icerikGorebilmeli(ben, hedef);

        Page<Takip> sonuc = takipRepository.takipcileriAra(
                hedef, Takip.DURUM_ONAYLANDI, aramaMetni(ara), SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<KullaniciOzetYanit> icerik = new ArrayList<>();
        for (Takip takip : sonuc.getContent()) {
            icerik.add(donusturucu.ozetYanit(takip.getTakipEden(), ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public SayfaYanit<KullaniciOzetYanit> takipEdilenler(String email, String kullaniciAdi, String ara,
                                                         int sayfa, int boyut) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Kullanici hedef = kullaniciServis.kullaniciAdiIleGetir(kullaniciAdi);
        kullaniciServis.icerikGorebilmeli(ben, hedef);

        Page<Takip> sonuc = takipRepository.takipEdilenleriAra(
                hedef, Takip.DURUM_ONAYLANDI, aramaMetni(ara), SayfaYanit.sayfaIstegi(sayfa, boyut));

        List<KullaniciOzetYanit> icerik = new ArrayList<>();
        for (Takip takip : sonuc.getContent()) {
            icerik.add(donusturucu.ozetYanit(takip.getTakipEdilen(), ben));
        }
        return SayfaYanit.olustur(sonuc, icerik);
    }

    @Transactional(readOnly = true)
    public List<TakipIstegiYanit> bekleyenIstekler(String email) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);

        List<Takip> bekleyenler = takipRepository
                .findByTakipEdilenAndDurumOrderByOlusturmaZamaniDesc(ben, Takip.DURUM_BEKLIYOR);

        List<TakipIstegiYanit> yanit = new ArrayList<>();
        for (Takip takip : bekleyenler) {
            TakipIstegiYanit istek = new TakipIstegiYanit();
            istek.setId(takip.getId());
            istek.setKullanici(donusturucu.ozetYanit(takip.getTakipEden(), ben));
            istek.setOlusturmaZamani(takip.getOlusturmaZamani());
            yanit.add(istek);
        }
        return yanit;
    }

    @Transactional
    public MesajliYanit istekOnayla(String email, Integer takipId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Takip takip = bekleyenIstegiGetir(ben, takipId);

        takip.setDurum(Takip.DURUM_ONAYLANDI);
        takipRepository.save(takip);
        bildirimServis.takipIsteginiOnayaCevir(ben, takip.getTakipEden());

        return new MesajliYanit("Takip isteği onaylandı");
    }

    @Transactional
    public MesajliYanit istekReddet(String email, Integer takipId) {
        Kullanici ben = kullaniciServis.emailIleGetir(email);
        Takip takip = bekleyenIstegiGetir(ben, takipId);

        takipRepository.delete(takip);
        bildirimServis.takipBildirimleriniSil(ben, takip.getTakipEden());

        return new MesajliYanit("Takip isteği reddedildi");
    }

    private Takip bekleyenIstegiGetir(Kullanici ben, Integer takipId) {
        Takip takip = takipRepository.findById(takipId).orElse(null);
        if (takip == null)
            throw new KayitBulunamadiIstisnasi("Takip isteği bulunamadı");

        if (!takip.getTakipEdilen().getId().equals(ben.getId())
                || !Takip.DURUM_BEKLIYOR.equals(takip.getDurum()))
            throw new KayitBulunamadiIstisnasi("Takip isteği bulunamadı");

        return takip;
    }

    private TakipYanit takipYaniti(String durum, Kullanici hedef) {
        TakipYanit yanit = new TakipYanit();
        yanit.setTakipDurumu(durum);
        yanit.setTakipciSayisi(takipRepository.countByTakipEdilenAndDurum(hedef, Takip.DURUM_ONAYLANDI));
        return yanit;
    }

    private String aramaMetni(String ara) {
        if (ara == null) {
            return "";
        }
        return ara.trim();
    }
}
