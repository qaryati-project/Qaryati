package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.NearbyPlaceRequest;
import com.qaryati.qaryati.dto.NearbyPlaceResponse;
import com.qaryati.qaryati.entity.NearbyPlace;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.NearbyPlaceRepository;
import com.qaryati.qaryati.repository.VillageRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NearbyPlaceService {

    private final NearbyPlaceRepository nearbyPlaceRepository;
    private final VillageRepository villageRepository;
    private final VillageService villageService;

    public NearbyPlaceService(
            NearbyPlaceRepository nearbyPlaceRepository,
            VillageRepository villageRepository,
            VillageService villageService) {

        this.nearbyPlaceRepository = nearbyPlaceRepository;
        this.villageRepository = villageRepository;
        this.villageService = villageService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<NearbyPlaceResponse> getNearbyPlaces(Long villageId) {

        villageService.getVillageById(villageId);

        return nearbyPlaceRepository.findByVillageId(villageId)
                .stream()
                .map(place -> new NearbyPlaceResponse(
                        place.getId(),
                        place.getPlaceName(),
                        place.getPlaceType(),
                        place.getDirection()
                ))
                .toList();
    }

    // إضافة مكان قريب جديد للقرية
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public NearbyPlaceResponse addNearbyPlace(
            Long villageId,
            NearbyPlaceRequest request) {

        var village = villageRepository.findById(villageId)
                .orElseThrow(() -> new VillageNotFoundException(villageId));

        NearbyPlace place = new NearbyPlace();
        place.setVillage(village);
        place.setPlaceName(request.placeName());
        place.setPlaceType(request.placeType());
        place.setDirection(request.direction());

        NearbyPlace savedPlace = nearbyPlaceRepository.save(place);

        return new NearbyPlaceResponse(
                savedPlace.getId(),
                savedPlace.getPlaceName(),
                savedPlace.getPlaceType(),
                savedPlace.getDirection()
        );
    }
}