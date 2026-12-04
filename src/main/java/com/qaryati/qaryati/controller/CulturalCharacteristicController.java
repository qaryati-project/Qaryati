package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.CulturalCharacteristicRequest;
import com.qaryati.qaryati.dto.CulturalCharacteristicResponse;
import com.qaryati.qaryati.enums.CulturalCharacteristicType;
import com.qaryati.qaryati.service.CulturalCharacteristicService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/cultural-characteristics")
public class CulturalCharacteristicController {

    private final CulturalCharacteristicService characteristicService;

    public CulturalCharacteristicController(
            CulturalCharacteristicService characteristicService) {

        this.characteristicService = characteristicService;
    }

    @GetMapping
    public List<CulturalCharacteristicResponse> getAll(
            @PathVariable Long villageId,
            @RequestParam(required = false)
            CulturalCharacteristicType type) {

        return characteristicService.getAll(villageId, type);
    }

    @GetMapping("/{characteristicId}")
    public CulturalCharacteristicResponse getById(
            @PathVariable Long villageId,
            @PathVariable Long characteristicId) {

        return characteristicService.getById(villageId, characteristicId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CulturalCharacteristicResponse create(
            @PathVariable Long villageId,
            @Valid @RequestBody CulturalCharacteristicRequest request) {

        return characteristicService.create(villageId, request);
    }

    @PutMapping("/{characteristicId}")
    public CulturalCharacteristicResponse update(
            @PathVariable Long villageId,
            @PathVariable Long characteristicId,
            @Valid @RequestBody CulturalCharacteristicRequest request) {

        return characteristicService.update(
                villageId, characteristicId, request);
    }

    @DeleteMapping("/{characteristicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long villageId,
            @PathVariable Long characteristicId) {

        characteristicService.delete(villageId, characteristicId);
    }
}