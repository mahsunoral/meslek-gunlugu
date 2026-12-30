package com.ornek.meslekgunlugu.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GunlukRepository extends JpaRepository<Gunluk, Integer> {

    String GORUNUR = "(k = :ben"
            + " or k.gizliProfil = false"
            + " or exists (select 1 from Takip gt"
            + " where gt.takipEden = :ben and gt.takipEdilen = k and gt.durum = 'ONAYLANDI')) ";

    String ARAMA = "(:q = ''"
            + " or lower(g.icerik) like lower(concat('%', :q, '%'))"
            + " or lower(k.adSoyad) like lower(concat('%', :q, '%'))"
            + " or lower(k.kullaniciAdi) like lower(concat('%', :q, '%'))"
            + " or lower(m.ad) like lower(concat('%', :q, '%'))) ";

    String AKISTA = "(k = :ben"
            + " or exists (select 1 from Takip t"
            + " where t.takipEden = :ben and t.takipEdilen = k and t.durum = 'ONAYLANDI')"
            + " or exists (select 1 from YenidenPaylasim y"
            + " where y.gunluk = g"
            + " and (y.kullanici = :ben"
            + " or exists (select 1 from Takip t2"
            + " where t2.takipEden = :ben and t2.takipEdilen = y.kullanici"
            + " and t2.durum = 'ONAYLANDI')))) ";

    long countByYazarAndDurum(Kullanici yazar, String durum);

    Page<Gunluk> findByYazarAndDurumOrderByYayinZamaniDesc(Kullanici yazar, String durum, Pageable sayfa);

    List<Gunluk> findByYazarAndDurumOrderByGuncellemeZamaniDesc(Kullanici yazar, String durum);

    @Query(value = "select g from Gunluk g join g.yazar k where g.durum = 'YAYINDA' and " + AKISTA + " and " + GORUNUR + " order by coalesce("
            + " (select max(y3.olusturmaZamani) from YenidenPaylasim y3"
            + " where y3.gunluk = g"
            + " and (y3.kullanici = :ben"
            + " or exists (select 1 from Takip t4"
            + " where t4.takipEden = :ben and t4.takipEdilen = y3.kullanici"
            + " and t4.durum = 'ONAYLANDI'))),"
            + " g.yayinZamani) desc",
            countQuery = "select count(g) from Gunluk g join g.yazar k where g.durum = 'YAYINDA' and " + AKISTA + " and " + GORUNUR)
    Page<Gunluk> akis(@Param("ben") Kullanici ben, Pageable sayfa);

    String TAKIPTE = "(k <> :ben"
            + " and (exists (select 1 from Takip t"
            + " where t.takipEden = :ben and t.takipEdilen = k and t.durum = 'ONAYLANDI')"
            + " or exists (select 1 from YenidenPaylasim y"
            + " where y.gunluk = g"
            + " and exists (select 1 from Takip t2"
            + " where t2.takipEden = :ben and t2.takipEdilen = y.kullanici"
            + " and t2.durum = 'ONAYLANDI')))) ";

    @Query(value = "select g from Gunluk g join g.yazar k where g.durum = 'YAYINDA' and " + TAKIPTE + " and " + GORUNUR + " order by coalesce("
            + " (select max(y3.olusturmaZamani) from YenidenPaylasim y3"
            + " where y3.gunluk = g"
            + " and exists (select 1 from Takip t4"
            + " where t4.takipEden = :ben and t4.takipEdilen = y3.kullanici"
            + " and t4.durum = 'ONAYLANDI')),"
            + " g.yayinZamani) desc",
            countQuery = "select count(g) from Gunluk g join g.yazar k where g.durum = 'YAYINDA' and " + TAKIPTE + " and " + GORUNUR)
    Page<Gunluk> takipAkisi(@Param("ben") Kullanici ben, Pageable sayfa);

    @Query(value = "select g from Gunluk g join g.yazar k"
            + " where g.durum = 'YAYINDA' and k.gizliProfil = false"
            + " order by (g.takdirSayisi + g.yorumSayisi + g.yenidenPaylasimSayisi) desc, g.yayinZamani desc",
            countQuery = "select count(g) from Gunluk g join g.yazar k where g.durum = 'YAYINDA' and k.gizliProfil = false")
    Page<Gunluk> kesfet(Pageable sayfa);

    @Query(value = "select g from Gunluk g join g.yazar k left join k.meslek m"
            + " where g.durum = 'YAYINDA' and (:meslekId = 0 or m.id = :meslekId) and " + ARAMA + " and " + GORUNUR
            + " order by (g.takdirSayisi + g.yorumSayisi + g.yenidenPaylasimSayisi) desc, g.yayinZamani desc",
            countQuery = "select count(g) from Gunluk g join g.yazar k left join k.meslek m"
            + " where g.durum = 'YAYINDA' and (:meslekId = 0 or m.id = :meslekId) and " + ARAMA + " and " + GORUNUR)
    Page<Gunluk> araPopuler(@Param("ben") Kullanici ben, @Param("q") String q,
                            @Param("meslekId") Integer meslekId, Pageable sayfa);

    @Query(value = "select g from Gunluk g join g.yazar k left join k.meslek m"
            + " where g.durum = 'YAYINDA' and (:meslekId = 0 or m.id = :meslekId) and " + ARAMA + " and " + GORUNUR
            + " order by g.yayinZamani desc",
            countQuery = "select count(g) from Gunluk g join g.yazar k left join k.meslek m"
            + " where g.durum = 'YAYINDA' and (:meslekId = 0 or m.id = :meslekId) and " + ARAMA + " and " + GORUNUR)
    Page<Gunluk> araYeni(@Param("ben") Kullanici ben, @Param("q") String q,
                         @Param("meslekId") Integer meslekId, Pageable sayfa);

    @Query("select g.icerik, k.id, m.ad from Gunluk g join g.yazar k left join k.meslek m"
            + " where g.durum = 'YAYINDA' and k.rol = 'ROLE_USER' and k.gizliProfil = false"
            + " and g.yayinZamani >= :baslangic"
            + " order by g.yayinZamani desc")
    List<Object[]> trendKaynagi(@Param("baslangic") LocalDateTime baslangic, Pageable sayfa);
}
