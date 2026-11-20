
package com.qaryati.qaryati.service;
import com.qaryati.qaryati.geocoding.VillageGeocodingService;


import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.VillageRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VillageService {

    private final VillageRepository villageRepository;
    private final VillageGeocodingService villageGeocodingService;

    public VillageService(
            VillageRepository villageRepository,
            VillageGeocodingService villageGeocodingService) {

        this.villageRepository = villageRepository;
        this.villageGeocodingService = villageGeocodingService;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public Village createVillage(Village village) {
        if (village.getId() != null) {
            throw new IllegalArgumentException(
                    "New village must not have an ID"
            );
        }

        if (village.getNameAr() == null
                || village.getNameAr().isBlank()) {
            throw new IllegalArgumentException(
                    "Arabic village name is required"
            );
        }

        if (village.getSlug() == null
                || village.getSlug().isBlank()) {
            throw new IllegalArgumentException(
                    "Village slug is required"
            );
        }

        if (villageRepository.findBySlug(village.getSlug()).isPresent()) {
            throw new IllegalArgumentException(
                    "Village slug already exists"
            );
        }

        village.setStatus(VillageStatus.DRAFT);

        // Automatically find coordinates if they were not provided
        if (village.getLatitude() == null
                && village.getLongitude() == null) {
            villageGeocodingService.fillCoordinates(village);
        }

        return villageRepository.save(village);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public Page<Village> getVillages(
            String name,
            String governorate,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid page number or page size"
            );
        }

        if (sortBy == null || !java.util.Set.of(
                "nameAr", "nameEn", "governorate", "createdAt"
        ).contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field"
            );
        }

        Sort.Direction sortDirection =
                "desc".equalsIgnoreCase(direction)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        boolean hasName = name != null && !name.isBlank();
        boolean hasGovernorate =
                governorate != null && !governorate.isBlank();

        if (isRegularUser()) {
            return villageRepository.searchByStatusAndFilters(
                    VillageStatus.APPROVED,
                    hasName ? name.trim() : "",
                    hasGovernorate ? governorate.trim() : "",
                    pageable
            );
        }

        if (hasName && hasGovernorate) {
            return villageRepository.searchByAllNamesAndGovernorate(
                    name.trim(),
                    governorate.trim(),
                    pageable
            );
        }

        if (hasName) {
            return villageRepository.searchByAllNames(
                    name.trim(),
                    pageable
            );
        }

        if (hasGovernorate) {
            return villageRepository.findByGovernorateIgnoreCase(
                    governorate.trim(),
                    pageable
            );
        }

        return villageRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR', 'VERIFIER', 'USER')")
    public Village getVillageById(Long villageId) {
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() ->
                        new VillageNotFoundException(villageId)
                );

        if (isRegularUser()
                && village.getStatus() != VillageStatus.APPROVED) {
            throw new VillageNotFoundException(villageId);
        }

        return village;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public Village updateVillage(
            Long villageId,
            Village updatedVillage) {

        Village existingVillage = villageRepository.findById(villageId)
                .orElseThrow(() ->
                        new VillageNotFoundException(villageId)
                );

        if (existingVillage.getStatus() != VillageStatus.DRAFT
                && existingVillage.getStatus() != VillageStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only DRAFT or REJECTED villages can be edited"
            );
        }

        if (updatedVillage.getNameAr() == null
                || updatedVillage.getNameAr().isBlank()) {
            throw new IllegalArgumentException(
                    "Arabic village name is required"
            );
        }

        if (updatedVillage.getSlug() == null
                || updatedVillage.getSlug().isBlank()) {
            throw new IllegalArgumentException(
                    "Village slug is required"
            );
        }

        String newSlug = updatedVillage.getSlug().trim();

        villageRepository.findBySlug(newSlug)
                .ifPresent(village -> {
                    if (!village.getId().equals(villageId)) {
                        throw new IllegalArgumentException(
                                "Village slug already exists"
                        );
                    }
                });

        existingVillage.setNameAr(updatedVillage.getNameAr().trim());
        existingVillage.setNameEn(updatedVillage.getNameEn());
        existingVillage.setSlug(newSlug);
        existingVillage.setDescription(updatedVillage.getDescription());
        existingVillage.setGovernorate(updatedVillage.getGovernorate());
        existingVillage.setMunicipality(updatedVillage.getMunicipality());
        existingVillage.setLocationDescription(updatedVillage.getLocationDescription());
        existingVillage.setLatitude(updatedVillage.getLatitude());
        existingVillage.setLongitude(updatedVillage.getLongitude());
        existingVillage.setOldNames(updatedVillage.getOldNames());
        existingVillage.setNameOrigin(updatedVillage.getNameOrigin());

        return villageRepository.save(existingVillage);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteVillage(Long villageId) {
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() ->
                        new VillageNotFoundException(villageId)
                );

        if (village.getStatus() != VillageStatus.DRAFT
                && village.getStatus() != VillageStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only DRAFT or REJECTED villages can be deleted"
            );
        }

        villageRepository.delete(village);
    }

    private boolean isRegularUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        boolean hasUserRole = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")
                );

        boolean hasStaffRole = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_EDITOR")
                        || authority.getAuthority().equals("ROLE_VERIFIER")
                );

        return hasUserRole && !hasStaffRole;
    }
}
