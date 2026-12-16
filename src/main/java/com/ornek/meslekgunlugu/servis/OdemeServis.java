package com.ornek.meslekgunlugu.servis;

import com.iyzipay.Options;
import com.iyzipay.model.Address;
import com.iyzipay.model.BasketItem;
import com.iyzipay.model.BasketItemType;
import com.iyzipay.model.Buyer;
import com.iyzipay.model.CheckoutForm;
import com.iyzipay.model.CheckoutFormInitialize;
import com.iyzipay.model.Currency;
import com.iyzipay.model.Locale;
import com.iyzipay.model.PaymentGroup;
import com.iyzipay.request.CreateCheckoutFormInitializeRequest;
import com.iyzipay.request.RetrieveCheckoutFormRequest;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.repository.KullaniciRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OdemeServis {

    private static final Logger log = LoggerFactory.getLogger(OdemeServis.class);
    private static final String SEPET_ON_EKI = "PREMIUM-";

    private final KullaniciRepository kullaniciRepository;
    private final KullaniciServis kullaniciServis;
    private final String apiAnahtari;
    private final String gizliAnahtar;
    private final String adres;
    private final BigDecimal premiumFiyati;

    public OdemeServis(KullaniciRepository kullaniciRepository,
                       KullaniciServis kullaniciServis,
                       @Value("${uygulama.iyzico.api-anahtari:}") String apiAnahtari,
                       @Value("${uygulama.iyzico.gizli-anahtar:}") String gizliAnahtar,
                       @Value("${uygulama.iyzico.adres:https://sandbox-api.iyzipay.com}") String adres,
                       @Value("${uygulama.premium.fiyat:100}") BigDecimal premiumFiyati) {
        this.kullaniciRepository = kullaniciRepository;
        this.kullaniciServis = kullaniciServis;
        this.apiAnahtari = apiAnahtari;
        this.gizliAnahtar = gizliAnahtar;
        this.adres = adres;
        this.premiumFiyati = premiumFiyati;
    }

    public BigDecimal getPremiumFiyati() {
        return premiumFiyati;
    }

    @Transactional(readOnly = true)
    public String premiumOdemeBaslat(String email, String tcKimlikNo, String telefon, String adresBilgisi,
                                     String sehir, String donusAdresi, String ipAdresi) {
        Kullanici kullanici = kullaniciServis.emailIleGetir(email);
        if (kullanici.isPremium())
            throw new GecersizIstekIstisnasi("Hesabın zaten Premium");

        tcKimlikNo = temizle(tcKimlikNo);
        telefon = temizle(telefon);
        adresBilgisi = temizle(adresBilgisi);
        sehir = temizle(sehir);
        if (tcKimlikNo == null || !tcKimlikNo.matches("[1-9][0-9]{10}"))
            throw new GecersizIstekIstisnasi("TC kimlik numarası 11 haneli olmalı");
        if (telefon != null && !telefon.matches("\\+?[0-9 ]{10,15}"))
            throw new GecersizIstekIstisnasi("Telefon numarası geçersiz");
        if (adresBilgisi == null || adresBilgisi.length() > 200)
            throw new GecersizIstekIstisnasi("Adres boş olamaz ve en fazla 200 karakter olabilir");
        if (sehir == null || sehir.length() > 50)
            throw new GecersizIstekIstisnasi("Şehir boş olamaz ve en fazla 50 karakter olabilir");
        if (!yapilandirildi())
            throw new GecersizIstekIstisnasi("Ödeme altyapısı henüz yapılandırılmadığı için satın alma başlatılamadı");

        String adSoyad = kullanici.getAdSoyad().trim();
        int bosluk = adSoyad.lastIndexOf(' ');
        String ad = bosluk > 0 ? adSoyad.substring(0, bosluk) : adSoyad;
        String soyad = bosluk > 0 ? adSoyad.substring(bosluk + 1) : adSoyad;

        Buyer alici = new Buyer();
        alici.setId(String.valueOf(kullanici.getId()));
        alici.setName(ad);
        alici.setSurname(soyad);
        alici.setIdentityNumber(tcKimlikNo);
        alici.setEmail(kullanici.getEmail());
        alici.setGsmNumber(telefon == null ? null : telefon.replace(" ", ""));
        alici.setRegistrationAddress(adresBilgisi);
        alici.setCity(sehir);
        alici.setCountry("Turkey");
        alici.setIp(ipAdresi);

        Address faturaAdresi = new Address();
        faturaAdresi.setContactName(adSoyad);
        faturaAdresi.setCity(sehir);
        faturaAdresi.setCountry("Turkey");
        faturaAdresi.setAddress(adresBilgisi);

        BasketItem urun = new BasketItem();
        urun.setId("PREMIUM");
        urun.setName("Meslek Günlüğü Premium");
        urun.setCategory1("Üyelik");
        urun.setItemType(BasketItemType.VIRTUAL.name());
        urun.setPrice(premiumFiyati);

        CreateCheckoutFormInitializeRequest istek = new CreateCheckoutFormInitializeRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setConversationId(UUID.randomUUID().toString());
        istek.setPrice(premiumFiyati);
        istek.setPaidPrice(premiumFiyati);
        istek.setCurrency(Currency.TRY.name());
        istek.setBasketId(SEPET_ON_EKI + kullanici.getId());
        istek.setPaymentGroup(PaymentGroup.PRODUCT.name());
        istek.setCallbackUrl(donusAdresi);
        istek.setEnabledInstallments(List.of(1));
        istek.setBuyer(alici);
        istek.setBillingAddress(faturaAdresi);
        istek.setBasketItems(List.of(urun));

        CheckoutFormInitialize sonuc;
        try {
            sonuc = CheckoutFormInitialize.create(istek, ayarlar());
        } catch (RuntimeException e) {
            log.error("iyzico odeme formu baslatilamadi", e);
            throw new GecersizIstekIstisnasi("Ödeme sistemine şu anda ulaşılamıyor, lütfen daha sonra tekrar dene");
        }
        if (!"success".equals(sonuc.getStatus()) || sonuc.getPaymentPageUrl() == null) {
            log.warn("iyzico odeme formu reddedildi: {} {}", sonuc.getErrorCode(), sonuc.getErrorMessage());
            throw new GecersizIstekIstisnasi(sonuc.getErrorMessage() == null
                    ? "Ödeme başlatılamadı"
                    : "Ödeme başlatılamadı: " + sonuc.getErrorMessage());
        }
        return sonuc.getPaymentPageUrl();
    }

    @Transactional
    public boolean premiumOdemeTamamla(String token) {
        token = temizle(token);
        if (token == null || !yapilandirildi())
            return false;

        RetrieveCheckoutFormRequest istek = new RetrieveCheckoutFormRequest();
        istek.setLocale(Locale.TR.getValue());
        istek.setConversationId(UUID.randomUUID().toString());
        istek.setToken(token);

        CheckoutForm odeme;
        try {
            odeme = CheckoutForm.retrieve(istek, ayarlar());
        } catch (RuntimeException e) {
            log.error("iyzico odeme sonucu alinamadi", e);
            return false;
        }
        if (!"success".equals(odeme.getStatus()) || !"SUCCESS".equals(odeme.getPaymentStatus())) {
            log.warn("iyzico odemesi basarisiz: {} {}", odeme.getErrorCode(), odeme.getErrorMessage());
            return false;
        }
        if (!odeme.verifySignature(gizliAnahtar)) {
            log.warn("iyzico odeme imzasi dogrulanamadi");
            return false;
        }
        if (odeme.getPaidPrice() == null || odeme.getPaidPrice().compareTo(premiumFiyati) < 0
                || odeme.getBasketId() == null || !odeme.getBasketId().startsWith(SEPET_ON_EKI))
            return false;

        Integer kullaniciId;
        try {
            kullaniciId = Integer.valueOf(odeme.getBasketId().substring(SEPET_ON_EKI.length()));
        } catch (NumberFormatException e) {
            return false;
        }
        Kullanici kullanici = kullaniciRepository.findById(kullaniciId).orElse(null);
        if (kullanici == null)
            return false;
        if (!kullanici.isPremium()) {
            kullanici.setPremium(true);
            kullaniciRepository.save(kullanici);
        }
        return true;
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

    private String temizle(String deger) {
        if (deger == null || deger.isBlank())
            return null;
        return deger.trim();
    }
}
