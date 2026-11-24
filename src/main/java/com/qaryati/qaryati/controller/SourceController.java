package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.SourceRequest;
import com.qaryati.qaryati.dto.SourceResponse;
import com.qaryati.qaryati.service.SourceService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sources")
public class SourceController {

    private final SourceService sourceService;

    public SourceController(SourceService sourceService) {
        this.sourceService = sourceService;
    }

    @PostMapping
    public ResponseEntity<SourceResponse> create(
            @Valid @RequestBody SourceRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(sourceService.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<SourceResponse>> list(
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(sourceService.list(title, page, size));
    }

    @GetMapping("/{sourceId}")
    public ResponseEntity<SourceResponse> get(@PathVariable Long sourceId) {
        return ResponseEntity.ok(sourceService.get(sourceId));
    }

    @PutMapping("/{sourceId}")
    public ResponseEntity<SourceResponse> update(
            @PathVariable Long sourceId,
            @Valid @RequestBody SourceRequest request) {
        return ResponseEntity.ok(sourceService.update(sourceId, request));
    }

    @DeleteMapping("/{sourceId}")
    public ResponseEntity<Void> delete(@PathVariable Long sourceId) {
        sourceService.delete(sourceId);
        return ResponseEntity.noContent().build();
    }
}
