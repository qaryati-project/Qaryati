package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.EconomicActivityRequest;
import com.qaryati.qaryati.dto.EconomicActivityResponse;
import com.qaryati.qaryati.entity.EconomicActivity;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.EconomicActivityType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.EconomicActivityRepository;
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
class EconomicActivityServiceTests {

    private static final long VILLAGE_ID = 1L;
    private static final long ACTIVITY_ID = 4L;

    @Mock
    private EconomicActivityRepository activityRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private VillageAccessGuard villageAccessGuard;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private EconomicActivityService activityService;

    private EconomicActivity activity(
            String name, EconomicActivityType type) {

        EconomicActivity activity = new EconomicActivity();
        activity.setVillage(new Village());
        activity.setNameAr(name);
        activity.setActivityType(type);
        return activity;
    }

    private EconomicActivityRequest request(Long sourceId) {
        return new EconomicActivityRequest(
                "  Olive Cultivation  ",
                "Olives",
                EconomicActivityType.CROP,
                "Agricultural activity",
                sourceId);
    }

    @Test
    void createStoresActivityAndRecordsAudit() {

        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());

        when(auditService.currentUsername())
                .thenReturn("editor1");

        when(activityRepository.saveAndFlush(any(EconomicActivity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EconomicActivityResponse response =
                activityService.create(VILLAGE_ID, request(null));

        assertEquals("Olive Cultivation", response.nameAr());
        assertEquals(EconomicActivityType.CROP, response.activityType());
        assertEquals("editor1", response.createdBy());

        verify(auditService).record(
                eq("ECONOMIC_ACTIVITY"),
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
                () -> activityService.create(VILLAGE_ID, request(99L)));

        verify(activityRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsNonWritableVillage() {

        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenThrow(new IllegalStateException("Village is not editable"));

        assertThrows(IllegalStateException.class,
                () -> activityService.create(VILLAGE_ID, request(null)));

        verify(activityRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void updateChangesActivityAndRecordsAudit() {

        EconomicActivity existing =
                activity("Old name", EconomicActivityType.OTHER);

        when(activityRepository.findByIdAndVillageId(
                ACTIVITY_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        when(auditService.currentUsername())
                .thenReturn("editor2");

        when(activityRepository.saveAndFlush(any(EconomicActivity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EconomicActivityResponse response =
                activityService.update(
                        VILLAGE_ID, ACTIVITY_ID, request(null));

        assertEquals("Olive Cultivation", response.nameAr());
        assertEquals(EconomicActivityType.CROP, response.activityType());
        assertEquals("editor2", response.updatedBy());

        verify(auditService).record(
                eq("ECONOMIC_ACTIVITY"),
                any(),
                eq("UPDATED"),
                anyString());
    }

    @Test
    void deleteRemovesActivityAndRecordsAudit() {

        EconomicActivity existing =
                activity("Olives", EconomicActivityType.CROP);

        when(activityRepository.findByIdAndVillageId(
                ACTIVITY_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        activityService.delete(VILLAGE_ID, ACTIVITY_ID);

        verify(activityRepository).delete(existing);
        verify(activityRepository).flush();

        verify(auditService).record(
                eq("ECONOMIC_ACTIVITY"),
                eq(ACTIVITY_ID),
                eq("DELETED"),
                anyString());
    }

    @Test
    void getAllReturnsVillageActivities() {

        when(activityRepository.findByVillageIdOrderByIdAsc(VILLAGE_ID))
                .thenReturn(List.of(
                        activity("Olives", EconomicActivityType.CROP),
                        activity("Pottery", EconomicActivityType.CRAFT)));

        List<EconomicActivityResponse> result =
                activityService.getAll(VILLAGE_ID, null);

        assertEquals(2, result.size());

        verify(villageAccessGuard)
                .requireVisibleVillage(VILLAGE_ID);
    }

    @Test
    void getAllFiltersByActivityType() {

        when(activityRepository
                .findByVillageIdAndActivityTypeOrderByIdAsc(
                        VILLAGE_ID, EconomicActivityType.CROP))
                .thenReturn(List.of(
                        activity("Olives", EconomicActivityType.CROP)));

        List<EconomicActivityResponse> result =
                activityService.getAll(
                        VILLAGE_ID, EconomicActivityType.CROP);

        assertEquals(1, result.size());
        assertEquals(EconomicActivityType.CROP,
                result.get(0).activityType());

        verify(activityRepository, never())
                .findByVillageIdOrderByIdAsc(any());
    }

    @Test
    void getByIdRejectsActivityOutsideVillage() {

        when(activityRepository.findByIdAndVillageId(
                ACTIVITY_ID, VILLAGE_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> activityService.getById(
                        VILLAGE_ID, ACTIVITY_ID));
    }
}
