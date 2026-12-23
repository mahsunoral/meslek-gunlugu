package com.ornek.meslekgunlugu.guvenlik;

import java.io.IOException;

import com.ornek.meslekgunlugu.servis.KullaniciServis;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtFiltre extends OncePerRequestFilter {

    private static final String ONEK = "Bearer ";

    private final JwtServis jwtServis;
    private final KullaniciServis kullaniciServis;

    public JwtFiltre(JwtServis jwtServis, KullaniciServis kullaniciServis) {
        this.jwtServis = jwtServis;
        this.kullaniciServis = kullaniciServis;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest istek, HttpServletResponse yanit, FilterChain zincir)
            throws ServletException, IOException {

        String baslik = istek.getHeader("Authorization");

        if (baslik != null && baslik.startsWith(ONEK)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = baslik.substring(ONEK.length());
            try {
                String email = jwtServis.emailCoz(token);
                UserDetails kullanici = kullaniciServis.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken kimlik =
                        new UsernamePasswordAuthenticationToken(kullanici, null, kullanici.getAuthorities());
                kimlik.setDetails(new WebAuthenticationDetailsSource().buildDetails(istek));
                SecurityContextHolder.getContext().setAuthentication(kimlik);
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
                SecurityContextHolder.clearContext();
            }
        }

        zincir.doFilter(istek, yanit);
    }
}
