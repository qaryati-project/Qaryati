package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.LandmarkRequest;
import com.qaryati.qaryati.dto.LandmarkResponse;
import com.qaryati.qaryati.enums.LandmarkType;
import com.qaryati.qaryati.service.LandmarkService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/landmarks")
public class LandmarkController {

    private final LandmarkService landmarkService;

    public LandmarkController(LandmarkService landmarkService) {
        this.landmarkService = landmarkService;
    }

    @GetMapping
    public ResponseEntity<List<LandmarkResponse>> getLandmarks(
            @PathVariable Long villageId,
            @RequestParam(required = false) LandmarkType type) {
        return ResponseEntity.ok(
                landmarkService.getLandmarks(villageId, type));
    }

    @PostMapping
    public ResponseEntity<LandmarkResponse> create(
            @PathVariable Long villageId,
            @Valid @RequestBody LandmarkRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(landmarkService.create(villageId, request));
    }

    @PutMapping("/{landmarkId}")
    public ResponseEntity<LandmarkResponse> update(
            @PathVariable Long villageId,
            @PathVariable Long landmarkId,
            @Valid @RequestBody LandmarkRequest request) {
        return ResponseEntity.ok(
                landmarkService.update(villageId, landmarkId, request));
    }

    @DeleteMapping("/{landmarkId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long villageId,
            @PathVariable Long landmarkId) {
        landmarkService.delete(villageId, landmarkId);
        return ResponseEntity.noContent().build();
    }
}
