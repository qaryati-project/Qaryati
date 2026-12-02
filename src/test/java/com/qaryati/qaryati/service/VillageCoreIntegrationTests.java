package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.EconomicActivityRequest;
import com.qaryati.qaryati.dto.PublicFacilityRequest;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.EconomicActivityType;
import com.qaryati.qaryati.enums.PublicFacilityType;
import com.qaryati.qaryati.enums.VillageStatus;
import com.qaryati.qaryati.exception.VillageNotFoundException;
import com.qaryati.qaryati.repository.VillageRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class VillageCoreIntegrationTests {

    @Autowired
    private EconomicActivityService activityService;

    @Autowired
    private PublicFacilityService facilityService;

    @Autowired
    private VillageRepository villageRepository;

    private Village village;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        village = new Village();
        village.setNameAr("Test Village");
        village.setNameEn("Village Core Test");
        village.setSlug("core-test-" + UUID.randomUUID());
        village.setStatus(VillageStatus.DRAFT);

        village = villageRepository.saveAndFlush(village);
    }

    private EconomicActivityRequest activityRequest() {
        return new EconomicActivityRequest(
                "Olive Cultivation",
                "Olives",
                EconomicActivityType.CROP,
                "Test agricultural activity",
                null);
    }

    private PublicFacilityRequest facilityRequest() {
        return new PublicFacilityRequest(
                "Village School",
                "School",
                PublicFacilityType.SCHOOL,
                "Test public facility",
                null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ROLE_ADMIN", "ROLE_EDITOR"})
    void authorizedStaffCanCreateEconomicActivity(String role) {
        authenticateAs(role);

        var result = activityService.create(
                village.getId(), activityRequest());

        assertNotNull(result.id());
        assertNotNull(result.createdAt());
        assertEquals("Olive Cultivation", result.nameAr());
        assertEquals(1,
                activityService.getAll(village.getId(), null).size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ROLE_ADMIN", "ROLE_EDITOR"})
    void authorizedStaffCanCreatePublicFacility(String role) {
        authenticateAs(role);

        var result = facilityService.create(
                village.getId(), facilityRequest());

        assertNotNull(result.id());
        assertNotNull(result.createdAt());
        assertEquals("Village School", result.nameAr());
        assertEquals(1,
                facilityService.getAll(village.getId(), null).size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ROLE_USER", "ROLE_VERIFIER"})
    void unauthorizedRolesCannotCreateRecords(String role) {
        authenticateAs(role);

        assertThrows(AccessDeniedException.class,
                () -> activityService.create(
                        village.getId(), activityRequest()));

        assertThrows(AccessDeniedException.class,
                () -> facilityService.create(
                        village.getId(), facilityRequest()));
    }

    @Test
    void userCannotViewDraftVillageRecords() {
        authenticateAs("ROLE_USER");

        assertThrows(VillageNotFoundException.class,
                () -> activityService.getAll(village.getId(), null));

        assertThrows(VillageNotFoundException.class,
                () -> facilityService.getAll(village.getId(), null));
    }

    @Test
    void userCanViewApprovedVillageRecords() {
        authenticateAs("ROLE_ADMIN");

        activityService.create(village.getId(), activityRequest());
        facilityService.create(village.getId(), facilityRequest());

        village.setStatus(VillageStatus.APPROVED);
        villageRepository.saveAndFlush(village);

        authenticateAs("ROLE_USER");

        assertEquals(1,
                activityService.getAll(village.getId(), null).size());

        assertEquals(1,
                facilityService.getAll(village.getId(), null).size());
    }

    @Test
    void approvedVillageCannotBeModified() {
        authenticateAs("ROLE_ADMIN");

        village.setStatus(VillageStatus.APPROVED);
        villageRepository.saveAndFlush(village);

        assertThrows(IllegalStateException.class,
                () -> activityService.create(
                        village.getId(), activityRequest()));

        assertThrows(IllegalStateException.class,
                () -> facilityService.create(
                        village.getId(), facilityRequest()));
    }

    @Test
    void editorCanUpdateRecords() {
        authenticateAs("ROLE_EDITOR");

        var activity = activityService.create(
                village.getId(), activityRequest());

        var facility = facilityService.create(
                village.getId(), facilityRequest());

        var updatedActivity = activityService.update(
                village.getId(),
                activity.id(),
                new EconomicActivityRequest(
                        "Wheat Cultivation", null,
                        EconomicActivityType.CROP, null, null));

        var updatedFacility = facilityService.update(
                village.getId(),
                facility.id(),
                new PublicFacilityRequest(
                        "Village Clinic", null,
                        PublicFacilityType.CLINIC, null, null));

        assertEquals("Wheat Cultivation", updatedActivity.nameAr());
        assertEquals("Village Clinic", updatedFacility.nameAr());

        assertEquals("Wheat Cultivation",
                activityService.getById(
                        village.getId(), activity.id()).nameAr());

        assertEquals("Village Clinic",
                facilityService.getById(
                        village.getId(), facility.id()).nameAr());
    }

    @Test
    void editorCannotDeleteRecords() {
        authenticateAs("ROLE_EDITOR");

        var activity = activityService.create(
                village.getId(), activityRequest());

        var facility = facilityService.create(
                village.getId(), facilityRequest());

        assertThrows(AccessDeniedException.class,
                () -> activityService.delete(
                        village.getId(), activity.id()));

        assertThrows(AccessDeniedException.class,
                () -> facilityService.delete(
                        village.getId(), facility.id()));
    }

    @Test
    void adminCanDeleteRecords() {
        authenticateAs("ROLE_ADMIN");

        var activity = activityService.create(
                village.getId(), activityRequest());

        var facility = facilityService.create(
                village.getId(), facilityRequest());

        activityService.delete(village.getId(), activity.id());
        facilityService.delete(village.getId(), facility.id());

        assertTrue(
                activityService.getAll(village.getId(), null).isEmpty());

        assertTrue(
                facilityService.getAll(village.getId(), null).isEmpty());
    }

    @Test
    void recordsCanBeFilteredByType() {
        authenticateAs("ROLE_ADMIN");

        activityService.create(village.getId(), activityRequest());

        activityService.create(
                village.getId(),
                new EconomicActivityRequest(
                        "Pottery", null,
                        EconomicActivityType.CRAFT, null, null));

        facilityService.create(village.getId(), facilityRequest());

        facilityService.create(
                village.getId(),
                new PublicFacilityRequest(
                        "Clinic", null,
                        PublicFacilityType.CLINIC, null, null));

        assertEquals(2,
                activityService.getAll(village.getId(), null).size());

        assertEquals(1,
                activityService.getAll(
                        village.getId(), EconomicActivityType.CROP).size());

        assertEquals(2,
                facilityService.getAll(village.getId(), null).size());

        assertEquals(1,
                facilityService.getAll(
                        village.getId(), PublicFacilityType.SCHOOL).size());
    }

    private void authenticateAs(String role) {
        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "core-test-user",
                        "password",
                        List.of(new SimpleGrantedAuthority(role)));

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}
