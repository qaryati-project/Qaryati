package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.SourceRequest;
import com.qaryati.qaryati.dto.SourceResponse;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.HistoricalEventRepository;
import com.qaryati.qaryati.repository.LandmarkRepository;
import com.qaryati.qaryati.repository.PopulationRecordRepository;
import com.qaryati.qaryati.repository.SourceRepository;
import com.qaryati.qaryati.repository.EconomicActivityRepository;
import com.qaryati.qaryati.repository.PublicFacilityRepository;
import com.qaryati.qaryati.repository.CulturalCharacteristicRepository;
import com.qaryati.qaryati.repository.VillageHistoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SourceService {

    private static final String ENTITY_TYPE = "SOURCE";

    private final SourceRepository sourceRepository;
    private final PopulationRecordRepository populationRecordRepository;
    private final HistoricalEventRepository historicalEventRepository;
    private final LandmarkRepository landmarkRepository;
    private final VillageHistoryRepository villageHistoryRepository;
    private final EconomicActivityRepository economicActivityRepository;
    private final PublicFacilityRepository publicFacilityRepository;
    private final CulturalCharacteristicRepository culturalCharacteristicRepository;
    private final AuditService auditService;

    public SourceService(
            SourceRepository sourceRepository,
            PopulationRecordRepository populationRecordRepository,
            HistoricalEventRepository historicalEventRepository,
            LandmarkRepository landmarkRepository,
            VillageHistoryRepository villageHistoryRepository,
            EconomicActivityRepository economicActivityRepository,
            PublicFacilityRepository publicFacilityRepository,
            CulturalCharacteristicRepository culturalCharacteristicRepository,
            AuditService auditService) {

        this.sourceRepository = sourceRepository;
        this.populationRecordRepository = populationRecordRepository;
        this.historicalEventRepository = historicalEventRepository;
        this.landmarkRepository = landmarkRepository;
        this.villageHistoryRepository = villageHistoryRepository;
        this.economicActivityRepository = economicActivityRepository;
        this.publicFacilityRepository = publicFacilityRepository;
        this.culturalCharacteristicRepository = culturalCharacteristicRepository;
        this.auditService = auditService;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public SourceResponse create(SourceRequest request) {
        Source source = new Source();
        apply(source, request);
        source.setCreatedBy(auditService.currentUsername());

        Source saved = sourceRepository.save(source);

        auditService.record(ENTITY_TYPE, saved.getId(), "CREATED",
                "title=" + saved.getTitle() + ", type=" + saved.getSourceType());

        return SourceResponse.from(saved);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public Page<SourceResponse> list(String title, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid page number or page size");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("title"));

        Page<Source> result = (title == null || title.isBlank())
                ? sourceRepository.findAll(pageable)
                : sourceRepository.findByTitleContainingIgnoreCase(
                        title.trim(), pageable);

        return result.map(SourceResponse::from);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public SourceResponse get(Long sourceId) {
        return SourceResponse.from(find(sourceId));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public SourceResponse update(Long sourceId, SourceRequest request) {
        Source source = find(sourceId);
        String before = describe(source);

        apply(source, request);
        Source saved = sourceRepository.save(source);

        auditService.record(ENTITY_TYPE, saved.getId(), "UPDATED",
                "before: " + before + "; after: " + describe(saved));

        return SourceResponse.from(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long sourceId) {
        Source source = find(sourceId);

        if (isReferenced(sourceId)) {
            throw new IllegalStateException(
                    "Source is referenced by existing records and cannot be deleted");
        }

        sourceRepository.delete(source);

        auditService.record(ENTITY_TYPE, sourceId, "DELETED",
                "title=" + source.getTitle());
    }

    private boolean isReferenced(Long sourceId) {
        return populationRecordRepository.existsBySourceId(sourceId)
                || historicalEventRepository.existsBySourceId(sourceId)
                || landmarkRepository.existsBySourceId(sourceId)
                || villageHistoryRepository.existsBySourceId(sourceId)
                || economicActivityRepository.existsBySourceId(sourceId)
                || publicFacilityRepository.existsBySourceId(sourceId)
                || culturalCharacteristicRepository.existsBySourceId(sourceId);
    }

    private Source find(Long sourceId) {
        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source " + sourceId + " not found"));
    }

    private void apply(Source source, SourceRequest request) {
        source.setTitle(request.title().trim());
        source.setSourceType(request.sourceType());
        source.setAuthor(request.author());
        source.setPublisher(request.publisher());
        source.setPublicationYear(request.publicationYear());
        source.setUrl(request.url());
    }

    private String describe(Source source) {
        return "title=" + source.getTitle()
                + ", type=" + source.getSourceType()
                + ", author=" + source.getAuthor()
                + ", year=" + source.getPublicationYear()
                + ", url=" + source.getUrl();
    }
}
