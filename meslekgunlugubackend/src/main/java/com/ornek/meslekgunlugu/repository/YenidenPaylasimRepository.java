package com.ornek.meslekgunlugu.repository;

import java.util.List;

import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.YenidenPaylasim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface YenidenPaylasimRepository extends JpaRepository<YenidenPaylasim, Integer> {

    YenidenPaylasim findByGunlukAndKullanici(Gunluk gunluk, Kullanici kullanici);

    boolean existsByGunlukAndKullanici(Gunluk gunluk, Kullanici kullanici);

    long countByGunluk(Gunluk gunluk);

    void deleteByGunluk(Gunluk gunluk);

    @Query(value = "select y from YenidenPaylasim y join y.gunluk g join g.yazar k"
            + " where y.kullanici = :hedef and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR
            + " order by y.olusturmaZamani desc",
            countQuery = "select count(y) from YenidenPaylasim y join y.gunluk g join g.yazar k"
            + " where y.kullanici = :hedef and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR)
    Page<YenidenPaylasim> kullanicininPaylasimlari(@Param("hedef") Kullanici hedef, @Param("ben") Kullanici ben,
                                                   Pageable sayfa);

    @Query("select y from YenidenPaylasim y"
            + " where y.gunluk = :gunluk"
            + " and (y.kullanici = :ben"
            + " or exists (select 1 from Takip t"
            + " where t.takipEden = :ben and t.takipEdilen = y.kullanici"
            + " and t.durum = 'ONAYLANDI'))"
            + " order by y.olusturmaZamani desc")
    List<YenidenPaylasim> akistakiPaylasimlar(@Param("gunluk") Gunluk gunluk, @Param("ben") Kullanici ben,
                                              Pageable sinir);

    @Query("select y from YenidenPaylasim y"
            + " where y.gunluk = :gunluk"
            + " and exists (select 1 from Takip t"
            + " where t.takipEden = :ben and t.takipEdilen = y.kullanici"
            + " and t.durum = 'ONAYLANDI')"
            + " order by y.olusturmaZamani desc")
    List<YenidenPaylasim> takiptekiPaylasimlar(@Param("gunluk") Gunluk gunluk, @Param("ben") Kullanici ben,
                                               Pageable sinir);
}
