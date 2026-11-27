package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.LandmarkRequest;
import com.qaryati.qaryati.dto.LandmarkResponse;
import com.qaryati.qaryati.entity.Landmark;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.LandmarkType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.LandmarkRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LandmarkService {

    private static final String ENTITY_TYPE = "LANDMARK";

    private final LandmarkRepository landmarkRepository;
    private final SourceRepository sourceRepository;
    private final VillageAccessGuard villageAccessGuard;
    private final AuditService auditService;

    public LandmarkService(
            LandmarkRepository landmarkRepository,
            SourceRepository sourceRepository,
            VillageAccessGuard villageAccessGuard,
            AuditService auditService) {

        this.landmarkRepository = landmarkRepository;
        this.sourceRepository = sourceRepository;
        this.villageAccessGuard = villageAccessGuard;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<LandmarkResponse> getLandmarks(
            Long villageId, LandmarkType type) {

        villageAccessGuard.requireVisibleVillage(villageId);

        List<Landmark> landmarks = type == null
                ? landmarkRepository.findByVillageIdOrderByNameArAsc(villageId)
                : landmarkRepository
                        .findByVillageIdAndLandmarkTypeOrderByNameArAsc(
                                villageId, type);

        return landmarks.stream()
                .map(landmark -> LandmarkResponse.from(villageId, landmark))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public LandmarkResponse create(Long villageId, LandmarkRequest request) {
        Village village = villageAccessGuard.requireWritableVillage(villageId);

        validate(request);

        Landmark landmark = new Landmark();
        landmark.setVillage(village);
        apply(landmark, request);
        landmark.setCreatedBy(auditService.currentUsername());

        Landmark saved = landmarkRepository.saveAndFlush(landmark);

        auditService.record(ENTITY_TYPE, saved.getId(), "CREATED",
                "village=" + villageId + ", " + describe(saved));

        return LandmarkResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public LandmarkResponse update(
            Long villageId, Long landmarkId, LandmarkRequest request) {

        villageAccessGuard.requireWritableVillage(villageId);
        Landmark landmark = findLandmark(villageId, landmarkId);

        validate(request);

        String before = describe(landmark);

        apply(landmark, request);
        landmark.setUpdatedBy(auditService.currentUsername());

        Landmark saved = landmarkRepository.saveAndFlush(landmark);

        auditService.record(ENTITY_TYPE, saved.getId(), "UPDATED",
                "before: " + before + "; after: " + describe(saved));

        return LandmarkResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long villageId, Long landmarkId) {
        villageAccessGuard.requireWritableVillage(villageId);
        Landmark landmark = findLandmark(villageId, landmarkId);

        String details = "village=" + villageId + ", " + describe(landmark);

        landmarkRepository.delete(landmark);
        landmarkRepository.flush();

        auditService.record(ENTITY_TYPE, landmarkId, "DELETED", details);
    }

    // Coordinates are optional, but a lone latitude or longitude is meaningless.
    private void validate(LandmarkRequest request) {
        if ((request.latitude() == null) != (request.longitude() == null)) {
            throw new IllegalArgumentException(
                    "Latitude and longitude must be provided together");
        }
    }

    private void apply(Landmark landmark, LandmarkRequest request) {
        landmark.setNameAr(request.nameAr().trim());
        landmark.setNameEn(request.nameEn());
        landmark.setLandmarkType(request.landmarkType());
        landmark.setDescription(request.description());
        landmark.setLatitude(request.latitude());
        landmark.setLongitude(request.longitude());
        landmark.setSource(resolveSource(request.sourceId()));
    }

    // The source is optional; when given, it must exist.
    private Source resolveSource(Long sourceId) {
        if (sourceId == null) {
            return null;
        }
        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source " + sourceId + " not found"));
    }

    private Landmark findLandmark(Long villageId, Long landmarkId) {
        return landmarkRepository.findByIdAndVillageId(landmarkId, villageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Landmark " + landmarkId
                                + " not found for village " + villageId));
    }

    private String describe(Landmark landmark) {
        return "nameAr=" + landmark.getNameAr()
                + ", type=" + landmark.getLandmarkType()
                + ", lat=" + landmark.getLatitude()
                + ", lon=" + landmark.getLongitude()
                + ", sourceId="
                + (landmark.getSource() == null
                        ? null : landmark.getSource().getId());
    }
}