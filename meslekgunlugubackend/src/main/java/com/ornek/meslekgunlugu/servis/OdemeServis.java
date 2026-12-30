package com.ornek.meslekgunlugu.servis;

import com.iyzipay.Options;
import com.iyzipay.model.Address;
import com.iyzipay.model.BasketItem;
import com.iyzipay.model.BasketItemType;
import com.iyzipay.model.Buyer;
import com.iyzipay.model.CheckoutForm;
import com.iyzipay.model.CheckoutFormInitialize;
import com.iyzipay.model.Locale;
import com.iyzipay.model.Status;
import com.iyzipay.request.CreateCheckoutFormInitializeRequest;
import com.iyzipay.request.RetrieveCheckoutFormRequest;
import com.ornek.meslekgunlugu.dto.OdemeIstek;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Siparis;
import com.ornek.meslekgunlugu.model.SiparisUrun;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OdemeServis {

    private static final Logger log = LoggerFactory.getLogger(OdemeServis.class);

    private final SiparisServis siparisServis;
    private final String apiAnahtari;
    private final String gizliAnahtar;
    private final String adres;

    public OdemeServis(SiparisServis siparisServis,
                       @Value("${uygulama.iyzico.api-anahtari:}") String apiAnahtari,
                       @Value("${uygulama.iyzico.gizli-anahtar:}") String gizliAnahtar,
                       @Value("${uygulama.iyzico.adres:https://sandbox-api.iyzipay.com}") String adres) {
        this.siparisServis = siparisServis;
        this.apiAnahtari = apiAnahtari;
        this.gizliAnahtar = gizliAnahtar;
        this.adres = adres;
    }

    public String odemeFormuOlustur(Siparis siparis, OdemeIstek bilgiler, String donusAdresi, String ipAdresi) {
        if (!yapilandirildi()) {
            siparisServis.basarisizYap(siparis);
            throw new GecersizIstekIstisnasi("Ödeme altyapısı henüz yapılandırılmadığı için satın alma başlatılamadı");
        }

        Kullanici kullanici = siparis.getKullanici();
        String adSoyad = kullanici.getAdSoyad().trim();
        int bosluk = adSoyad.lastIndexOf(' ');

        Buyer alici = new Buyer();
        alici.setId(String.valueOf(kullanici.getId()));
        alici.setName(bosluk > 0 ? adSoyad.substring(0, bosluk) : adSoyad);
        alici.setSurname(bosluk > 0 ? adSoyad.substring(bosluk + 1) : adSoyad);
        alici.setIdentityNumber(bilgiler.getTcKimlikNo());
        alici.setEmail(kullanici.getEmail());
        if (bilgiler.getTelefon() != null && !bilgiler.getTelefon().isBlank())
            alici.setGsmNumber(bilgiler.getTelefon().replace(" ", ""));
        alici.setRegistrationAddress(bilgiler.getAdres());
        alici.setCity("Belirtilmedi");
        alici.setCountry("Turkey");
        alici.setIp(ipAdresi);

        Address faturaAdresi = new Address();
        faturaAdresi.setContactName(adSoyad);
        faturaAdresi.setCity("Belirtilmedi");
        faturaAdresi.setCountry("Turkey");
        faturaAdresi.setAddress(bilgiler.getAdres());

        List<BasketItem> sepet = new ArrayList<>();
        for (SiparisUrun siparisUrun : siparisServis.siparisUrunleri(siparis)) {
            BasketItem urun = new BasketItem();
            urun.setId(String.valueOf(siparisUrun.getId()));
            urun.setName(siparisUrun.getUrunAdi());
            urun.setCategory1("Üyelik");
            urun.setItemType(BasketItemType.VIRTUAL.name());
            urun.setPrice(siparisUrun.getAraToplam());
            sepet.add(urun);
        }

        CreateCheckoutFormInitializeRequest istek = new CreateCheckoutFormInitializeRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setConversationId(String.valueOf(siparis.getId()));
        istek.setBasketId(String.valueOf(siparis.getId()));
        istek.setPrice(siparis.getToplamTutar());
        istek.setPaidPrice(siparis.getToplamTutar());
        istek.setCurrency("TRY");
        istek.setPaymentGroup("PRODUCT");
        istek.setCallbackUrl(donusAdresi);
        istek.setEnabledInstallments(List.of(1));
        istek.setBuyer(alici);
        istek.setBillingAddress(faturaAdresi);
        istek.setBasketItems(sepet);

        CheckoutFormInitialize form = null;
        try {
            form = CheckoutFormInitialize.create(istek, ayarlar());
        } catch (RuntimeException e) {
            log.error("iyzico odeme formu baslatilamadi", e);
        }
        if (form == null || !Status.SUCCESS.getValue().equals(form.getStatus())) {
            siparisServis.basarisizYap(siparis);
            if (form == null || form.getErrorMessage() == null)
                throw new GecersizIstekIstisnasi("Ödeme başlatılamadı, lütfen daha sonra tekrar dene");
            log.warn("iyzico odeme formu reddedildi: {} {}", form.getErrorCode(), form.getErrorMessage());
            throw new GecersizIstekIstisnasi("Ödeme başlatılamadı: " + form.getErrorMessage());
        }
        siparisServis.tokenKaydet(siparis, form.getToken());
        return form.getCheckoutFormContent();
    }

    public boolean odemeyiDogrula(String token) {
        if (token == null || token.isBlank() || !yapilandirildi())
            return false;
        Siparis siparis = siparisServis.tokenIleGetir(token);
        if (siparis == null)
            return false;
        if (Siparis.ODENDI.equals(siparis.getDurum()))
            return true;

        RetrieveCheckoutFormRequest istek = new RetrieveCheckoutFormRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setToken(token);

        CheckoutForm odeme;
        try {
            odeme = CheckoutForm.retrieve(istek, ayarlar());
        } catch (RuntimeException e) {
            log.error("iyzico odeme sonucu alinamadi", e);
            return false;
        }
        boolean basarili = Status.SUCCESS.getValue().equals(odeme.getStatus())
                && "SUCCESS".equals(odeme.getPaymentStatus())
                && odeme.verifySignature(gizliAnahtar)
                && String.valueOf(siparis.getId()).equals(odeme.getBasketId())
                && odeme.getPaidPrice() != null
                && odeme.getPaidPrice().compareTo(siparis.getToplamTutar()) >= 0;
        if (basarili) {
            siparisServis.tamamla(siparis.getId());
        } else {
            log.warn("iyzico odemesi onaylanmadi: {} {}", odeme.getErrorCode(), odeme.getErrorMessage());
            siparisServis.basarisizYap(siparis);
        }
        return basarili;
    }

    private boolean yapilandirildi() {
        return !apiAnahtari.isBlank() && !gizliAnahtar.isBlank();
    }

    private Options ayarlar() {
        Options ayarlar = new Options();
        ayarlar.setApiKey(apiAnahtari);
        ayarlar.setSecretKey(gizliAnahtar);
        ayarlar.setBaseUrl(adres);
        return ayarlar;
    }
}
