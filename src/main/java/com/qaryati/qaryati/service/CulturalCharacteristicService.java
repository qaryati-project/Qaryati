package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.CulturalCharacteristicRequest;
import com.qaryati.qaryati.dto.CulturalCharacteristicResponse;
import com.qaryati.qaryati.entity.CulturalCharacteristic;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.CulturalCharacteristicType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.CulturalCharacteristicRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CulturalCharacteristicService {

    private static final String ENTITY_TYPE = "CULTURAL_CHARACTERISTIC";

    private final CulturalCharacteristicRepository characteristicRepository;
    private final SourceRepository sourceRepository;
    private final VillageAccessGuard villageAccessGuard;
    private final AuditService auditService;

    public CulturalCharacteristicService(
            CulturalCharacteristicRepository characteristicRepository,
            SourceRepository sourceRepository,
            VillageAccessGuard villageAccessGuard,
            AuditService auditService) {

        this.characteristicRepository = characteristicRepository;
        this.sourceRepository = sourceRepository;
        this.villageAccessGuard = villageAccessGuard;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public List<CulturalCharacteristicResponse> getAll(
            Long villageId, CulturalCharacteristicType type) {

        villageAccessGuard.requireVisibleVillage(villageId);

        List<CulturalCharacteristic> characteristics = type == null
                ? characteristicRepository.findByVillageIdOrderByIdAsc(villageId)
                : characteristicRepository
                    .findByVillageIdAndCharacteristicTypeOrderByIdAsc(
                            villageId, type);

        return characteristics.stream()
                .map(characteristic ->
                        CulturalCharacteristicResponse.from(
                                villageId, characteristic))
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public CulturalCharacteristicResponse getById(
            Long villageId, Long characteristicId) {

        villageAccessGuard.requireVisibleVillage(villageId);

        return CulturalCharacteristicResponse.from(
                villageId, findCharacteristic(villageId, characteristicId));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public CulturalCharacteristicResponse create(
            Long villageId, CulturalCharacteristicRequest request) {

        Village village =
                villageAccessGuard.requireWritableVillage(villageId);

        CulturalCharacteristic characteristic = new CulturalCharacteristic();

        characteristic.setVillage(village);
        applyRequest(characteristic, request);
        characteristic.setCreatedBy(auditService.currentUsername());

        CulturalCharacteristic saved =
                characteristicRepository.saveAndFlush(characteristic);

        auditService.record(
                ENTITY_TYPE,
                saved.getId(),
                "CREATED",
                "village=" + villageId + ", " + describe(saved));

        return CulturalCharacteristicResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public CulturalCharacteristicResponse update(
            Long villageId,
            Long characteristicId,
            CulturalCharacteristicRequest request) {

        villageAccessGuard.requireWritableVillage(villageId);

        CulturalCharacteristic characteristic =
                findCharacteristic(villageId, characteristicId);

        String before = describe(characteristic);

        applyRequest(characteristic, request);
        characteristic.setUpdatedBy(auditService.currentUsername());

        CulturalCharacteristic saved =
                characteristicRepository.saveAndFlush(characteristic);

        auditService.record(
                ENTITY_TYPE,
                saved.getId(),
                "UPDATED",
                "before: " + before + "; after: " + describe(saved));

        return CulturalCharacteristicResponse.from(villageId, saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long villageId, Long characteristicId) {

        villageAccessGuard.requireWritableVillage(villageId);

        CulturalCharacteristic characteristic =
                findCharacteristic(villageId, characteristicId);

        String details =
                "village=" + villageId + ", " + describe(characteristic);

        characteristicRepository.delete(characteristic);
        characteristicRepository.flush();

        auditService.record(
                ENTITY_TYPE,
                characteristicId,
                "DELETED",
                details);
    }

    private CulturalCharacteristic findCharacteristic(
            Long villageId, Long characteristicId) {

        return characteristicRepository
                .findByIdAndVillageId(characteristicId, villageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cultural characteristic " + characteristicId
                        + " not found for village " + villageId));
    }

    // The source is optional; when given, it must exist.
    private Source findSource(Long sourceId) {

        if (sourceId == null) {
            return null;
        }

        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source " + sourceId + " not found"));
    }

    private void applyRequest(
            CulturalCharacteristic characteristic,
            CulturalCharacteristicRequest request) {

        characteristic.setNameAr(request.nameAr().trim());
        characteristic.setNameEn(request.nameEn());
        characteristic.setCharacteristicType(request.characteristicType());
        characteristic.setDescription(request.description());
        characteristic.setSource(findSource(request.sourceId()));
    }

    private String describe(CulturalCharacteristic characteristic) {

        return "nameAr=" + characteristic.getNameAr()
                + ", nameEn=" + characteristic.getNameEn()
                + ", type=" + characteristic.getCharacteristicType()
                + ", description=" + characteristic.getDescription()
                + ", sourceId=" + (
                    characteristic.getSource() == null
                    ? null
                    : characteristic.getSource().getId());
    }
}