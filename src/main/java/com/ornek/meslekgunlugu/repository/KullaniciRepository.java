package com.ornek.meslekgunlugu.repository;

import java.util.List;

import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Meslek;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KullaniciRepository extends JpaRepository<Kullanici, Integer> {

    Kullanici findByEmail(String email);

    Kullanici findByKullaniciAdi(String kullaniciAdi);

    boolean existsByEmail(String email);

    boolean existsByKullaniciAdi(String kullaniciAdi);

    boolean existsByRol(String rol);

    long countByMeslek(Meslek meslek);

    @Query(value = "select k from Kullanici k left join k.meslek m"
            + " where k.rol = 'ROLE_USER' and (:ben is null or k <> :ben)"
            + " and (:meslekId = 0 or m.id = :meslekId)"
            + " and (:q = ''"
            + " or lower(k.adSoyad) like lower(concat('%', :q, '%'))"
            + " or lower(k.kullaniciAdi) like lower(concat('%', :q, '%'))"
            + " or lower(m.ad) like lower(concat('%', :q, '%')))"
            + " order by (select count(t) from Takip t where t.takipEdilen = k and t.durum = 'ONAYLANDI') desc,"
            + " k.adSoyad asc",
            countQuery = "select count(k) from Kullanici k left join k.meslek m"
                    + " where k.rol = 'ROLE_USER' and (:ben is null or k <> :ben)"
                    + " and (:meslekId = 0 or m.id = :meslekId)"
                    + " and (:q = ''"
                    + " or lower(k.adSoyad) like lower(concat('%', :q, '%'))"
                    + " or lower(k.kullaniciAdi) like lower(concat('%', :q, '%'))"
                    + " or lower(m.ad) like lower(concat('%', :q, '%')))")
    Page<Kullanici> ara(@Param("ben") Kullanici ben, @Param("q") String q,
                        @Param("meslekId") Integer meslekId, Pageable sayfa);

    @Query("select k from Kullanici k"
            + " where k.rol = 'ROLE_USER'"
            + " and (lower(k.kullaniciAdi) like lower(concat('%', :q, '%'))"
            + " or lower(k.adSoyad) like lower(concat('%', :q, '%')))"
            + " order by case when lower(k.kullaniciAdi) like lower(concat(:q, '%')) then 0"
            + " when lower(k.adSoyad) like lower(concat(:q, '%')) then 1"
            + " else 2 end,"
            + " (select count(t) from Takip t where t.takipEdilen = k and t.durum = 'ONAYLANDI') desc,"
            + " k.adSoyad asc")
    List<Kullanici> aramaOnerileri(@Param("q") String q, Pageable sinir);

    @Query("select k from Kullanici k left join k.meslek m"
            + " where k.rol = 'ROLE_USER' and k <> :ben"
            + " and not exists (select 1 from Takip t where t.takipEden = :ben and t.takipEdilen = k)"
            + " order by case when m.id = :meslekId then 0 else 1 end,"
            + " (select count(t2) from Takip t2 where t2.takipEdilen = k and t2.durum = 'ONAYLANDI') desc,"
            + " (select count(g) from Gunluk g where g.yazar = k and g.durum = 'YAYINDA') desc,"
            + " k.olusturmaZamani desc")
    List<Kullanici> onerilenler(@Param("ben") Kullanici ben, @Param("meslekId") Integer meslekId, Pageable sayfa);
}
