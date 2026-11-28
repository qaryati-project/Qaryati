package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.VillageHistoryRequest;
import com.qaryati.qaryati.dto.VillageHistoryResponse;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.entity.VillageHistory;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.SourceRepository;
import com.qaryati.qaryati.repository.VillageHistoryRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VillageHistoryService {

    private static final String ENTITY_TYPE = "VILLAGE_HISTORY";

    private final VillageHistoryRepository historyRepository;
    private final SourceRepository sourceRepository;
    private final VillageAccessGuard villageAccessGuard;
    private final AuditService auditService;

    public VillageHistoryService(
            VillageHistoryRepository historyRepository,
            SourceRepository sourceRepository,
            VillageAccessGuard villageAccessGuard,
            AuditService auditService) {

        this.historyRepository = historyRepository;
        this.sourceRepository = sourceRepository;
        this.villageAccessGuard = villageAccessGuard;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public VillageHistoryResponse getHistory(Long villageId) {
        villageAccessGuard.requireVisibleVillage(villageId);

        return VillageHistoryResponse.from(villageId, findHistory(villageId));
    }

    /**
     * Creates the overview of a village, or replaces it if one exists.
     * A village has at most one overview (UNIQUE village_id).
     */
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public VillageHistoryResponse save(
            Long villageId, VillageHistoryRequest request) {

        Village village = villageAccessGuard.requireWritableVillage(villageId);

        VillageHistory history = historyRepository.findByVillageId(villageId)
                .orElse(null);

        boolean isNew = history == null;
        String before = isNew ? null : describe(history);

        if (isNew) {
            history = new VillageHistory();
            history.setVillage(village);
            history.setCreatedBy(auditService.currentUsername());
        } else {
            history.setUpdatedBy(auditService.currentUsername());
        }

        history.setOverview(request.overview().trim());
        history.setSource(resolveSource(request.sourceId()));

        VillageHistory saved = historyRepository.saveAndFlush(history);

        if (isNew) {
            auditService.record(ENTITY_TYPE, saved.getId(), "CREATED",
                    "village=" + villageId + ", " + describe(saved));
        } else {
            auditService.record(ENTITY_TYPE, saved.getId(), "UPDATED",
                    "before: " + before + "; after: " + describe(saved));
        }

        return VillageHistoryResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long villageId) {
        villageAccessGuard.requireWritableVillage(villageId);
        VillageHistory history = findHistory(villageId);

        String details = "village=" + villageId + ", " + describe(history);

        historyRepository.delete(history);
        historyRepository.flush();

        auditService.record(ENTITY_TYPE, history.getId(), "DELETED", details);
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

    private VillageHistory findHistory(Long villageId) {
        return historyRepository.findByVillageId(villageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No historical overview for village " + villageId));
    }

    // The overview text itself can be long: the audit trail keeps its length only.
    private String describe(VillageHistory history) {
        return "overviewLength=" + history.getOverview().length()
                + ", sourceId="
                + (history.getSource() == null
                        ? null : history.getSource().getId());
    }
}