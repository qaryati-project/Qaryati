
package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.service.VillageWorkflowService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VillageWorkflowControllerTests {

    @Mock
    private VillageWorkflowService villageWorkflowService;

    @InjectMocks
    private VillageWorkflowController villageWorkflowController;

    @Test
    void submitForReviewShouldReturnUpdatedVillage() {
        Village village = new Village();
      
        village.setNameEn("Test Village");
        village.setSlug("test-village");
        village.setStatus(VillageStatus.PENDING_REVIEW);

        when(villageWorkflowService.submitForReview(1L))
                .thenReturn(village);

        ResponseEntity<Village> response =
                villageWorkflowController.submitForReview(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(VillageStatus.PENDING_REVIEW,
                response.getBody().getStatus());

        verify(villageWorkflowService).submitForReview(1L);
    }

    @Test
void approveShouldReturnApprovedVillage() {
    Village village = new Village();
    village.setNameEn("Test Village");
    village.setSlug("test-village");
    village.setStatus(VillageStatus.APPROVED);

    when(villageWorkflowService.approve(1L))
            .thenReturn(village);

    ResponseEntity<Village> response =
            villageWorkflowController.approve(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
            VillageStatus.APPROVED,
            response.getBody().getStatus()
    );

    verify(villageWorkflowService).approve(1L);
}


@Test
void rejectShouldReturnRejectedVillage() {
    Village village = new Village();
    village.setNameEn("Test Village");
    village.setSlug("test-village");
    village.setStatus(VillageStatus.REJECTED);

    when(villageWorkflowService.reject(1L))
            .thenReturn(village);

    ResponseEntity<Village> response =
            villageWorkflowController.reject(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
            VillageStatus.REJECTED,
            response.getBody().getStatus()
    );

    verify(villageWorkflowService).reject(1L);
}

@Test
void returnToDraftShouldReturnDraftVillage() {
    Village village = new Village();
    village.setNameEn("Test Village");
    village.setSlug("test-village");
    village.setStatus(VillageStatus.DRAFT);

    when(villageWorkflowService.returnToDraft(1L))
            .thenReturn(village);

    ResponseEntity<Village> response =
            villageWorkflowController.returnToDraft(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
            VillageStatus.DRAFT,
            response.getBody().getStatus()
    );

    verify(villageWorkflowService).returnToDraft(1L);
}

}
