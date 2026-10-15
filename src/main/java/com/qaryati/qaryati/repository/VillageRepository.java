
package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.Village;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VillageRepository extends JpaRepository<Village, Long> {

    Optional<Village> findBySlug(String slug);
}
