package com.ornek.meslekgunlugu.repository;

import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Mesaj;
import com.ornek.meslekgunlugu.model.Sohbet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MesajRepository extends JpaRepository<Mesaj, Integer> {

    Page<Mesaj> findBySohbetOrderByOlusturmaZamaniDescIdDesc(Sohbet sohbet, Pageable sayfa);

    Mesaj findFirstBySohbetOrderByOlusturmaZamaniDescIdDesc(Sohbet sohbet);

    long countBySohbetAndGonderenNotAndOkunduFalse(Sohbet sohbet, Kullanici ben);

    @Query("select count(m) from Mesaj m join m.sohbet s"
            + " where (s.kullanici1 = :ben or s.kullanici2 = :ben)"
            + " and m.gonderen <> :ben and m.okundu = false")
    long toplamOkunmamis(@Param("ben") Kullanici ben);

    @Modifying
    @Query("update Mesaj m set m.okundu = true where m.sohbet = :sohbet and m.gonderen <> :ben and m.okundu = false")
    int okunduYap(@Param("sohbet") Sohbet sohbet, @Param("ben") Kullanici ben);
}
