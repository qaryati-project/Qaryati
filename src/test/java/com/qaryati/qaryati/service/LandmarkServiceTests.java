package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.LandmarkRequest;
import com.qaryati.qaryati.dto.LandmarkResponse;
import com.qaryati.qaryati.entity.Landmark;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.LandmarkType;
import com.qaryati.qaryati.repository.LandmarkRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LandmarkServiceTests {

    private static final long VILLAGE_ID = 1L;
    private static final long LANDMARK_ID = 4L;

    @Mock
    private LandmarkRepository landmarkRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private VillageAccessGuard villageAccessGuard;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private LandmarkService landmarkService;

    private Landmark landmark(String nameAr, LandmarkType type) {
        Landmark landmark = new Landmark();
        landmark.setVillage(new Village());
        landmark.setNameAr(nameAr);
        landmark.setLandmarkType(type);
        return landmark;
    }

    // ---------- create ----------

    @Test
    void createStoresLandmarkWithCoordinatesAndWritesAudit() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(auditService.currentUsername()).thenReturn("editor1");
        when(landmarkRepository.saveAndFlush(any(Landmark.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LandmarkRequest request = new LandmarkRequest(
                "  Main Spring  ", "Main Spring", LandmarkType.SPRING,
                null, 32.2, 35.2, null);

        LandmarkResponse response = landmarkService.create(VILLAGE_ID, request);

        assertEquals("Main Spring", response.nameAr());
        assertEquals(LandmarkType.SPRING, response.landmarkType());
        assertEquals(32.2, response.latitude(), 0.0001);
        assertEquals("editor1", response.createdBy());

        verify(auditService).record(
                eq("LANDMARK"), any(), eq("CREATED"), anyString());
    }

    @Test
    void createRejectsLatitudeWithoutLongitude() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());

        LandmarkRequest request = new LandmarkRequest(
                "Old Mosque", null, LandmarkType.RELIGIOUS_SITE,
                null, 32.2, null, null);

        assertThrows(IllegalArgumentException.class,
                () -> landmarkService.create(VILLAGE_ID, request));

        verify(landmarkRepository, never()).saveAndFlush(any());
    }

    @Test
    void createIsRejectedWhenVillageIsNotEditable() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenThrow(new IllegalStateException(
                        "Only DRAFT or REJECTED villages can be modified"));

        LandmarkRequest request = new LandmarkRequest(
                "Old Mosque", null, LandmarkType.RELIGIOUS_SITE,
                null, null, null, null);

        assertThrows(IllegalStateException.class,
                () -> landmarkService.create(VILLAGE_ID, request));

        verify(landmarkRepository, never()).saveAndFlush(any());
        verify(auditService, never()).record(
                anyString(), any(), anyString(), anyString());
    }

    // ---------- update / delete ----------

    @Test
    void updateChangesLandmarkAndRecordsAudit() {
        Landmark existing = landmark("Old name", LandmarkType.OTHER);

        when(landmarkRepository.findByIdAndVillageId(LANDMARK_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));
        when(auditService.currentUsername()).thenReturn("editor2");
        when(landmarkRepository.saveAndFlush(any(Landmark.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LandmarkRequest request = new LandmarkRequest(
                "New name", null, LandmarkType.HERITAGE_SITE,
                "Details", null, null, null);

        LandmarkResponse response =
                landmarkService.update(VILLAGE_ID, LANDMARK_ID, request);

        assertEquals("New name", response.nameAr());
        assertEquals(LandmarkType.HERITAGE_SITE, response.landmarkType());
        assertEquals("editor2", response.updatedBy());

        verify(auditService).record(
                eq("LANDMARK"), any(), eq("UPDATED"), anyString());
    }

    @Test
    void deleteRemovesLandmarkAndRecordsAudit() {
        Landmark existing = landmark("Old Mosque", LandmarkType.RELIGIOUS_SITE);

        when(landmarkRepository.findByIdAndVillageId(LANDMARK_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        landmarkService.delete(VILLAGE_ID, LANDMARK_ID);

        verify(landmarkRepository).delete(existing);
        verify(auditService).record(
                eq("LANDMARK"), eq(LANDMARK_ID), eq("DELETED"), anyString());
    }

    // ---------- read ----------

    @Test
    void getLandmarksWithoutTypeReturnsAllOfTheVillage() {
        when(landmarkRepository.findByVillageIdOrderByNameArAsc(VILLAGE_ID))
                .thenReturn(List.of(
                        landmark("Old Mosque", LandmarkType.RELIGIOUS_SITE),
                        landmark("Main Spring", LandmarkType.SPRING)));

        List<LandmarkResponse> result =
                landmarkService.getLandmarks(VILLAGE_ID, null);

        assertEquals(2, result.size());
        verify(landmarkRepository, never())
                .findByVillageIdAndLandmarkTypeOrderByNameArAsc(any(), any());
    }

    @Test
    void getLandmarksFiltersByType() {
        when(landmarkRepository
                .findByVillageIdAndLandmarkTypeOrderByNameArAsc(
                        VILLAGE_ID, LandmarkType.SPRING))
                .thenReturn(List.of(landmark("Main Spring", LandmarkType.SPRING)));

        List<LandmarkResponse> result =
                landmarkService.getLandmarks(VILLAGE_ID, LandmarkType.SPRING);

        assertEquals(1, result.size());
        assertEquals(LandmarkType.SPRING, result.get(0).landmarkType());
        verify(landmarkRepository, never())
                .findByVillageIdOrderByNameArAsc(any());
    }
}