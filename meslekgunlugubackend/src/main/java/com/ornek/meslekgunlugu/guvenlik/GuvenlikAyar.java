package com.ornek.meslekgunlugu.guvenlik;

import com.ornek.meslekgunlugu.servis.KullaniciServis;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class GuvenlikAyar {

    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http,
                                              JwtServis jwtServis,
                                              KullaniciServis kullaniciServis,
                                              ApiHataIsleyici apiHataIsleyici) throws Exception {
        http.securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(oturum -> oturum.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(yetki -> yetki
                .requestMatchers("/api/kimlik/**").permitAll()
                .requestMatchers(HttpMethod.GET,
                        "/api/meslekler",
                        "/api/arama/gunlukler",
                        "/api/arama/kullanicilar",
                        "/api/gunlukler/{id:[0-9]+}",
                        "/api/gunlukler/{id:[0-9]+}/yorumlar",
                        "/api/kullanicilar/{kullaniciAdi}",
                        "/api/kullanicilar/{kullaniciAdi}/gunlukler",
                        "/api/kullanicilar/{kullaniciAdi}/yorumlar",
                        "/api/kullanicilar/{kullaniciAdi}/yeniden-paylasimlar"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .exceptionHandling(hata -> hata
                .authenticationEntryPoint(apiHataIsleyici)
                .accessDeniedHandler(apiHataIsleyici)
            )
            .addFilterBefore(new JwtFiltre(jwtServis, kullaniciServis),
                    UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain panelFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/admin/**", "/actuator/**")
            .authorizeHttpRequests(yetki -> yetki
                .requestMatchers("/admin/giris", "/actuator/health").permitAll()
                .anyRequest().hasRole("ADMIN")
            )
            .formLogin(form -> form
                    .loginPage("/admin/giris")
                    .usernameParameter("email")
                    .defaultSuccessUrl("/admin", true)
                    .failureUrl("/admin/giris?hata")
                    .permitAll()
            )
            .logout(logout -> logout
                    .logoutUrl("/admin/cikis")
                    .logoutSuccessUrl("/admin/giris?cikis")
                    .permitAll()
            );
        return http.build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/odeme/sonuc"))
            .authorizeHttpRequests(yetki -> yetki
                .requestMatchers(HttpMethod.GET, "/gunluk/yeni").authenticated()
                .requestMatchers(HttpMethod.GET, "/", "/kesfet", "/arama", "/arama/oneriler", "/kullanici/*", "/gunluk/*").permitAll()
                .requestMatchers(
                        "/giris",
                        "/kayit",
                        "/meslek-sec",
                        "/sifre-sifirlama",
                        "/sifre-sifirlama/**",
                        "/odeme/sonuc",
                        "/css/**",
                        "/js/**",
                        "/fonts/**",
                        "/img/**",
                        "/favicon.ico",
                        "/dosyalar/**",
                        "/ws",
                        "/error"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                    .loginPage("/giris")
                    .usernameParameter("kimlik")
                    .passwordParameter("sifre")
                    .defaultSuccessUrl("/", true)
                    .failureUrl("/giris?hata")
                    .permitAll()
            )
            .logout(logout -> logout
                    .logoutUrl("/cikis")
                    .logoutSuccessUrl("/giris?cikis")
                    .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration yapilandirma) throws Exception {
        return yapilandirma.getAuthenticationManager();
    }
}
