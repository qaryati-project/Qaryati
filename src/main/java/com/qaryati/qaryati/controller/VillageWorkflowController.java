
package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.service.VillageWorkflowService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/villages")
public class VillageWorkflowController {

    private final VillageWorkflowService villageWorkflowService;

    public VillageWorkflowController(
            VillageWorkflowService villageWorkflowService) {
        this.villageWorkflowService = villageWorkflowService;
    }

    @PostMapping("/{id}/submit-for-review")
    public ResponseEntity<Village> submitForReview(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                villageWorkflowService.submitForReview(id));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Village> approve(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                villageWorkflowService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Village> reject(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                villageWorkflowService.reject(id));
    }

    @PostMapping("/{id}/return-to-draft")
    public ResponseEntity<Village> returnToDraft(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                villageWorkflowService.returnToDraft(id));
    }
}
