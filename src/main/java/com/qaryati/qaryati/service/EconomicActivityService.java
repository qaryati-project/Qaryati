package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.EconomicActivityRequest;
import com.qaryati.qaryati.dto.EconomicActivityResponse;
import com.qaryati.qaryati.entity.EconomicActivity;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.EconomicActivityType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.EconomicActivityRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EconomicActivityService {

    private static final String ENTITY_TYPE = "ECONOMIC_ACTIVITY";

    private final EconomicActivityRepository activityRepository;
    private final SourceRepository sourceRepository;
    private final VillageAccessGuard villageAccessGuard;
    private final AuditService auditService;

    public EconomicActivityService(
            EconomicActivityRepository activityRepository,
            SourceRepository sourceRepository,
            VillageAccessGuard villageAccessGuard,
            AuditService auditService) {

        this.activityRepository = activityRepository;
        this.sourceRepository = sourceRepository;
        this.villageAccessGuard = villageAccessGuard;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<EconomicActivityResponse> getAll(
            Long villageId, EconomicActivityType type) {

        villageAccessGuard.requireVisibleVillage(villageId);

        List<EconomicActivity> activities = type == null
                ? activityRepository.findByVillageIdOrderByIdAsc(villageId)
                : activityRepository
                    .findByVillageIdAndActivityTypeOrderByIdAsc(villageId, type);

        return activities.stream()
                .map(activity -> EconomicActivityResponse.from(villageId, activity))
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public EconomicActivityResponse getById(
            Long villageId, Long activityId) {

        villageAccessGuard.requireVisibleVillage(villageId);

        return EconomicActivityResponse.from(
                villageId, findActivity(villageId, activityId));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public EconomicActivityResponse create(
            Long villageId, EconomicActivityRequest request) {

        Village village =
                villageAccessGuard.requireWritableVillage(villageId);

        EconomicActivity activity = new EconomicActivity();

        activity.setVillage(village);
        applyRequest(activity, request);
        activity.setCreatedBy(auditService.currentUsername());

        EconomicActivity saved =
                activityRepository.saveAndFlush(activity);

        auditService.record(
                ENTITY_TYPE,
                saved.getId(),
                "CREATED",
                "village=" + villageId + ", " + describe(saved));

        return EconomicActivityResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public EconomicActivityResponse update(
            Long villageId,
            Long activityId,
            EconomicActivityRequest request) {

        villageAccessGuard.requireWritableVillage(villageId);

        EconomicActivity activity =
                findActivity(villageId, activityId);

        String before = describe(activity);

        applyRequest(activity, request);
        activity.setUpdatedBy(auditService.currentUsername());

        EconomicActivity saved =
                activityRepository.saveAndFlush(activity);

        auditService.record(
                ENTITY_TYPE,
                saved.getId(),
                "UPDATED",
                "before: " + before + "; after: " + describe(saved));

        return EconomicActivityResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long villageId, Long activityId) {

        villageAccessGuard.requireWritableVillage(villageId);

        EconomicActivity activity =
                findActivity(villageId, activityId);

        String details =
                "village=" + villageId + ", " + describe(activity);

        activityRepository.delete(activity);
        activityRepository.flush();

        auditService.record(
                ENTITY_TYPE,
                activityId,
                "DELETED",
                details);
    }

    private EconomicActivity findActivity(
            Long villageId, Long activityId) {

        return activityRepository
                .findByIdAndVillageId(activityId, villageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Economic activity " + activityId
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
            EconomicActivity activity,
            EconomicActivityRequest request) {

        activity.setNameAr(request.nameAr().trim());
        activity.setNameEn(request.nameEn());
        activity.setActivityType(request.activityType());
        activity.setDescription(request.description());
        activity.setSource(findSource(request.sourceId()));
    }

    private String describe(EconomicActivity activity) {

        return "nameAr=" + activity.getNameAr()
                + ", nameEn=" + activity.getNameEn()
                + ", type=" + activity.getActivityType()
                + ", description=" + activity.getDescription()
                + ", sourceId=" + (
                    activity.getSource() == null
                    ? null
                    : activity.getSource().getId());
    }
}
