package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.Landmark;
import com.qaryati.qaryati.enums.LandmarkType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LandmarkRepository extends JpaRepository<Landmark, Long> {

    List<Landmark> findByVillageIdOrderByNameArAsc(Long villageId);

    List<Landmark> findByVillageIdAndLandmarkTypeOrderByNameArAsc(
            Long villageId, LandmarkType landmarkType);

    Optional<Landmark> findByIdAndVillageId(Long id, Long villageId);

    boolean existsBySourceId(Long sourceId);
}