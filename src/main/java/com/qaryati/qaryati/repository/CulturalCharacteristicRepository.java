package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.CulturalCharacteristic;
import com.qaryati.qaryati.enums.CulturalCharacteristicType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CulturalCharacteristicRepository
        extends JpaRepository<CulturalCharacteristic, Long> {

    List<CulturalCharacteristic> findByVillageIdOrderByIdAsc(
            Long villageId);

    List<CulturalCharacteristic> findByVillageIdAndCharacteristicTypeOrderByIdAsc(
            Long villageId,
            CulturalCharacteristicType characteristicType);

    Optional<CulturalCharacteristic> findByIdAndVillageId(
            Long id, Long villageId);

    boolean existsBySourceId(Long sourceId);
}