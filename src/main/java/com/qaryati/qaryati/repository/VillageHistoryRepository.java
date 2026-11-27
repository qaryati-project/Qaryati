package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.VillageHistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VillageHistoryRepository
        extends JpaRepository<VillageHistory, Long> {

    Optional<VillageHistory> findByVillageId(Long villageId);

    boolean existsByVillageId(Long villageId);

    boolean existsBySourceId(Long sourceId);
}