package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.HistoricalEventRequest;
import com.qaryati.qaryati.dto.HistoricalEventResponse;
import com.qaryati.qaryati.service.HistoricalEventService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/history-events")
public class HistoricalEventController {

    private final HistoricalEventService eventService;

    public HistoricalEventController(HistoricalEventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<List<HistoricalEventResponse>> getTimeline(
            @PathVariable Long villageId) {
        return ResponseEntity.ok(eventService.getTimeline(villageId));
    }

    @PostMapping
    public ResponseEntity<HistoricalEventResponse> create(
            @PathVariable Long villageId,
            @Valid @RequestBody HistoricalEventRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(eventService.create(villageId, request));
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<HistoricalEventResponse> update(
            @PathVariable Long villageId,
            @PathVariable Long eventId,
            @Valid @RequestBody HistoricalEventRequest request) {
        return ResponseEntity.ok(
                eventService.update(villageId, eventId, request));
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long villageId,
            @PathVariable Long eventId) {
        eventService.delete(villageId, eventId);
        return ResponseEntity.noContent().build();
    }
}