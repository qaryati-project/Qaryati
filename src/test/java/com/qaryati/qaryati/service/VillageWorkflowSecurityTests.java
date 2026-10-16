
package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.repository.VillageRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
class VillageWorkflowSecurityTests {

    @Autowired
    private VillageWorkflowService villageWorkflowService;

    @Autowired
    private VillageRepository villageRepository;

    private Village village;

    @BeforeEach
    void setUp() {
        village = new Village();
        village.setNameAr("قرية اختبار");
        village.setNameEn("Test Village");
        village.setSlug("test-village-security");
        village.setStatus(VillageStatus.DRAFT);

        village = villageRepository.saveAndFlush(village);
    }

    @Test
    void editorCanSubmitVillageForReview() {
        authenticateAs("ROLE_EDITOR");

        Village result =
                villageWorkflowService.submitForReview(village.getId());

        assertEquals(VillageStatus.PENDING_REVIEW, result.getStatus());
    }

    @Test
    void editorCannotApproveVillage() {
        village.setStatus(VillageStatus.PENDING_REVIEW);
        village = villageRepository.saveAndFlush(village);

        authenticateAs("ROLE_EDITOR");

        assertThrows(
                AccessDeniedException.class,
                () -> villageWorkflowService.approve(village.getId())
        );
    }

    @Test
    void verifierCanApproveVillage() {
        village.setStatus(VillageStatus.PENDING_REVIEW);
        village = villageRepository.saveAndFlush(village);

        authenticateAs("ROLE_VERIFIER");

        Village result =
                villageWorkflowService.approve(village.getId());

        assertEquals(VillageStatus.APPROVED, result.getStatus());
    }

    
@Test
void userCannotSubmitVillageForReview() {
    authenticateAs("ROLE_USER");

    assertThrows(
            AccessDeniedException.class,
            () -> villageWorkflowService.submitForReview(village.getId())
    );

    assertEquals(
            VillageStatus.DRAFT,
            villageRepository.findById(village.getId())
                    .orElseThrow()
                    .getStatus()
    );
}


@Test
void userCannotApproveVillage() {
    village.setStatus(VillageStatus.PENDING_REVIEW);
    village = villageRepository.saveAndFlush(village);

    authenticateAs("ROLE_USER");

    Long villageId = village.getId();

    assertThrows(
            AccessDeniedException.class,
            () -> villageWorkflowService.approve(villageId)
    );

    assertEquals(
            VillageStatus.PENDING_REVIEW,
            villageRepository.findById(villageId)
                    .orElseThrow()
                    .getStatus()
    );
}


@Test
void userCannotRejectVillage() {
    village.setStatus(VillageStatus.PENDING_REVIEW);
    village = villageRepository.saveAndFlush(village);

    authenticateAs("ROLE_USER");

    Long villageId = village.getId();

    assertThrows(
            AccessDeniedException.class,
            () -> villageWorkflowService.reject(villageId)
    );

    assertEquals(
            VillageStatus.PENDING_REVIEW,
            villageRepository.findById(villageId)
                    .orElseThrow()
                    .getStatus()
    );
}


@Test
void userCannotReturnVillageToDraft() {
    village.setStatus(VillageStatus.REJECTED);
    village = villageRepository.saveAndFlush(village);

    authenticateAs("ROLE_USER");

    Long villageId = village.getId();

    assertThrows(
            AccessDeniedException.class,
            () -> villageWorkflowService.returnToDraft(villageId)
    );

    assertEquals(
            VillageStatus.REJECTED,
            villageRepository.findById(villageId)
                    .orElseThrow()
                    .getStatus()
    );
}


@Test
void adminCanSubmitVillageForReview() {
    authenticateAs("ROLE_ADMIN");

    Village result =
            villageWorkflowService.submitForReview(village.getId());

    assertEquals(
            VillageStatus.PENDING_REVIEW,
            result.getStatus()
    );
}


@Test
void adminCanApproveVillage() {
    village.setStatus(VillageStatus.PENDING_REVIEW);
    village = villageRepository.saveAndFlush(village);

    authenticateAs("ROLE_ADMIN");

    Village result =
            villageWorkflowService.approve(village.getId());

    assertEquals(
            VillageStatus.APPROVED,
            result.getStatus()
    );
}


@Test
void adminCanRejectVillage() {
    village.setStatus(VillageStatus.PENDING_REVIEW);
    village = villageRepository.saveAndFlush(village);

    authenticateAs("ROLE_ADMIN");

    Village result =
            villageWorkflowService.reject(village.getId());

    assertEquals(
            VillageStatus.REJECTED,
            result.getStatus()
    );
}


@Test
void adminCanReturnVillageToDraft() {
    village.setStatus(VillageStatus.REJECTED);
    village = villageRepository.saveAndFlush(village);

    authenticateAs("ROLE_ADMIN");

    Village result =
            villageWorkflowService.returnToDraft(village.getId());

    assertEquals(
            VillageStatus.DRAFT,
            result.getStatus()
    );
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

    @org.junit.jupiter.api.AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}
