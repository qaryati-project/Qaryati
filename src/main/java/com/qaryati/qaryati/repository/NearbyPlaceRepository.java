
package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.NearbyPlace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NearbyPlaceRepository
        extends JpaRepository<NearbyPlace, Long> {

    List<NearbyPlace> findByVillageId(Long villageId);
}
