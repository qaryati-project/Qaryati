package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.HistoricalEventRequest;
import com.qaryati.qaryati.dto.HistoricalEventResponse;
import com.qaryati.qaryati.entity.HistoricalEvent;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.HistoricalEventRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HistoricalEventService {

    private static final String ENTITY_TYPE = "HISTORICAL_EVENT";

    private final HistoricalEventRepository eventRepository;
    private final SourceRepository sourceRepository;
    private final VillageAccessGuard villageAccessGuard;
    private final AuditService auditService;

    public HistoricalEventService(
            HistoricalEventRepository eventRepository,
            SourceRepository sourceRepository,
            VillageAccessGuard villageAccessGuard,
            AuditService auditService) {

        this.eventRepository = eventRepository;
        this.sourceRepository = sourceRepository;
        this.villageAccessGuard = villageAccessGuard;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<HistoricalEventResponse> getTimeline(Long villageId) {
        villageAccessGuard.requireVisibleVillage(villageId);

        return eventRepository
                .findByVillageIdOrderByStartYearAscIdAsc(villageId)
                .stream()
                .map(event -> HistoricalEventResponse.from(villageId, event))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public HistoricalEventResponse create(
            Long villageId, HistoricalEventRequest request) {

        Village village = villageAccessGuard.requireWritableVillage(villageId);

        validate(request);

        HistoricalEvent event = new HistoricalEvent();
        event.setVillage(village);
        apply(event, request);
        event.setCreatedBy(auditService.currentUsername());

        HistoricalEvent saved = eventRepository.saveAndFlush(event);

        auditService.record(ENTITY_TYPE, saved.getId(), "CREATED",
                "village=" + villageId + ", " + describe(saved));

        return HistoricalEventResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public HistoricalEventResponse update(
            Long villageId, Long eventId, HistoricalEventRequest request) {

        villageAccessGuard.requireWritableVillage(villageId);
        HistoricalEvent event = findEvent(villageId, eventId);

        validate(request);

        String before = describe(event);

        apply(event, request);
        event.setUpdatedBy(auditService.currentUsername());

        HistoricalEvent saved = eventRepository.saveAndFlush(event);

        auditService.record(ENTITY_TYPE, saved.getId(), "UPDATED",
                "before: " + before + "; after: " + describe(saved));

        return HistoricalEventResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long villageId, Long eventId) {
        villageAccessGuard.requireWritableVillage(villageId);
        HistoricalEvent event = findEvent(villageId, eventId);

        String details = "village=" + villageId + ", " + describe(event);

        eventRepository.delete(event);
        eventRepository.flush();

        auditService.record(ENTITY_TYPE, eventId, "DELETED", details);
    }

    private void validate(HistoricalEventRequest request) {
        if (request.endYear() != null
                && request.endYear() < request.startYear()) {
            throw new IllegalArgumentException(
                    "End year cannot be before start year");
        }
    }

    private void apply(HistoricalEvent event, HistoricalEventRequest request) {
        event.setTitle(request.title().trim());
        event.setDescription(request.description());
        event.setStartYear(request.startYear());
        event.setEndYear(request.endYear());
        event.setSource(resolveSource(request.sourceId()));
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

    private HistoricalEvent findEvent(Long villageId, Long eventId) {
        return eventRepository.findByIdAndVillageId(eventId, villageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Historical event " + eventId
                                + " not found for village " + villageId));
    }

    private String describe(HistoricalEvent event) {
        return "title=" + event.getTitle()
                + ", startYear=" + event.getStartYear()
                + ", endYear=" + event.getEndYear()
                + ", sourceId="
                + (event.getSource() == null ? null : event.getSource().getId());
    }
}