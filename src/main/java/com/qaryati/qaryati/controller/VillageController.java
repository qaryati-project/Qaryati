
package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.dto.VillageRequest;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.service.VillageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import jakarta.validation.Valid;





@RestController
@RequestMapping("/api/v1/villages")
public class VillageController {

    private final VillageService villageService;

    public VillageController(VillageService villageService) {
        this.villageService = villageService;
    }

@PostMapping
public ResponseEntity<Village> createVillage(
        @Valid @RequestBody VillageRequest request) {

    Village village = toVillage(request);

    Village createdVillage =
            villageService.createVillage(village);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(createdVillage);
}

    
@GetMapping
public ResponseEntity<Page<Village>> getVillages(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String governorate,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "nameAr") String sortBy,
        @RequestParam(defaultValue = "asc") String direction) {

    Page<Village> villages = villageService.getVillages(
            name,
            governorate,
            page,
            size,
            sortBy,
            direction
    );

    return ResponseEntity.ok(villages);
}


@GetMapping("/{villageId}")
public ResponseEntity<Village> getVillageById(
        @PathVariable Long villageId) {

    Village village = villageService.getVillageById(villageId);

    return ResponseEntity.ok(village);
}



@PutMapping("/{villageId}")
public ResponseEntity<Village> updateVillage(
        @PathVariable Long villageId,
     @Valid @RequestBody VillageRequest request) {

    Village updatedVillage = toVillage(request);

    Village village = villageService.updateVillage(
            villageId,
            updatedVillage
    );

    return ResponseEntity.ok(village);
}


@DeleteMapping("/{villageId}")
public ResponseEntity<Void> deleteVillage(
        @PathVariable Long villageId) {

    villageService.deleteVillage(villageId);

    return ResponseEntity.noContent().build();
}




    private Village toVillage(VillageRequest request) {
        Village village = new Village();

        village.setNameAr(request.getNameAr());
        village.setNameEn(request.getNameEn());
        village.setSlug(request.getSlug());
        village.setDescription(request.getDescription());
        village.setOldNames(request.getOldNames());
        village.setNameOrigin(request.getNameOrigin());
        village.setGovernorate(request.getGovernorate());
        village.setMunicipality(request.getMunicipality());
        village.setLocationDescription(request.getLocationDescription());
        village.setLatitude(request.getLatitude());
        village.setLongitude(request.getLongitude());

        return village;
    }


}
