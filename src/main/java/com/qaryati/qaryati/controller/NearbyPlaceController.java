package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.NearbyPlaceRequest;
import com.qaryati.qaryati.dto.NearbyPlaceResponse;
import com.qaryati.qaryati.service.NearbyPlaceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages")
public class NearbyPlaceController {

    private final NearbyPlaceService nearbyPlaceService;

    public NearbyPlaceController(NearbyPlaceService nearbyPlaceService) {
        this.nearbyPlaceService = nearbyPlaceService;
    }

    @GetMapping("/{villageId}/nearby-places")
    public ResponseEntity<List<NearbyPlaceResponse>> getNearbyPlaces(
            @PathVariable Long villageId) {

        List<NearbyPlaceResponse> places =
                nearbyPlaceService.getNearbyPlaces(villageId);

        return ResponseEntity.ok(places);
    }

    @PostMapping("/{villageId}/nearby-places")
    public ResponseEntity<NearbyPlaceResponse> addNearbyPlace(
            @PathVariable Long villageId,
            @Valid @RequestBody NearbyPlaceRequest request) {

        NearbyPlaceResponse savedPlace =
                nearbyPlaceService.addNearbyPlace(villageId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedPlace);
    }
}