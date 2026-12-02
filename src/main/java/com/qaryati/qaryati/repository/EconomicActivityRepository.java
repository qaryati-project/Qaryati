package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.EconomicActivity;
import com.qaryati.qaryati.enums.EconomicActivityType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EconomicActivityRepository
        extends JpaRepository<EconomicActivity, Long> {

    List<EconomicActivity> findByVillageIdOrderByIdAsc(
            Long villageId);

    List<EconomicActivity> findByVillageIdAndActivityTypeOrderByIdAsc(
            Long villageId,
            EconomicActivityType activityType);

    Optional<EconomicActivity> findByIdAndVillageId(
            Long id, Long villageId);

    boolean existsBySourceId(Long sourceId);
}
