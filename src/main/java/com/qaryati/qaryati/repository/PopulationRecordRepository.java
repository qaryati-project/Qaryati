package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.PopulationRecord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PopulationRecordRepository
        extends JpaRepository<PopulationRecord, Long> {

    List<PopulationRecord> findByVillageIdOrderByReferenceYearAscIdAsc(Long villageId);

    List<PopulationRecord> findByVillageIdAndReferenceYear(
            Long villageId, int referenceYear);

    Optional<PopulationRecord> findByIdAndVillageId(Long id, Long villageId);

    boolean existsByVillageIdAndReferenceYearAndSourceId(
            Long villageId, int referenceYear, Long sourceId);

    boolean existsBySourceId(Long sourceId);

    /**
     * Native SQL on purpose: DISTINCT ON is PostgreSQL-specific and gives the
     * most recent record of every village in a single pass. For the same year
     * a VERIFIED record wins over an UNVERIFIED one, and that over a DISPUTED one.
     * An empty status / governorate means "no filter".
     */
    @Query(nativeQuery = true, value = """
            SELECT DISTINCT ON (pr.village_id)
                   pr.village_id     AS "villageId",
                   v.name_ar         AS "villageName",
                   pr.population     AS "population",
                   pr.reference_year AS "referenceYear",
                   pr.status         AS "status"
            FROM population_records pr
            JOIN villages v ON v.id = pr.village_id
            WHERE (:status = '' OR v.status = :status)
              AND (:governorate = '' OR LOWER(v.governorate) = LOWER(:governorate))
            ORDER BY pr.village_id,
                     pr.reference_year DESC,
                     CASE pr.status
                         WHEN 'VERIFIED' THEN 0
                         WHEN 'UNVERIFIED' THEN 1
                         ELSE 2
                     END,
                     pr.id DESC
            """)
    List<LatestPopulationView> findLatestPerVillage(
            @Param("status") String status,
            @Param("governorate") String governorate);
}
