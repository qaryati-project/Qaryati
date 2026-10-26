package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.VillageRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class VillageAccessControlTests {

    @Autowired
    private VillageService villageService;

    @Autowired
    private VillageRepository villageRepository;

    private Village approvedVillage;
    private Village draftVillage;
    private Village pendingVillage;
    private Village rejectedVillage;

    @BeforeEach
    void setUp() {

        approvedVillage = createVillage(
                "قرية معتمدة",
                "Approved Village",
                "approved-access-test",
                VillageStatus.APPROVED
        );

        draftVillage = createVillage(
                "قرية مسودة",
                "Draft Village",
                "draft-access-test",
                VillageStatus.DRAFT
        );

        pendingVillage = createVillage(
                "قرية قيد المراجعة",
                "Pending Village",
                "pending-access-test",
                VillageStatus.PENDING_REVIEW
        );

        rejectedVillage = createVillage(
                "قرية مرفوضة",
                "Rejected Village",
                "rejected-access-test",
                VillageStatus.REJECTED
        );
    }

    @Test
    void userCanOnlySeeApprovedVillages() {

        authenticateAs("ROLE_USER");

        Page<Village> result = villageService.getVillages(
                null, null, 0, 10, "nameAr", "asc"
        );

        assertTrue(result.getContent().stream()
                .allMatch(village ->
                        village.getStatus() == VillageStatus.APPROVED
                ));

        assertTrue(result.getContent().stream()
                .anyMatch(village ->
                        village.getId().equals(approvedVillage.getId())
                ));

        assertFalse(result.getContent().stream()
                .anyMatch(village ->
                        village.getId().equals(draftVillage.getId())
                ));

        assertFalse(result.getContent().stream()
                .anyMatch(village ->
                        village.getId().equals(pendingVillage.getId())
                ));

        assertFalse(result.getContent().stream()
                .anyMatch(village ->
                        village.getId().equals(rejectedVillage.getId())
                ));
    }

    @Test
    void userCanViewApprovedVillageDetails() {

        authenticateAs("ROLE_USER");

        Village result = villageService.getVillageById(
                approvedVillage.getId()
        );

        assertEquals(
                VillageStatus.APPROVED,
                result.getStatus()
        );
    }

    @Test
    void userCannotViewUnapprovedVillageDetails() {

        authenticateAs("ROLE_USER");

        assertThrows(
                VillageNotFoundException.class,
                () -> villageService.getVillageById(draftVillage.getId())
        );

        assertThrows(
                VillageNotFoundException.class,
                () -> villageService.getVillageById(pendingVillage.getId())
        );

        assertThrows(
                VillageNotFoundException.class,
                () -> villageService.getVillageById(rejectedVillage.getId())
        );
    }

    @Test
    void editorCanViewDraftVillage() {

        authenticateAs("ROLE_EDITOR");

        Village result = villageService.getVillageById(
                draftVillage.getId()
        );

        assertEquals(
                VillageStatus.DRAFT,
                result.getStatus()
        );
    }

    @Test
    void verifierCanViewPendingVillage() {

        authenticateAs("ROLE_VERIFIER");

        Village result = villageService.getVillageById(
                pendingVillage.getId()
        );

        assertEquals(
                VillageStatus.PENDING_REVIEW,
                result.getStatus()
        );
    }

    @Test
    void adminCanViewAllVillageStatuses() {

        authenticateAs("ROLE_ADMIN");

        assertNotNull(
                villageService.getVillageById(approvedVillage.getId())
        );

        assertNotNull(
                villageService.getVillageById(draftVillage.getId())
        );

        assertNotNull(
                villageService.getVillageById(pendingVillage.getId())
        );

        assertNotNull(
                villageService.getVillageById(rejectedVillage.getId())
        );
    }

    private Village createVillage(
            String nameAr,
            String nameEn,
            String slug,
            VillageStatus status) {

        Village village = new Village();

        village.setNameAr(nameAr);
        village.setNameEn(nameEn);
        village.setSlug(slug);
        village.setGovernorate("Nablus");
        village.setStatus(status);

        return villageRepository.saveAndFlush(village);
    }

    private void authenticateAs(String role) {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "test-user",
                        "password",
                        List.of(new SimpleGrantedAuthority(role))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}