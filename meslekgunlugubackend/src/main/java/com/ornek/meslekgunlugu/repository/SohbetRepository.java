package com.ornek.meslekgunlugu.repository;

import java.util.List;

import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Sohbet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SohbetRepository extends JpaRepository<Sohbet, Integer> {

    Sohbet findByKullanici1AndKullanici2(Kullanici kullanici1, Kullanici kullanici2);

    @Query("select s from Sohbet s where s.kullanici1 = :ben or s.kullanici2 = :ben order by s.sonMesajZamani desc")
    List<Sohbet> kullanicininSohbetleri(@Param("ben") Kullanici ben);
}
