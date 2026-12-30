package com.ornek.meslekgunlugu.guvenlik;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtServis {

    private final SecretKey anahtar;
    private final long gecerlilikDakika;

    public JwtServis(@Value("${uygulama.jwt.gizli-anahtar}") String gizliAnahtar,
                     @Value("${uygulama.jwt.gecerlilik-dakika}") long gecerlilikDakika) {
        this.anahtar = Keys.hmacShaKeyFor(gizliAnahtar.getBytes(StandardCharsets.UTF_8));
        this.gecerlilikDakika = gecerlilikDakika;
    }

    public String tokenUret(String email) {
        Date simdi = new Date();
        Date bitis = new Date(simdi.getTime() + gecerlilikDakika * 60_000L);
        return Jwts.builder()
                .subject(email)
                .issuedAt(simdi)
                .expiration(bitis)
                .signWith(anahtar)
                .compact();
    }

    public String emailCoz(String token) {
        return Jwts.parser()
                .verifyWith(anahtar)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public long getGecerlilikSaniye() {
        return gecerlilikDakika * 60L;
    }
}
