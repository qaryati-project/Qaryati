package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.geocoding.VillageGeocodingService;
import com.qaryati.qaryati.repository.VillageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageServiceGeocodingTests {

    @Mock
    private VillageRepository villageRepository;

    @Mock
    private VillageGeocodingService villageGeocodingService;

    @Test
    void createVillageWithoutCoordinatesCallsGeocoding() {
        VillageService villageService =
                new VillageService(villageRepository, villageGeocodingService);

        Village village = new Village();
        village.setNameAr("نابلس");
        village.setSlug("nablus");

        when(villageRepository.findBySlug("nablus"))
                .thenReturn(Optional.empty());

        villageService.createVillage(village);

        verify(villageGeocodingService).fillCoordinates(village);
        verify(villageRepository).save(village);
    }
}