package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.PublicFacilityRequest;
import com.qaryati.qaryati.dto.PublicFacilityResponse;
import com.qaryati.qaryati.enums.PublicFacilityType;
import com.qaryati.qaryati.service.PublicFacilityService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/public-facilities")
public class PublicFacilityController {

    private final PublicFacilityService facilityService;

    public PublicFacilityController(
            PublicFacilityService facilityService) {

        this.facilityService = facilityService;
    }

    @GetMapping
    public List<PublicFacilityResponse> getAll(
            @PathVariable Long villageId,
            @RequestParam(required = false)
            PublicFacilityType type) {

        return facilityService.getAll(villageId, type);
    }

    @GetMapping("/{facilityId}")
    public PublicFacilityResponse getById(
            @PathVariable Long villageId,
            @PathVariable Long facilityId) {

        return facilityService.getById(villageId, facilityId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublicFacilityResponse create(
            @PathVariable Long villageId,
            @Valid @RequestBody PublicFacilityRequest request) {

        return facilityService.create(villageId, request);
    }

    @PutMapping("/{facilityId}")
    public PublicFacilityResponse update(
            @PathVariable Long villageId,
            @PathVariable Long facilityId,
            @Valid @RequestBody PublicFacilityRequest request) {

        return facilityService.update(
                villageId, facilityId, request);
    }

    @DeleteMapping("/{facilityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long villageId,
            @PathVariable Long facilityId) {

        facilityService.delete(villageId, facilityId);
    }
}
