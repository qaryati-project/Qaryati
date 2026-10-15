
package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.VillageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VillageWorkflowServiceTests {

    @Mock
    private VillageRepository villageRepository;

    @InjectMocks
    private VillageWorkflowService villageWorkflowService;

    private Village village;

    @BeforeEach
    void setUp() {
        village = new Village();
        village.setStatus(VillageStatus.DRAFT);
    }

    @Test
    void submitForReviewChangesDraftToPendingReview() {
        when(villageRepository.findById(1L))
                .thenReturn(Optional.of(village));

        villageWorkflowService.submitForReview(1L);

        assertEquals(VillageStatus.PENDING_REVIEW, village.getStatus());
        verify(villageRepository).save(village);
    }

    @Test
    void approveChangesPendingReviewToApproved() {
        village.setStatus(VillageStatus.PENDING_REVIEW);

        when(villageRepository.findById(1L))
                .thenReturn(Optional.of(village));

        villageWorkflowService.approve(1L);

        assertEquals(VillageStatus.APPROVED, village.getStatus());
        verify(villageRepository).save(village);
    }

    @Test
    void rejectChangesPendingReviewToRejected() {
        village.setStatus(VillageStatus.PENDING_REVIEW);

        when(villageRepository.findById(1L))
                .thenReturn(Optional.of(village));

        villageWorkflowService.reject(1L);

        assertEquals(VillageStatus.REJECTED, village.getStatus());
        verify(villageRepository).save(village);
    }

    @Test
    void cannotApproveVillageThatIsStillDraft() {
        when(villageRepository.findById(1L))
                .thenReturn(Optional.of(village));

        assertThrows(
                IllegalStateException.class,
                () -> villageWorkflowService.approve(1L)
        );
    }

    @Test
    void cannotSubmitVillageThatIsAlreadyPendingReview() {
        village.setStatus(VillageStatus.PENDING_REVIEW);

        when(villageRepository.findById(1L))
                .thenReturn(Optional.of(village));

        assertThrows(
                IllegalStateException.class,
                () -> villageWorkflowService.submitForReview(1L)
        );
    }

    @Test
    void throwsWhenVillageDoesNotExist() {
        when(villageRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                VillageNotFoundException.class,
                () -> villageWorkflowService.submitForReview(99L)
        );
    }
}
