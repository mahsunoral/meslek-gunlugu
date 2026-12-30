package com.ornek.meslekgunlugu.repository;

import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Yorum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface YorumRepository extends JpaRepository<Yorum, Integer> {

    Page<Yorum> findByGunlukOrderByOlusturmaZamaniAsc(Gunluk gunluk, Pageable sayfa);

    long countByGunluk(Gunluk gunluk);

    void deleteByGunluk(Gunluk gunluk);

    @Query(value = "select y from Yorum y join y.gunluk g join g.yazar k"
            + " where y.yazar = :hedef and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR
            + " order by y.olusturmaZamani desc",
            countQuery = "select count(y) from Yorum y join y.gunluk g join g.yazar k"
            + " where y.yazar = :hedef and g.durum = 'YAYINDA' and " + GunlukRepository.GORUNUR)
    Page<Yorum> kullanicininYorumlari(@Param("hedef") Kullanici hedef, @Param("ben") Kullanici ben,
                                      Pageable sayfa);
}
