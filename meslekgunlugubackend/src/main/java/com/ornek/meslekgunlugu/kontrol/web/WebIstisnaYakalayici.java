package com.ornek.meslekgunlugu.kontrol.web;

import java.util.HashMap;
import java.util.Map;

import com.ornek.meslekgunlugu.istisna.CakismaIstisnasi;
import com.ornek.meslekgunlugu.istisna.GecersizIstekIstisnasi;
import com.ornek.meslekgunlugu.istisna.KayitBulunamadiIstisnasi;
import com.ornek.meslekgunlugu.istisna.KimlikDogrulamaIstisnasi;
import com.ornek.meslekgunlugu.istisna.YetkisizIslemIstisnasi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice(basePackages = "com.ornek.meslekgunlugu.kontrol.web")
public class WebIstisnaYakalayici implements ErrorViewResolver {

    private static final Logger log = LoggerFactory.getLogger(WebIstisnaYakalayici.class);

    private final WebOrtakModel ortakModel;

    public WebIstisnaYakalayici(WebOrtakModel ortakModel) {
        this.ortakModel = ortakModel;
    }

    @ExceptionHandler({GecersizIstekIstisnasi.class, CakismaIstisnasi.class, KimlikDogrulamaIstisnasi.class})
    public String gecersizIstek(RuntimeException istisna, HttpServletRequest istek, HttpServletResponse yanit,
                                RedirectAttributes yonlendirme, Model model) {
        if ("POST".equalsIgnoreCase(istek.getMethod())) {
            yonlendirme.addFlashAttribute("hata", istisna.getMessage());
            return ortakModel.geri(istek, null, "/");
        }
        return hataSayfasi(istek, yanit, model, HttpStatus.BAD_REQUEST, istisna.getMessage());
    }

    @ExceptionHandler(KayitBulunamadiIstisnasi.class)
    public String bulunamadi(KayitBulunamadiIstisnasi istisna, HttpServletRequest istek, HttpServletResponse yanit,
                             Model model) {
        return hataSayfasi(istek, yanit, model, HttpStatus.NOT_FOUND, istisna.getMessage());
    }

    @ExceptionHandler(YetkisizIslemIstisnasi.class)
    public String yetkisiz(YetkisizIslemIstisnasi istisna, HttpServletRequest istek, HttpServletResponse yanit,
                           RedirectAttributes yonlendirme, Model model) {
        if ("POST".equalsIgnoreCase(istek.getMethod())) {
            yonlendirme.addFlashAttribute("hata", istisna.getMessage());
            return ortakModel.geri(istek, null, "/");
        }
        return hataSayfasi(istek, yanit, model, HttpStatus.FORBIDDEN, istisna.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String hataliAdres(HttpServletRequest istek, HttpServletResponse yanit, Model model) {
        return hataSayfasi(istek, yanit, model, HttpStatus.NOT_FOUND, "Aradığın sayfa bulunamadı");
    }

    @ExceptionHandler(Exception.class)
    public String beklenmeyen(Exception istisna, HttpServletRequest istek, HttpServletResponse yanit, Model model) {
        log.error("Web sayfasinda beklenmeyen hata", istisna);
        return hataSayfasi(istek, yanit, model, HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen bir hata oluştu");
    }

    private String hataSayfasi(HttpServletRequest istek, HttpServletResponse yanit, Model model, HttpStatus durum,
                               String mesaj) {
        yanit.setStatus(durum.value());
        ortakModel.doldur(istek.getUserPrincipal() == null ? null : istek.getUserPrincipal().getName(), model.asMap());
        model.addAttribute("durum", durum.value());
        model.addAttribute("mesaj", mesaj);
        return "uygulama/hata";
    }

    @Override
    public ModelAndView resolveErrorView(HttpServletRequest istek, HttpStatus durum, Map<String, Object> hataBilgisi) {
        Map<String, Object> model = new HashMap<>();
        Authentication kimlik = SecurityContextHolder.getContext().getAuthentication();
        String email = null;
        if (kimlik != null && kimlik.isAuthenticated() && !(kimlik instanceof AnonymousAuthenticationToken))
            email = kimlik.getName();
        ortakModel.doldur(email, model);
        model.put("durum", durum.value());
        model.put("mesaj", durum == HttpStatus.NOT_FOUND ? "Aradığın sayfa bulunamadı" : "Beklenmeyen bir hata oluştu");
        return new ModelAndView("uygulama/hata", model, durum);
    }
}
