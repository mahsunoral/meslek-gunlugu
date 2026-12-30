package com.ornek.meslekgunlugu.repository;

import java.util.List;

import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Takip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TakipRepository extends JpaRepository<Takip, Integer> {

    Takip findByTakipEdenAndTakipEdilen(Kullanici takipEden, Kullanici takipEdilen);

    long countByTakipEdilenAndDurum(Kullanici takipEdilen, String durum);

    long countByTakipEdenAndDurum(Kullanici takipEden, String durum);

    List<Takip> findByTakipEdilenAndDurumOrderByOlusturmaZamaniDesc(Kullanici takipEdilen, String durum);

    @Query(value = "select t from Takip t"
            + " join t.takipEden k"
            + " left join k.meslek m"
            + " where t.takipEdilen = :hedef"
            + " and t.durum = :durum"
            + " and (:ara = ''"
            + " or lower(k.adSoyad) like lower(concat('%', :ara, '%'))"
            + " or lower(k.kullaniciAdi) like lower(concat('%', :ara, '%'))"
            + " or lower(m.ad) like lower(concat('%', :ara, '%')))"
            + " order by t.olusturmaZamani desc",
            countQuery = "select count(t) from Takip t"
                    + " join t.takipEden k"
                    + " left join k.meslek m"
                    + " where t.takipEdilen = :hedef"
                    + " and t.durum = :durum"
                    + " and (:ara = ''"
                    + " or lower(k.adSoyad) like lower(concat('%', :ara, '%'))"
                    + " or lower(k.kullaniciAdi) like lower(concat('%', :ara, '%'))"
                    + " or lower(m.ad) like lower(concat('%', :ara, '%')))")
    Page<Takip> takipcileriAra(@Param("hedef") Kullanici hedef,
                               @Param("durum") String durum,
                               @Param("ara") String ara,
                               Pageable sayfa);

    @Query(value = "select t from Takip t"
            + " join t.takipEdilen k"
            + " left join k.meslek m"
            + " where t.takipEden = :kaynak"
            + " and t.durum = :durum"
            + " and (:ara = ''"
            + " or lower(k.adSoyad) like lower(concat('%', :ara, '%'))"
            + " or lower(k.kullaniciAdi) like lower(concat('%', :ara, '%'))"
            + " or lower(m.ad) like lower(concat('%', :ara, '%')))"
            + " order by t.olusturmaZamani desc",
            countQuery = "select count(t) from Takip t"
                    + " join t.takipEdilen k"
                    + " left join k.meslek m"
                    + " where t.takipEden = :kaynak"
                    + " and t.durum = :durum"
                    + " and (:ara = ''"
                    + " or lower(k.adSoyad) like lower(concat('%', :ara, '%'))"
                    + " or lower(k.kullaniciAdi) like lower(concat('%', :ara, '%'))"
                    + " or lower(m.ad) like lower(concat('%', :ara, '%')))")
    Page<Takip> takipEdilenleriAra(@Param("kaynak") Kullanici kaynak,
                                   @Param("durum") String durum,
                                   @Param("ara") String ara,
                                   Pageable sayfa);
}
