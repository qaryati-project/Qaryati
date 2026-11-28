package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.HistoricalEvent;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HistoricalEventRepository
        extends JpaRepository<HistoricalEvent, Long> {

    List<HistoricalEvent> findByVillageIdOrderByStartYearAscIdAsc(Long villageId);

    Optional<HistoricalEvent> findByIdAndVillageId(Long id, Long villageId);

    boolean existsBySourceId(Long sourceId);
}