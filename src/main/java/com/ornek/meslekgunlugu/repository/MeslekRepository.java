package com.ornek.meslekgunlugu.repository;

import java.util.List;

import com.ornek.meslekgunlugu.model.Meslek;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeslekRepository extends JpaRepository<Meslek, Integer> {

    Meslek findByAd(String ad);

    List<Meslek> findByAdContainingIgnoreCaseOrderByAdAsc(String ara);
}
