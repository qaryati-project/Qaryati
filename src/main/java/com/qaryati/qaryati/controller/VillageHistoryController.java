package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.VillageHistoryRequest;
import com.qaryati.qaryati.dto.VillageHistoryResponse;
import com.qaryati.qaryati.service.VillageHistoryService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/history")
public class VillageHistoryController {

    private final VillageHistoryService historyService;

    public VillageHistoryController(VillageHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<VillageHistoryResponse> getHistory(
            @PathVariable Long villageId) {
        return ResponseEntity.ok(historyService.getHistory(villageId));
    }

    // PUT: creates the overview or replaces the existing one (one per village).
    @PutMapping
    public ResponseEntity<VillageHistoryResponse> save(
            @PathVariable Long villageId,
            @Valid @RequestBody VillageHistoryRequest request) {
        return ResponseEntity.ok(historyService.save(villageId, request));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable Long villageId) {
        historyService.delete(villageId);
        return ResponseEntity.noContent().build();
    }
}