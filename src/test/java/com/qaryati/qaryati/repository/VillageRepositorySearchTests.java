package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.Village;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("village-test")
@Transactional
class VillageRepositorySearchTests {

    @Autowired
    private VillageRepository villageRepository;

    @Test
    void shouldFindVillageByEnglishName() {

        Village village = new Village();
        village.setNameAr("نابلس");
        village.setNameEn("Nablus");
        village.setSlug("nablus-repository-test");
        village.setGovernorate("Nablus");

        villageRepository.saveAndFlush(village);

        Page<Village> results = villageRepository.searchByAllNames(
                "Nablus",
                PageRequest.of(0, 10)
        );

        assertTrue(results.getContent().stream()
                .anyMatch(v -> "nablus-repository-test".equals(v.getSlug())));

        assertEquals("Nablus", village.getNameEn());
    }



    @Test
void shouldFindVillageByHistoricalName() {

    Village village = new Village();
    village.setNameAr("قرية الاختبار");
    village.setNameEn("Test Village");
    village.setSlug("historical-name-repository-test");
    village.setOldNames("الاسم القديم للقرية");
    village.setGovernorate("Nablus");

    villageRepository.saveAndFlush(village);

    Page<Village> results = villageRepository.searchByAllNames(
            "الاسم القديم",
            PageRequest.of(0, 10)
    );

    assertTrue(results.getContent().stream()
            .anyMatch(v -> "historical-name-repository-test".equals(v.getSlug())));
}



}