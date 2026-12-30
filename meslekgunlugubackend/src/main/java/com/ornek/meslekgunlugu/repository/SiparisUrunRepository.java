package com.ornek.meslekgunlugu.repository;

import java.util.List;

import com.ornek.meslekgunlugu.model.Siparis;
import com.ornek.meslekgunlugu.model.SiparisUrun;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiparisUrunRepository extends JpaRepository<SiparisUrun, Integer> {

    List<SiparisUrun> findBySiparis(Siparis siparis);
}
