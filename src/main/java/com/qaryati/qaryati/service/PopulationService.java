package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.LatestPopulationResponse;
import com.qaryati.qaryati.dto.PopulationRecordRequest;
import com.qaryati.qaryati.dto.PopulationRecordResponse;
import com.qaryati.qaryati.entity.PopulationRecord;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.PopulationStatus;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.PopulationRecordRepository;
import com.qaryati.qaryati.repository.SourceRepository;
import com.qaryati.qaryati.repository.VillageRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.Year;
import java.util.List;

/**
 * Population is modelled as a history of records, never as a single number.
 *
 * Consistency rules:
 *  - every record needs a source;
 *  - year is between 1500 and the current year, value between 0 and 1,000,000;
 *  - the same source cannot give two values for the same village and year;
 *  - conflict strategy: records are never silently overwritten. If different
 *    sources give different values for the same year, all non-verified records
 *    of that year are flagged DISPUTED until a verifier confirms one of them;
 *  - editing a VERIFIED record resets it to UNVERIFIED (it must be re-checked).
 */
@Service
public class PopulationService {

    private static final String ENTITY_TYPE = "POPULATION_RECORD";

    private final PopulationRecordRepository populationRepository;
    private final SourceRepository sourceRepository;
    private final VillageRepository villageRepository;
    private final VillageAccessGuard villageAccessGuard;
    private final AuditService auditService;

    public PopulationService(
            PopulationRecordRepository populationRepository,
            SourceRepository sourceRepository,
            VillageRepository villageRepository,
            VillageAccessGuard villageAccessGuard,
            AuditService auditService) {

        this.populationRepository = populationRepository;
        this.sourceRepository = sourceRepository;
        this.villageRepository = villageRepository;
        this.villageAccessGuard = villageAccessGuard;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<PopulationRecordResponse> getHistory(Long villageId) {
        villageAccessGuard.requireVisibleVillage(villageId);

        return populationRepository
                .findByVillageIdOrderByReferenceYearAscIdAsc(villageId)
                .stream()
                .map(record -> PopulationRecordResponse.from(villageId, record))
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<LatestPopulationResponse> getLatestPerVillage(String governorate) {
        String statusFilter = villageAccessGuard.isRegularUser()
                ? VillageStatus.APPROVED.name()
                : "";

        String governorateFilter =
                governorate == null ? "" : governorate.trim();

        return populationRepository
                .findLatestPerVillage(statusFilter, governorateFilter)
                .stream()
                .map(view -> new LatestPopulationResponse(
                        view.getVillageId(),
                        view.getVillageName(),
                        view.getPopulation(),
                        view.getReferenceYear(),
                        view.getStatus()))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public PopulationRecordResponse create(
            Long villageId, PopulationRecordRequest request) {

                Village village = villageAccessGuard.requireWritableVillage(villageId);



        validate(request);
        Source source = findSource(request.sourceId());

        if (populationRepository.existsByVillageIdAndReferenceYearAndSourceId(
                villageId, request.referenceYear(), request.sourceId())) {
            throw new IllegalStateException(
                    "This source already has a record for this village and year; update it instead");
        }

        PopulationRecord record = new PopulationRecord();
        record.setVillage(village);
        record.setSource(source);
        record.setPopulation(request.population());
        record.setReferenceYear(request.referenceYear());
        record.setNotes(request.notes());
        record.setStatus(PopulationStatus.UNVERIFIED);
        record.setCreatedBy(auditService.currentUsername());

        PopulationRecord saved = populationRepository.saveAndFlush(record);

        auditService.record(ENTITY_TYPE, saved.getId(), "CREATED",
                "village=" + villageId + ", " + describe(saved));

        reevaluateStatuses(villageId, saved.getReferenceYear());

        return PopulationRecordResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public PopulationRecordResponse update(
            Long villageId, Long recordId, PopulationRecordRequest request) {

        villageAccessGuard.requireWritableVillage(villageId);
        PopulationRecord record = findRecord(villageId, recordId);

        validate(request);
        Source source = findSource(request.sourceId());

        boolean duplicate = populationRepository
                .findByVillageIdAndReferenceYear(villageId, request.referenceYear())
                .stream()
                .anyMatch(other -> !other.getId().equals(recordId)
                        && other.getSource().getId().equals(request.sourceId()));

        if (duplicate) {
            throw new IllegalStateException(
                    "This source already has a record for this village and year");
        }

        int oldYear = record.getReferenceYear();
        String before = describe(record);

        record.setSource(source);
        record.setPopulation(request.population());
        record.setReferenceYear(request.referenceYear());
        record.setNotes(request.notes());
        record.setUpdatedBy(auditService.currentUsername());

        if (record.getStatus() == PopulationStatus.VERIFIED) {
            record.setStatus(PopulationStatus.UNVERIFIED);
            record.setVerifiedBy(null);
            record.setVerifiedAt(null);
        }

        PopulationRecord saved = populationRepository.saveAndFlush(record);

        auditService.record(ENTITY_TYPE, saved.getId(), "UPDATED",
                "before: " + before + "; after: " + describe(saved));

        reevaluateStatuses(villageId, oldYear);
        if (oldYear != saved.getReferenceYear()) {
            reevaluateStatuses(villageId, saved.getReferenceYear());
        }

        return PopulationRecordResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VERIFIER')")
    public PopulationRecordResponse verify(Long villageId, Long recordId) {
        PopulationRecord record = findRecord(villageId, recordId);

        if (record.getStatus() == PopulationStatus.VERIFIED) {
            throw new IllegalStateException("Record is already verified");
        }

        boolean conflictsWithVerified = populationRepository
                .findByVillageIdAndReferenceYear(villageId, record.getReferenceYear())
                .stream()
                .anyMatch(other -> !other.getId().equals(recordId)
                        && other.getStatus() == PopulationStatus.VERIFIED
                        && other.getPopulation() != record.getPopulation());

        if (conflictsWithVerified) {
            throw new IllegalStateException(
                    "Another verified record with a different value already exists for this year");
        }

        record.setStatus(PopulationStatus.VERIFIED);
        record.setVerifiedBy(auditService.currentUsername());
        record.setVerifiedAt(OffsetDateTime.now());

        PopulationRecord saved = populationRepository.saveAndFlush(record);

        auditService.record(ENTITY_TYPE, saved.getId(), "VERIFIED",
                describe(saved));

        reevaluateStatuses(villageId, saved.getReferenceYear());

        return PopulationRecordResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long villageId, Long recordId) {
                villageAccessGuard.requireWritableVillage(villageId);
        PopulationRecord record = findRecord(villageId, recordId);

        int year = record.getReferenceYear();
        String details = "village=" + villageId + ", " + describe(record);

        populationRepository.delete(record);
        populationRepository.flush();

        auditService.record(ENTITY_TYPE, recordId, "DELETED", details);

        reevaluateStatuses(villageId, year);
    }

    /**
     * Re-computes DISPUTED / UNVERIFIED for all non-verified records of one
     * village-year. VERIFIED records are never changed here.
     */
    private void reevaluateStatuses(Long villageId, int year) {
        List<PopulationRecord> records = populationRepository
                .findByVillageIdAndReferenceYear(villageId, year);

        long distinctValues = records.stream()
                .map(PopulationRecord::getPopulation)
                .distinct()
                .count();

        PopulationStatus target = distinctValues > 1
                ? PopulationStatus.DISPUTED
                : PopulationStatus.UNVERIFIED;

        for (PopulationRecord record : records) {
            if (record.getStatus() != PopulationStatus.VERIFIED
                    && record.getStatus() != target) {

                PopulationStatus old = record.getStatus();
                record.setStatus(target);
                populationRepository.save(record);

                auditService.record(ENTITY_TYPE, record.getId(),
                        "STATUS_CHANGED",
                        "status " + old + " -> " + target
                                + " (sources disagree for year " + year + ")");
            }
        }
    }

    private void validate(PopulationRecordRequest request) {
        if (request.referenceYear() > Year.now().getValue()) {
            throw new IllegalArgumentException(
                    "Reference year cannot be in the future");
        }
    }

    private Source findSource(Long sourceId) {
        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source " + sourceId + " not found"));
    }

    private PopulationRecord findRecord(Long villageId, Long recordId) {
        return populationRepository.findByIdAndVillageId(recordId, villageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Population record " + recordId
                                + " not found for village " + villageId));
    }

    private String describe(PopulationRecord record) {
        return "population=" + record.getPopulation()
                + ", year=" + record.getReferenceYear()
                + ", sourceId=" + record.getSource().getId()
                + ", status=" + record.getStatus();
    }
}
