package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.PublicFacility;
import com.qaryati.qaryati.enums.PublicFacilityType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PublicFacilityRepository
        extends JpaRepository<PublicFacility, Long> {

    List<PublicFacility> findByVillageIdOrderByIdAsc(
            Long villageId);

    List<PublicFacility> findByVillageIdAndFacilityTypeOrderByIdAsc(
            Long villageId,
            PublicFacilityType facilityType);

    Optional<PublicFacility> findByIdAndVillageId(
            Long id, Long villageId);

    boolean existsBySourceId(Long sourceId);
}
