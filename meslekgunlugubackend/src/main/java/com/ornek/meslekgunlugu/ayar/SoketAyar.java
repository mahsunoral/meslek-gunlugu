package com.ornek.meslekgunlugu.ayar;

import com.ornek.meslekgunlugu.guvenlik.JwtServis;
import com.ornek.meslekgunlugu.servis.KullaniciServis;
import io.jsonwebtoken.JwtException;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class SoketAyar implements WebSocketMessageBrokerConfigurer, ChannelInterceptor {

    private static final String ONEK = "Bearer ";

    private final JwtServis jwtServis;
    private final KullaniciServis kullaniciServis;

    public SoketAyar(JwtServis jwtServis, KullaniciServis kullaniciServis) {
        this.jwtServis = jwtServis;
        this.kullaniciServis = kullaniciServis;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/queue");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(this);
    }

    @Override
    public Message<?> preSend(Message<?> mesaj, MessageChannel kanal) {
        StompHeaderAccessor erisim = MessageHeaderAccessor.getAccessor(mesaj, StompHeaderAccessor.class);

        if (erisim != null && StompCommand.CONNECT.equals(erisim.getCommand())) {
            String baslik = erisim.getFirstNativeHeader("Authorization");
            if (baslik == null || !baslik.startsWith(ONEK)) {
                if (erisim.getUser() != null)
                    return mesaj;
                throw new MessagingException("WebSocket baglantisi icin token gerekli");
            }

            try {
                String email = jwtServis.emailCoz(baslik.substring(ONEK.length()));
                UserDetails kullanici = kullaniciServis.loadUserByUsername(email);

                erisim.setUser(new UsernamePasswordAuthenticationToken(
                        kullanici, null, kullanici.getAuthorities()));
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
                throw new MessagingException("WebSocket baglantisi icin token gecersiz");
            }
        }
        return mesaj;
    }
}
