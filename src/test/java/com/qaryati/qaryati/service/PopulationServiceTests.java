package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.PopulationRecordRequest;
import com.qaryati.qaryati.dto.PopulationRecordResponse;
import com.qaryati.qaryati.entity.PopulationRecord;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.PopulationStatus;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.PopulationRecordRepository;
import com.qaryati.qaryati.repository.SourceRepository;
import com.qaryati.qaryati.repository.VillageRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class PopulationServiceTests {


    private static final long VILLAGE_ID = 1L;
    private static final int YEAR = 1997;

    @Mock
    private PopulationRecordRepository populationRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private VillageRepository villageRepository;

    @Mock
    private VillageAccessGuard villageAccessGuard;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private PopulationService populationService;

    // ---------- helpers ----------

    private Source source(long id) {
        Source source = new Source();
        ReflectionTestUtils.setField(source, "id", id);
        source.setTitle("Source " + id);
        return source;
    }

    private PopulationRecord record(
            long id, int population, PopulationStatus status, long sourceId) {

        PopulationRecord record = new PopulationRecord();
        ReflectionTestUtils.setField(record, "id", id);
        record.setVillage(new Village());
        record.setSource(source(sourceId));
        record.setPopulation(population);
        record.setReferenceYear(YEAR);
        record.setStatus(status);
        return record;
    }

    // ---------- create ----------

    @Test
    void createRejectsFutureYear() {

               when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());

        PopulationRecordRequest request = new PopulationRecordRequest(
                1000, Year.now().getValue() + 1, 1L, null);

        assertThrows(IllegalArgumentException.class,
                () -> populationService.create(VILLAGE_ID, request));

        verify(populationRepository, never()).saveAndFlush(any());
    }
        @Test
    void createIsRejectedWhenVillageIsNotEditable() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenThrow(new IllegalStateException(
                        "Only DRAFT or REJECTED villages can be modified"));

        PopulationRecordRequest request =
                new PopulationRecordRequest(1000, YEAR, 1L, null);

        assertThrows(IllegalStateException.class,
                () -> populationService.create(VILLAGE_ID, request));

        verify(populationRepository, never()).saveAndFlush(any());
        verify(auditService, never()).record(
                anyString(), any(), anyString(), anyString());
    }

    @Test
    void createThrowsWhenSourceDoesNotExist() {
               when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(sourceRepository.findById(5L)).thenReturn(Optional.empty());

        PopulationRecordRequest request =
                new PopulationRecordRequest(1000, YEAR, 5L, null);

        assertThrows(ResourceNotFoundException.class,
                () -> populationService.create(VILLAGE_ID, request));
    }

    @Test
    void createThrowsWhenSameSourceAlreadyHasRecordForYear() {
                when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(sourceRepository.findById(2L))
                .thenReturn(Optional.of(source(2L)));
        when(populationRepository.existsByVillageIdAndReferenceYearAndSourceId(
                VILLAGE_ID, YEAR, 2L)).thenReturn(true);

        PopulationRecordRequest request =
                new PopulationRecordRequest(1000, YEAR, 2L, null);

        assertThrows(IllegalStateException.class,
                () -> populationService.create(VILLAGE_ID, request));

        verify(populationRepository, never()).saveAndFlush(any());
    }

    @Test
    void createFlagsConflictingRecordsAsDisputedInsteadOfOverwriting() {
        PopulationRecord existing =
                record(10L, 1000, PopulationStatus.UNVERIFIED, 1L);

        List<PopulationRecord> storedRecords = new ArrayList<>();
        storedRecords.add(existing);

                when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(sourceRepository.findById(2L))
                .thenReturn(Optional.of(source(2L)));
        when(populationRepository.saveAndFlush(any(PopulationRecord.class)))
                .thenAnswer(invocation -> {
                    PopulationRecord saved = invocation.getArgument(0);
                    storedRecords.add(saved);
                    return saved;
                });
        when(populationRepository.findByVillageIdAndReferenceYear(VILLAGE_ID, YEAR))
                .thenReturn(storedRecords);

        PopulationRecordResponse response = populationService.create(
                VILLAGE_ID, new PopulationRecordRequest(1200, YEAR, 2L, null));

        assertEquals(PopulationStatus.DISPUTED, response.status());
        assertEquals(PopulationStatus.DISPUTED, existing.getStatus());
        assertEquals(1000, existing.getPopulation());
        assertEquals(2, storedRecords.size());
    }

    @Test
    void createKeepsRecordUnverifiedWhenValuesAgree() {
        PopulationRecord existing =
                record(10L, 1000, PopulationStatus.UNVERIFIED, 1L);

        List<PopulationRecord> storedRecords = new ArrayList<>();
        storedRecords.add(existing);

               when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(sourceRepository.findById(2L))
                .thenReturn(Optional.of(source(2L)));
        when(populationRepository.saveAndFlush(any(PopulationRecord.class)))
                .thenAnswer(invocation -> {
                    PopulationRecord saved = invocation.getArgument(0);
                    storedRecords.add(saved);
                    return saved;
                });
        when(populationRepository.findByVillageIdAndReferenceYear(VILLAGE_ID, YEAR))
                .thenReturn(storedRecords);

        PopulationRecordResponse response = populationService.create(
                VILLAGE_ID, new PopulationRecordRequest(1000, YEAR, 2L, null));

        assertEquals(PopulationStatus.UNVERIFIED, response.status());
        assertEquals(PopulationStatus.UNVERIFIED, existing.getStatus());
    }

    // ---------- update ----------

    @Test
    void updateResetsVerifiedRecordToUnverified() {
        PopulationRecord record =
                record(10L, 1000, PopulationStatus.VERIFIED, 1L);
        record.setVerifiedBy("verifier1");

        when(populationRepository.findByIdAndVillageId(10L, VILLAGE_ID))
                .thenReturn(Optional.of(record));
        when(sourceRepository.findById(1L))
                .thenReturn(Optional.of(source(1L)));
        when(populationRepository.findByVillageIdAndReferenceYear(VILLAGE_ID, YEAR))
                .thenReturn(List.of(record));
        when(populationRepository.saveAndFlush(any(PopulationRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PopulationRecordResponse response = populationService.update(
                VILLAGE_ID, 10L,
                new PopulationRecordRequest(1100, YEAR, 1L, "corrected"));

        assertEquals(PopulationStatus.UNVERIFIED, response.status());
        assertEquals(1100, response.population());
        assertNull(record.getVerifiedBy());
        assertNull(record.getVerifiedAt());
    }

    @Test
    void updateThrowsWhenRecordBelongsToAnotherVillage() {
        when(populationRepository.findByIdAndVillageId(10L, VILLAGE_ID))
                .thenReturn(Optional.empty());

        PopulationRecordRequest request =
                new PopulationRecordRequest(1000, YEAR, 1L, null);

        assertThrows(ResourceNotFoundException.class,
                () -> populationService.update(VILLAGE_ID, 10L, request));
    }

    // ---------- verify ----------

    @Test
    void verifyMarksRecordVerifiedAndAuditsIt() {
        PopulationRecord record =
                record(10L, 1000, PopulationStatus.UNVERIFIED, 1L);

        when(populationRepository.findByIdAndVillageId(10L, VILLAGE_ID))
                .thenReturn(Optional.of(record));
        when(populationRepository.findByVillageIdAndReferenceYear(VILLAGE_ID, YEAR))
                .thenReturn(List.of(record));
        when(populationRepository.saveAndFlush(any(PopulationRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(auditService.currentUsername()).thenReturn("verifier1");

        PopulationRecordResponse response =
                populationService.verify(VILLAGE_ID, 10L);

        assertEquals(PopulationStatus.VERIFIED, response.status());
        assertEquals("verifier1", response.verifiedBy());
        assertNotNull(response.verifiedAt());

        verify(auditService).record(
                eq("POPULATION_RECORD"), eq(10L), eq("VERIFIED"), anyString());
    }

    @Test
    void verifyRejectsWhenAnotherVerifiedRecordHasDifferentValue() {
        PopulationRecord candidate =
                record(10L, 1000, PopulationStatus.UNVERIFIED, 1L);
        PopulationRecord alreadyVerified =
                record(11L, 1200, PopulationStatus.VERIFIED, 2L);

        when(populationRepository.findByIdAndVillageId(10L, VILLAGE_ID))
                .thenReturn(Optional.of(candidate));
        when(populationRepository.findByVillageIdAndReferenceYear(VILLAGE_ID, YEAR))
                .thenReturn(List.of(candidate, alreadyVerified));

        assertThrows(IllegalStateException.class,
                () -> populationService.verify(VILLAGE_ID, 10L));

        assertEquals(PopulationStatus.UNVERIFIED, candidate.getStatus());
    }

    @Test
    void verifyRejectsAlreadyVerifiedRecord() {
        PopulationRecord record =
                record(10L, 1000, PopulationStatus.VERIFIED, 1L);

        when(populationRepository.findByIdAndVillageId(10L, VILLAGE_ID))
                .thenReturn(Optional.of(record));

        assertThrows(IllegalStateException.class,
                () -> populationService.verify(VILLAGE_ID, 10L));
    }

    // ---------- delete ----------

    @Test
    void deleteResolvesDisputeWhenConflictingRecordIsRemoved() {
        PopulationRecord kept =
                record(10L, 1000, PopulationStatus.DISPUTED, 1L);
        PopulationRecord removed =
                record(11L, 1200, PopulationStatus.DISPUTED, 2L);

        when(populationRepository.findByIdAndVillageId(11L, VILLAGE_ID))
                .thenReturn(Optional.of(removed));
        when(populationRepository.findByVillageIdAndReferenceYear(VILLAGE_ID, YEAR))
                .thenReturn(List.of(kept));

        populationService.delete(VILLAGE_ID, 11L);

        verify(populationRepository).delete(removed);
        assertEquals(PopulationStatus.UNVERIFIED, kept.getStatus());
    }

    // ---------- read ----------

    @Test
    void getHistoryChecksVillageVisibilityBeforeReading() {
        when(villageAccessGuard.requireVisibleVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(populationRepository
                .findByVillageIdOrderByReferenceYearAscIdAsc(VILLAGE_ID))
                .thenReturn(List.of(
                        record(10L, 1000, PopulationStatus.UNVERIFIED, 1L)));

        List<PopulationRecordResponse> history =
                populationService.getHistory(VILLAGE_ID);

        assertEquals(1, history.size());
        assertEquals(1000, history.get(0).population());
        verify(villageAccessGuard).requireVisibleVillage(VILLAGE_ID);
    }
}
