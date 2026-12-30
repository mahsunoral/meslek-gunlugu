package com.ornek.meslekgunlugu.repository;

import com.ornek.meslekgunlugu.model.Siparis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiparisRepository extends JpaRepository<Siparis, Integer> {

    Siparis findByToken(String token);
}
