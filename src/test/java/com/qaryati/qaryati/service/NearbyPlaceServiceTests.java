package com.qaryati.qaryati.service;


import java.util.List;

import com.qaryati.qaryati.exception.VillageNotFoundException;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;

import com.qaryati.qaryati.dto.NearbyPlaceRequest;
import com.qaryati.qaryati.dto.NearbyPlaceResponse;
import com.qaryati.qaryati.entity.NearbyPlace;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.repository.NearbyPlaceRepository;
import com.qaryati.qaryati.repository.VillageRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NearbyPlaceServiceTests {

    @Mock
    private NearbyPlaceRepository nearbyPlaceRepository;

    @Mock
    private VillageRepository villageRepository;

    @Mock
    private VillageService villageService;

    @InjectMocks
    private NearbyPlaceService nearbyPlaceService;

    @Test
    void addNearbyPlaceSavesPlaceForExistingVillage() {

        Village village = new Village();

        NearbyPlaceRequest request = new NearbyPlaceRequest(
                "نابلس",
                "CITY",
                "شمال"
        );

        when(villageRepository.findById(1L))
                .thenReturn(Optional.of(village));

        when(nearbyPlaceRepository.save(any(NearbyPlace.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NearbyPlaceResponse response =
                nearbyPlaceService.addNearbyPlace(1L, request);

        assertEquals("نابلس", response.placeName());
        assertEquals("CITY", response.placeType());
        assertEquals("شمال", response.direction());

        verify(nearbyPlaceRepository).save(any(NearbyPlace.class));
    }

    @Test
void addNearbyPlaceThrowsWhenVillageDoesNotExist() {

    NearbyPlaceRequest request = new NearbyPlaceRequest(
            "نابلس",
            "CITY",
            "شمال"
    );

    when(villageRepository.findById(99L))
            .thenReturn(Optional.empty());

    assertThrows(
            VillageNotFoundException.class,
            () -> nearbyPlaceService.addNearbyPlace(99L, request)
    );

    verify(nearbyPlaceRepository, never())
            .save(any(NearbyPlace.class));
}

@Test
void getNearbyPlacesReturnsPlacesForExistingVillage() {

    NearbyPlace place = new NearbyPlace();
    place.setPlaceName("نابلس");
    place.setPlaceType("CITY");
    place.setDirection("شمال");

    when(villageService.getVillageById(1L))
            .thenReturn(new Village());

    when(nearbyPlaceRepository.findByVillageId(1L))
            .thenReturn(List.of(place));

    List<NearbyPlaceResponse> response =
            nearbyPlaceService.getNearbyPlaces(1L);

    assertEquals(1, response.size());
    assertEquals("نابلس", response.get(0).placeName());
    assertEquals("CITY", response.get(0).placeType());
    assertEquals("شمال", response.get(0).direction());

    verify(nearbyPlaceRepository).findByVillageId(1L);
}
@Test
void getNearbyPlacesThrowsWhenVillageDoesNotExist() {

    when(villageService.getVillageById(99L))
            .thenThrow(new VillageNotFoundException(99L));

    assertThrows(
            VillageNotFoundException.class,
            () -> nearbyPlaceService.getNearbyPlaces(99L)
    );

    verify(nearbyPlaceRepository, never())
            .findByVillageId(99L);
}
}