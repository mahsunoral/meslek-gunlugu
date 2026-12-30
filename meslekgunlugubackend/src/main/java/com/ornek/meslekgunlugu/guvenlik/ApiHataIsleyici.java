package com.ornek.meslekgunlugu.guvenlik;

import java.io.IOException;

import com.ornek.meslekgunlugu.istisna.HataYaniti;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ApiHataIsleyici implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    public ApiHataIsleyici(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(HttpServletRequest istek, HttpServletResponse yanit, AuthenticationException istisna)
            throws IOException {
        yaz(istek, yanit, HttpStatus.UNAUTHORIZED, "Bu işlem için giriş yapmalısınız");
    }

    @Override
    public void handle(HttpServletRequest istek, HttpServletResponse yanit, AccessDeniedException istisna)
            throws IOException {
        yaz(istek, yanit, HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz yok");
    }

    private void yaz(HttpServletRequest istek, HttpServletResponse yanit, HttpStatus durum, String mesaj)
            throws IOException {
        HataYaniti govde = new HataYaniti(durum.value(), durum.getReasonPhrase(), mesaj, istek.getRequestURI());
        yanit.setStatus(durum.value());
        yanit.setContentType(MediaType.APPLICATION_JSON_VALUE);
        yanit.setCharacterEncoding("UTF-8");
        jsonMapper.writeValue(yanit.getOutputStream(), govde);
    }
}
