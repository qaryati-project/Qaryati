package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.PublicFacilityRequest;
import com.qaryati.qaryati.dto.PublicFacilityResponse;
import com.qaryati.qaryati.entity.PublicFacility;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.PublicFacilityType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.PublicFacilityRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PublicFacilityService {

    private static final String ENTITY_TYPE = "PUBLIC_FACILITY";

    private final PublicFacilityRepository facilityRepository;
    private final SourceRepository sourceRepository;
    private final VillageAccessGuard villageAccessGuard;
    private final AuditService auditService;

    public PublicFacilityService(
            PublicFacilityRepository facilityRepository,
            SourceRepository sourceRepository,
            VillageAccessGuard villageAccessGuard,
            AuditService auditService) {

        this.facilityRepository = facilityRepository;
        this.sourceRepository = sourceRepository;
        this.villageAccessGuard = villageAccessGuard;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<PublicFacilityResponse> getAll(
            Long villageId, PublicFacilityType type) {

        villageAccessGuard.requireVisibleVillage(villageId);

        List<PublicFacility> facilities = type == null
                ? facilityRepository.findByVillageIdOrderByIdAsc(villageId)
                : facilityRepository
                    .findByVillageIdAndFacilityTypeOrderByIdAsc(villageId, type);

        return facilities.stream()
                .map(facility -> PublicFacilityResponse.from(villageId, facility))
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public PublicFacilityResponse getById(
            Long villageId, Long facilityId) {

        villageAccessGuard.requireVisibleVillage(villageId);

        return PublicFacilityResponse.from(
                villageId, findFacility(villageId, facilityId));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public PublicFacilityResponse create(
            Long villageId, PublicFacilityRequest request) {

        Village village =
                villageAccessGuard.requireWritableVillage(villageId);

        PublicFacility facility = new PublicFacility();

        facility.setVillage(village);
        applyRequest(facility, request);
        facility.setCreatedBy(auditService.currentUsername());

        PublicFacility saved =
                facilityRepository.saveAndFlush(facility);

        auditService.record(
                ENTITY_TYPE,
                saved.getId(),
                "CREATED",
                "village=" + villageId + ", " + describe(saved));

        return PublicFacilityResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public PublicFacilityResponse update(
            Long villageId,
            Long facilityId,
            PublicFacilityRequest request) {

        villageAccessGuard.requireWritableVillage(villageId);

        PublicFacility facility =
                findFacility(villageId, facilityId);

        String before = describe(facility);

        applyRequest(facility, request);
        facility.setUpdatedBy(auditService.currentUsername());

        PublicFacility saved =
                facilityRepository.saveAndFlush(facility);

        auditService.record(
                ENTITY_TYPE,
                saved.getId(),
                "UPDATED",
                "before: " + before + "; after: " + describe(saved));

        return PublicFacilityResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long villageId, Long facilityId) {

        villageAccessGuard.requireWritableVillage(villageId);

        PublicFacility facility =
                findFacility(villageId, facilityId);

        String details =
                "village=" + villageId + ", " + describe(facility);

        facilityRepository.delete(facility);
        facilityRepository.flush();

        auditService.record(
                ENTITY_TYPE,
                facilityId,
                "DELETED",
                details);
    }

    private PublicFacility findFacility(
            Long villageId, Long facilityId) {

        return facilityRepository
                .findByIdAndVillageId(facilityId, villageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Public facility " + facilityId
                        + " not found for village " + villageId));
    }

    private Source findSource(Long sourceId) {

        if (sourceId == null) {
            return null;
        }

        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source " + sourceId + " not found"));
    }

    private void applyRequest(
            PublicFacility facility,
            PublicFacilityRequest request) {

        facility.setNameAr(request.nameAr().trim());
        facility.setNameEn(request.nameEn());
        facility.setFacilityType(request.facilityType());
        facility.setDescription(request.description());
        facility.setSource(findSource(request.sourceId()));
    }

    private String describe(PublicFacility facility) {

        return "nameAr=" + facility.getNameAr()
                + ", nameEn=" + facility.getNameEn()
                + ", type=" + facility.getFacilityType()
                + ", description=" + facility.getDescription()
                + ", sourceId=" + (
                    facility.getSource() == null
                    ? null
                    : facility.getSource().getId());
    }
}
