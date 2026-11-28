package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.VillageRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Applies the same visibility rule as VillageService: a regular USER can only
 * see APPROVED villages (and everything attached to them). Child resources
 * (population, history, landmarks...) call this before reading.
 */
@Component
public class VillageAccessGuard {

    private final VillageRepository villageRepository;

    public VillageAccessGuard(VillageRepository villageRepository) {
        this.villageRepository = villageRepository;
    }

    public Village requireVisibleVillage(Long villageId) {
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() -> new VillageNotFoundException(villageId));

        if (isRegularUser() && village.getStatus() != VillageStatus.APPROVED) {
            throw new VillageNotFoundException(villageId);
        }

        return village;
    }
    public Village requireWritableVillage(Long villageId) {
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() -> new VillageNotFoundException(villageId));

        if (village.getStatus() != VillageStatus.DRAFT
                && village.getStatus() != VillageStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only DRAFT or REJECTED villages can be modified"
            );
        }

        return village;
    }
    public boolean isRegularUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        boolean hasUserRole = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        boolean hasStaffRole = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                        || a.getAuthority().equals("ROLE_EDITOR")
                        || a.getAuthority().equals("ROLE_VERIFIER"));

        return hasUserRole && !hasStaffRole;
    }
}
