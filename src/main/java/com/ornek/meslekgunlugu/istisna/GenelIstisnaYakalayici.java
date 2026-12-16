package com.ornek.meslekgunlugu.istisna;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice(annotations = RestController.class)
public class GenelIstisnaYakalayici {

    private static final Logger log = LoggerFactory.getLogger(GenelIstisnaYakalayici.class);

    @ExceptionHandler(KayitBulunamadiIstisnasi.class)
    public ResponseEntity<HataYaniti> kayitBulunamadi(KayitBulunamadiIstisnasi istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.NOT_FOUND, istisna.getMessage(), istek);
    }

    @ExceptionHandler(GecersizIstekIstisnasi.class)
    public ResponseEntity<HataYaniti> gecersizIstek(GecersizIstekIstisnasi istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.BAD_REQUEST, istisna.getMessage(), istek);
    }

    @ExceptionHandler(KimlikDogrulamaIstisnasi.class)
    public ResponseEntity<HataYaniti> kimlikDogrulama(KimlikDogrulamaIstisnasi istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.UNAUTHORIZED, istisna.getMessage(), istek);
    }

    @ExceptionHandler(YetkisizIslemIstisnasi.class)
    public ResponseEntity<HataYaniti> yetkisizIslem(YetkisizIslemIstisnasi istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.FORBIDDEN, istisna.getMessage(), istek);
    }

    @ExceptionHandler(CakismaIstisnasi.class)
    public ResponseEntity<HataYaniti> cakisma(CakismaIstisnasi istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.CONFLICT, istisna.getMessage(), istek);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<HataYaniti> dogrulamaHatasi(MethodArgumentNotValidException istisna, HttpServletRequest istek) {
        Map<String, String> alanHatalari = new LinkedHashMap<>();
        for (FieldError alanHatasi : istisna.getBindingResult().getFieldErrors()) {
            alanHatalari.putIfAbsent(alanHatasi.getField(), alanHatasi.getDefaultMessage());
        }
        HataYaniti govde = new HataYaniti(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Gönderilen bilgiler geçersiz", istek.getRequestURI());
        govde.setAlanHatalari(alanHatalari);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(govde);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<HataYaniti> govdeOkunamadi(HttpMessageNotReadableException istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.BAD_REQUEST, "İstek gövdesi okunamadı; JSON biçimini kontrol edin", istek);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<HataYaniti> parametreTuruHatali(MethodArgumentTypeMismatchException istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.BAD_REQUEST, "'" + istisna.getName() + "' parametresinin değeri geçersiz", istek);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<HataYaniti> dosyaCokBuyuk(MaxUploadSizeExceededException istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.CONTENT_TOO_LARGE, "Dosya boyutu sınırı aşıldı", istek);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<HataYaniti> veriButunlugu(DataIntegrityViolationException istisna, HttpServletRequest istek) {
        return yanit(HttpStatus.CONFLICT, "İşlem mevcut bir kayıtla çakışıyor", istek);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<HataYaniti> beklenmeyenHata(Exception istisna, HttpServletRequest istek) {
        if (istisna instanceof ErrorResponse) {
            HttpStatusCode kod = ((ErrorResponse) istisna).getStatusCode();
            HttpStatus durum = HttpStatus.resolve(kod.value());
            String aciklama = durum != null ? durum.getReasonPhrase() : "Hata";
            HataYaniti govde = new HataYaniti(kod.value(), aciklama, "İstek işlenemedi", istek.getRequestURI());
            return ResponseEntity.status(kod).body(govde);
        }
        log.error("Beklenmeyen hata: {} {}", istek.getMethod(), istek.getRequestURI(), istisna);
        return yanit(HttpStatus.INTERNAL_SERVER_ERROR, "Sunucuda beklenmeyen bir hata oluştu", istek);
    }

    private ResponseEntity<HataYaniti> yanit(HttpStatus durum, String mesaj, HttpServletRequest istek) {
        HataYaniti govde = new HataYaniti(durum.value(), durum.getReasonPhrase(), mesaj, istek.getRequestURI());
        return ResponseEntity.status(durum).body(govde);
    }
}
