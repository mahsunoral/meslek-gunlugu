package com.ornek.meslekgunlugu.repository;

import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Takdir;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TakdirRepository extends JpaRepository<Takdir, Integer> {

    Takdir findByGunlukAndKullanici(Gunluk gunluk, Kullanici kullanici);

    boolean existsByGunlukAndKullanici(Gunluk gunluk, Kullanici kullanici);

    long countByGunluk(Gunluk gunluk);

    void deleteByGunluk(Gunluk gunluk);

    @Query(value = "select t from Takdir t join t.gunluk g join g.yazar k"
            + " where t.kullanici = :ben and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR
            + " order by t.olusturmaZamani desc",
            countQuery = "select count(t) from Takdir t join t.gunluk g join g.yazar k"
            + " where t.kullanici = :ben and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR)
    Page<Takdir> takdirEttiklerim(@Param("ben") Kullanici ben, Pageable sayfa);
}
