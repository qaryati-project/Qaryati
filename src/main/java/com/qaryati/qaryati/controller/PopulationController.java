package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.LatestPopulationResponse;
import com.qaryati.qaryati.dto.PopulationRecordRequest;
import com.qaryati.qaryati.dto.PopulationRecordResponse;
import com.qaryati.qaryati.service.PopulationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class PopulationController {

    private final PopulationService populationService;

    public PopulationController(PopulationService populationService) {
        this.populationService = populationService;
    }

    @GetMapping("/villages/{villageId}/population")
    public ResponseEntity<List<PopulationRecordResponse>> getHistory(
            @PathVariable Long villageId) {
        return ResponseEntity.ok(populationService.getHistory(villageId));
    }

    @PostMapping("/villages/{villageId}/population")
    public ResponseEntity<PopulationRecordResponse> create(
            @PathVariable Long villageId,
            @Valid @RequestBody PopulationRecordRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(populationService.create(villageId, request));
    }

    @PutMapping("/villages/{villageId}/population/{recordId}")
    public ResponseEntity<PopulationRecordResponse> update(
            @PathVariable Long villageId,
            @PathVariable Long recordId,
            @Valid @RequestBody PopulationRecordRequest request) {
        return ResponseEntity.ok(
                populationService.update(villageId, recordId, request));
    }

    @PostMapping("/villages/{villageId}/population/{recordId}/verify")
    public ResponseEntity<PopulationRecordResponse> verify(
            @PathVariable Long villageId,
            @PathVariable Long recordId) {
        return ResponseEntity.ok(
                populationService.verify(villageId, recordId));
    }

    @DeleteMapping("/villages/{villageId}/population/{recordId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long villageId,
            @PathVariable Long recordId) {
        populationService.delete(villageId, recordId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/population/latest")
    public ResponseEntity<List<LatestPopulationResponse>> getLatest(
            @RequestParam(required = false) String governorate) {
        return ResponseEntity.ok(
                populationService.getLatestPerVillage(governorate));
    }
}
