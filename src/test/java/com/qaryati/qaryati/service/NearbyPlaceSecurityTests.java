package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.NearbyPlaceRequest;
import com.qaryati.qaryati.entity.NearbyPlace;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.NearbyPlaceRepository;
import com.qaryati.qaryati.repository.VillageRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class NearbyPlaceSecurityTests {

    @Autowired
    private NearbyPlaceService nearbyPlaceService;

    @Autowired
    private VillageRepository villageRepository;

    @Autowired
    private NearbyPlaceRepository nearbyPlaceRepository;

    private Village village;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        village = new Village();
        village.setNameAr("قرية اختبار");
        village.setNameEn("Nearby Security Test Village");
        village.setSlug("nearby-security-test-village");
        village.setStatus(VillageStatus.DRAFT);

        village = villageRepository.saveAndFlush(village);

        NearbyPlace place = new NearbyPlace();
        place.setVillage(village);
        place.setPlaceName("Test Nearby City");
        place.setPlaceType("CITY");
        place.setDirection("North");

        nearbyPlaceRepository.save(place);
    }

    @Test
    void userCanViewApprovedVillageNearbyPlaces() {
        setVillageStatus(VillageStatus.APPROVED);
        authenticateAs("ROLE_USER");

        var result = nearbyPlaceService.getNearbyPlaces(village.getId());

        assertEquals(1, result.size());
        assertEquals("Test Nearby City", result.get(0).placeName());
    }

    @ParameterizedTest
    @EnumSource(
        value = VillageStatus.class,
        names = {"DRAFT", "REJECTED", "PENDING_REVIEW"}
    )
    void userCannotViewUnapprovedVillageNearbyPlaces(
            VillageStatus status) {

        setVillageStatus(status);
        authenticateAs("ROLE_USER");

        assertThrows(
            VillageNotFoundException.class,
            () -> nearbyPlaceService.getNearbyPlaces(village.getId())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "ROLE_ADMIN", "ROLE_EDITOR", "ROLE_VERIFIER"
    })
    void staffCanViewDraftVillageNearbyPlaces(String role) {
        authenticateAs(role);

        var result = nearbyPlaceService.getNearbyPlaces(village.getId());

        assertEquals(1, result.size());
    }

    @Test
    void userCannotAddNearbyPlace() {
        setVillageStatus(VillageStatus.APPROVED);
        authenticateAs("ROLE_USER");

        var request = new NearbyPlaceRequest(
            "Another City", "CITY", "South"
        );

        assertThrows(
            AccessDeniedException.class,
            () -> nearbyPlaceService.addNearbyPlace(
                village.getId(), request
            )
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"ROLE_ADMIN", "ROLE_EDITOR"})
    void authorizedStaffCanAddNearbyPlace(String role) {
        authenticateAs(role);

        var request = new NearbyPlaceRequest(
            "Another City", "CITY", "South"
        );

        var result = nearbyPlaceService.addNearbyPlace(
            village.getId(), request
        );

        assertEquals("Another City", result.placeName());
        assertEquals("CITY", result.placeType());
        assertEquals("South", result.direction());
    }

    private void setVillageStatus(VillageStatus status) {
        village.setStatus(status);
        village = villageRepository.saveAndFlush(village);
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