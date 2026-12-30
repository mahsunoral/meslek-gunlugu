package com.ornek.meslekgunlugu.repository;

import java.util.Collection;
import java.util.List;

import com.ornek.meslekgunlugu.model.Bildirim;
import com.ornek.meslekgunlugu.model.Gunluk;
import com.ornek.meslekgunlugu.model.Kullanici;
import com.ornek.meslekgunlugu.model.Yorum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BildirimRepository extends JpaRepository<Bildirim, Integer> {

    Page<Bildirim> findByAliciOrderByOlusturmaZamaniDesc(Kullanici alici, Pageable sayfa);

    long countByAliciAndOkunduFalse(Kullanici alici);

    Page<Bildirim> findByAliciAndTurOrderByOlusturmaZamaniDesc(Kullanici alici, String tur, Pageable sayfa);

    List<Bildirim> findByAliciAndTetikleyenAndTurIn(Kullanici alici, Kullanici tetikleyen, Collection<String> turler);

    List<Bildirim> findByAliciAndTetikleyenAndTurAndGunluk(Kullanici alici, Kullanici tetikleyen, String tur, Gunluk gunluk);

    void deleteByGunluk(Gunluk gunluk);

    void deleteByYorum(Yorum yorum);

    @Modifying
    @Query("update Bildirim b set b.okundu = true where b.alici = :alici and b.okundu = false")
    int tumunuOkunduYap(@Param("alici") Kullanici alici);
}
