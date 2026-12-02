package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.EconomicActivityRequest;
import com.qaryati.qaryati.dto.EconomicActivityResponse;
import com.qaryati.qaryati.enums.EconomicActivityType;
import com.qaryati.qaryati.service.EconomicActivityService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/economic-activities")
public class EconomicActivityController {

    private final EconomicActivityService activityService;

    public EconomicActivityController(
            EconomicActivityService activityService) {

        this.activityService = activityService;
    }

    @GetMapping
    public List<EconomicActivityResponse> getAll(
            @PathVariable Long villageId,
            @RequestParam(required = false)
            EconomicActivityType type) {

        return activityService.getAll(villageId, type);
    }

    @GetMapping("/{activityId}")
    public EconomicActivityResponse getById(
            @PathVariable Long villageId,
            @PathVariable Long activityId) {

        return activityService.getById(villageId, activityId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EconomicActivityResponse create(
            @PathVariable Long villageId,
            @Valid @RequestBody EconomicActivityRequest request) {

        return activityService.create(villageId, request);
    }

    @PutMapping("/{activityId}")
    public EconomicActivityResponse update(
            @PathVariable Long villageId,
            @PathVariable Long activityId,
            @Valid @RequestBody EconomicActivityRequest request) {

        return activityService.update(
                villageId, activityId, request);
    }

    @DeleteMapping("/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long villageId,
            @PathVariable Long activityId) {

        activityService.delete(villageId, activityId);
    }
}
