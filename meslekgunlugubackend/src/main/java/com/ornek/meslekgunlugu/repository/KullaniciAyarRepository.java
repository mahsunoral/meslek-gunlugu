package com.ornek.meslekgunlugu.repository;

import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.KullaniciAyar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KullaniciAyarRepository extends JpaRepository<KullaniciAyar, Integer> {

    KullaniciAyar findByKullanici(Kullanici kullanici);
}
