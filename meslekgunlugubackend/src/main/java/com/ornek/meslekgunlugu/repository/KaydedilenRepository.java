package com.ornek.meslekgunlugu.repository;

import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kaydedilen;
import com.ornek.meslekgunlugu.model.Kullanici;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KaydedilenRepository extends JpaRepository<Kaydedilen, Integer> {

    Kaydedilen findByGunlukAndKullanici(Gunluk gunluk, Kullanici kullanici);

    boolean existsByGunlukAndKullanici(Gunluk gunluk, Kullanici kullanici);

    void deleteByGunluk(Gunluk gunluk);

    @Query(value = "select kd from Kaydedilen kd join kd.gunluk g join g.yazar k"
            + " where kd.kullanici = :ben and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR
            + " order by kd.olusturmaZamani desc",
            countQuery = "select count(kd) from Kaydedilen kd join kd.gunluk g join g.yazar k"
            + " where kd.kullanici = :ben and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR)
    Page<Kaydedilen> kaydedilenler(@Param("ben") Kullanici ben, Pageable sayfa);
}
