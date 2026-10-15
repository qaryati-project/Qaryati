
package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.repository.VillageRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.qaryati.qaryati.exception.VillageNotFoundException;

@Service
public class VillageWorkflowService {

    private final VillageRepository villageRepository;

    public VillageWorkflowService(VillageRepository villageRepository) {
        this.villageRepository = villageRepository;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public Village submitForReview(Long villageId) {
        Village village = getVillage(villageId);

        requireStatus(village, VillageStatus.DRAFT);
        village.setStatus(VillageStatus.PENDING_REVIEW);

        return villageRepository.save(village);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VERIFIER')")
    public Village approve(Long villageId) {
        Village village = getVillage(villageId);

        requireStatus(village, VillageStatus.PENDING_REVIEW);
        village.setStatus(VillageStatus.APPROVED);

        return villageRepository.save(village);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VERIFIER')")
    public Village reject(Long villageId) {
        Village village = getVillage(villageId);

        requireStatus(village, VillageStatus.PENDING_REVIEW);
        village.setStatus(VillageStatus.REJECTED);

        return villageRepository.save(village);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public Village returnToDraft(Long villageId) {
        Village village = getVillage(villageId);

        requireStatus(village, VillageStatus.REJECTED);
        village.setStatus(VillageStatus.DRAFT);

        return villageRepository.save(village);
    }

    private Village getVillage(Long villageId) {
    return villageRepository.findById(villageId)
            .orElseThrow(() -> new VillageNotFoundException(villageId));
}

    private void requireStatus(
            Village village,
            VillageStatus expectedStatus) {

        if (village.getStatus() != expectedStatus) {
            throw new IllegalStateException(
                    "Cannot change village from status "
                            + village.getStatus()
                            + "; expected "
                            + expectedStatus
            );
        }
    }
}
