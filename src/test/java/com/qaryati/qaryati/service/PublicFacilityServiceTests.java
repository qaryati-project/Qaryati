package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.PublicFacilityRequest;
import com.qaryati.qaryati.dto.PublicFacilityResponse;
import com.qaryati.qaryati.entity.PublicFacility;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.PublicFacilityType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.PublicFacilityRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublicFacilityServiceTests {

    private static final long VILLAGE_ID = 1L;
    private static final long FACILITY_ID = 4L;

    @Mock
    private PublicFacilityRepository facilityRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private VillageAccessGuard villageAccessGuard;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private PublicFacilityService facilityService;

    private PublicFacility facility(
            String name, PublicFacilityType type) {

        PublicFacility facility = new PublicFacility();
        facility.setVillage(new Village());
        facility.setNameAr(name);
        facility.setFacilityType(type);
        return facility;
    }

    private PublicFacilityRequest request(Long sourceId) {
        return new PublicFacilityRequest(
                "  Village School  ",
                "Village School",
                PublicFacilityType.SCHOOL,
                "Public educational facility",
                sourceId);
    }

    @Test
    void createStoresFacilityAndRecordsAudit() {

        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());

        when(auditService.currentUsername())
                .thenReturn("editor1");

        when(facilityRepository.saveAndFlush(any(PublicFacility.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PublicFacilityResponse response =
                facilityService.create(VILLAGE_ID, request(null));

        assertEquals("Village School", response.nameAr());
        assertEquals(PublicFacilityType.SCHOOL, response.facilityType());
        assertEquals("editor1", response.createdBy());

        verify(auditService).record(
                eq("PUBLIC_FACILITY"),
                any(),
                eq("CREATED"),
                anyString());
    }

    @Test
    void createRejectsUnknownSource() {

        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());

        when(sourceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> facilityService.create(VILLAGE_ID, request(99L)));

        verify(facilityRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsNonWritableVillage() {

        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenThrow(new IllegalStateException("Village is not editable"));

        assertThrows(IllegalStateException.class,
                () -> facilityService.create(VILLAGE_ID, request(null)));

        verify(facilityRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void updateChangesFacilityAndRecordsAudit() {

        PublicFacility existing =
                facility("Old name", PublicFacilityType.OTHER);

        when(facilityRepository.findByIdAndVillageId(
                FACILITY_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        when(auditService.currentUsername())
                .thenReturn("editor2");

        when(facilityRepository.saveAndFlush(any(PublicFacility.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PublicFacilityResponse response =
                facilityService.update(
                        VILLAGE_ID, FACILITY_ID, request(null));

        assertEquals("Village School", response.nameAr());
        assertEquals(PublicFacilityType.SCHOOL, response.facilityType());
        assertEquals("editor2", response.updatedBy());

        verify(auditService).record(
                eq("PUBLIC_FACILITY"),
                any(),
                eq("UPDATED"),
                anyString());
    }

    @Test
    void deleteRemovesFacilityAndRecordsAudit() {

        PublicFacility existing =
                facility("Village Clinic", PublicFacilityType.CLINIC);

        when(facilityRepository.findByIdAndVillageId(
                FACILITY_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        facilityService.delete(VILLAGE_ID, FACILITY_ID);

        verify(facilityRepository).delete(existing);
        verify(facilityRepository).flush();

        verify(auditService).record(
                eq("PUBLIC_FACILITY"),
                eq(FACILITY_ID),
                eq("DELETED"),
                anyString());
    }

    @Test
    void getAllReturnsVillageFacilities() {

        when(facilityRepository.findByVillageIdOrderByIdAsc(VILLAGE_ID))
                .thenReturn(List.of(
                        facility("School", PublicFacilityType.SCHOOL),
                        facility("Clinic", PublicFacilityType.CLINIC)));

        List<PublicFacilityResponse> result =
                facilityService.getAll(VILLAGE_ID, null);

        assertEquals(2, result.size());

        verify(villageAccessGuard)
                .requireVisibleVillage(VILLAGE_ID);
    }

    @Test
    void getAllFiltersByFacilityType() {

        when(facilityRepository
                .findByVillageIdAndFacilityTypeOrderByIdAsc(
                        VILLAGE_ID, PublicFacilityType.SCHOOL))
                .thenReturn(List.of(
                        facility("School", PublicFacilityType.SCHOOL)));

        List<PublicFacilityResponse> result =
                facilityService.getAll(
                        VILLAGE_ID, PublicFacilityType.SCHOOL);

        assertEquals(1, result.size());
        assertEquals(PublicFacilityType.SCHOOL,
                result.get(0).facilityType());

        verify(facilityRepository, never())
                .findByVillageIdOrderByIdAsc(any());
    }

    @Test
    void getByIdRejectsFacilityOutsideVillage() {

        when(facilityRepository.findByIdAndVillageId(
                FACILITY_ID, VILLAGE_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> facilityService.getById(
                        VILLAGE_ID, FACILITY_ID));
    }
}
