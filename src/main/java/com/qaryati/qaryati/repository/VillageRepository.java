

package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.Village;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VillageRepository extends JpaRepository<Village, Long> {

    Optional<Village> findBySlug(String slug);

    Page<Village> findByNameArContainingIgnoreCase(
            String nameAr,
            Pageable pageable
    );

    Page<Village> findByGovernorateIgnoreCase(
            String governorate,
            Pageable pageable
    );

    Page<Village> findByNameArContainingIgnoreCaseAndGovernorateIgnoreCase(
            String nameAr,
            String governorate,
            Pageable pageable
    );
@org.springframework.data.jpa.repository.Query("""
    SELECT v FROM Village v
    WHERE (
        LOWER(v.nameAr) LIKE LOWER(CONCAT('%', :name, '%'))
        OR LOWER(v.nameEn) LIKE LOWER(CONCAT('%', :name, '%'))
        OR LOWER(v.oldNames) LIKE LOWER(CONCAT('%', :name, '%'))
    )
    AND LOWER(v.governorate) = LOWER(:governorate)
    """)
Page<Village> searchByAllNamesAndGovernorate(
        @org.springframework.data.repository.query.Param("name") String name,
        @org.springframework.data.repository.query.Param("governorate") String governorate,
        Pageable pageable
);


    @org.springframework.data.jpa.repository.Query("""
        SELECT v FROM Village v
        WHERE LOWER(v.nameAr) LIKE LOWER(CONCAT('%', :name, '%'))
           OR LOWER(v.nameEn) LIKE LOWER(CONCAT('%', :name, '%'))
           OR LOWER(v.oldNames) LIKE LOWER(CONCAT('%', :name, '%'))
        """)
    Page<Village> searchByAllNames(
            @org.springframework.data.repository.query.Param("name") String name,
            Pageable pageable
    );

    Page<Village> findByStatus(
        com.qaryati.qaryati.enums.VillageStatus status,
        Pageable pageable
);

@org.springframework.data.jpa.repository.Query("""
    SELECT v FROM Village v
    WHERE v.status = :status
    AND (
        :name = ''
        OR LOWER(v.nameAr) LIKE LOWER(CONCAT('%', :name, '%'))
        OR LOWER(v.nameEn) LIKE LOWER(CONCAT('%', :name, '%'))
        OR LOWER(v.oldNames) LIKE LOWER(CONCAT('%', :name, '%'))
    )
    AND (
        :governorate = ''
        OR LOWER(v.governorate) = LOWER(:governorate)
    )
    """)
Page<Village> searchByStatusAndFilters(
        @org.springframework.data.repository.query.Param("status")
        com.qaryati.qaryati.enums.VillageStatus status,

        @org.springframework.data.repository.query.Param("name")
        String name,

        @org.springframework.data.repository.query.Param("governorate")
        String governorate,

        Pageable pageable
);

}
