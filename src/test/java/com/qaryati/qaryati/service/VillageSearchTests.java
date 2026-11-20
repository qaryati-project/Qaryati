
package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.geocoding.VillageGeocodingService;
import com.qaryati.qaryati.repository.VillageRepository;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VillageSearchTests {

    @Test
    void shouldSearchVillagesByEnglishName() {

        VillageRepository repository =
                mock(VillageRepository.class);

        VillageGeocodingService geocodingService =
                mock(VillageGeocodingService.class);

        VillageService service =
                new VillageService(repository, geocodingService);

        Village village = new Village();
        village.setNameAr("نابلس");
        village.setNameEn("Nablus");

        Page<Village> expectedResult =
                new PageImpl<>(List.of(village));

        when(repository.searchByAllNames(
                eq("Nablus"),
                any(Pageable.class)
        )).thenReturn(expectedResult);

        Page<Village> result = service.getVillages(
                "Nablus", null, 0, 10, "nameAr", "asc"
        );

        assertEquals(1, result.getTotalElements());
        assertEquals(
                "Nablus",
                result.getContent().get(0).getNameEn()
        );

        verify(repository).searchByAllNames(
                eq("Nablus"),
                any(Pageable.class)
        );
    }

    @Test
    void shouldSearchVillagesByHistoricalName() {

        VillageRepository repository =
                mock(VillageRepository.class);

        VillageGeocodingService geocodingService =
                mock(VillageGeocodingService.class);

        VillageService service =
                new VillageService(repository, geocodingService);

        Village village = new Village();
        village.setNameAr("اسم القرية الحالي");
        village.setOldNames("اسم القرية القديم");

        Page<Village> expectedResult =
                new PageImpl<>(List.of(village));

        when(repository.searchByAllNames(
                eq("اسم القرية القديم"),
                any(Pageable.class)
        )).thenReturn(expectedResult);

        Page<Village> result = service.getVillages(
                "اسم القرية القديم",
                null,
                0,
                10,
                "nameAr",
                "asc"
        );

        assertEquals(1, result.getTotalElements());
        assertEquals(
                "اسم القرية القديم",
                result.getContent().get(0).getOldNames()
        );

        verify(repository).searchByAllNames(
                eq("اسم القرية القديم"),
                any(Pageable.class)
        );
    }
}