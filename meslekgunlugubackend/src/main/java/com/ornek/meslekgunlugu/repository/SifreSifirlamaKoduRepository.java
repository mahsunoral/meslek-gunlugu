package com.ornek.meslekgunlugu.repository;

import java.util.List;

import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.SifreSifirlamaKodu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SifreSifirlamaKoduRepository extends JpaRepository<SifreSifirlamaKodu, Integer> {

    SifreSifirlamaKodu findFirstByKullaniciAndKullanildiFalseOrderByOlusturmaZamaniDesc(Kullanici kullanici);

    List<SifreSifirlamaKodu> findByKullaniciAndKullanildiFalse(Kullanici kullanici);
}
