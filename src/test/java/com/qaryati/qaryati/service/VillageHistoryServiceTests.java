package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.VillageHistoryRequest;
import com.qaryati.qaryati.dto.VillageHistoryResponse;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.entity.VillageHistory;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.SourceRepository;
import com.qaryati.qaryati.repository.VillageHistoryRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
class VillageHistoryServiceTests {

    private static final long VILLAGE_ID = 1L;

    @Mock
    private VillageHistoryRepository historyRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private VillageAccessGuard villageAccessGuard;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private VillageHistoryService historyService;

    private VillageHistory history(String overview) {
        VillageHistory history = new VillageHistory();
        history.setVillage(new Village());
        history.setOverview(overview);
        return history;
    }

    // ---------- save (create or replace) ----------

    @Test
    void saveCreatesOverviewWhenNoneExists() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(historyRepository.findByVillageId(VILLAGE_ID))
                .thenReturn(Optional.empty());
        when(auditService.currentUsername()).thenReturn("editor1");
        when(historyRepository.saveAndFlush(any(VillageHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VillageHistoryResponse response = historyService.save(
                VILLAGE_ID, new VillageHistoryRequest("  Overview text  ", null));

        assertEquals("Overview text", response.overview());
        assertEquals("editor1", response.createdBy());

        verify(auditService).record(
                eq("VILLAGE_HISTORY"), any(), eq("CREATED"), anyString());
    }

    @Test
    void saveReplacesTheExistingOverviewInsteadOfCreatingASecondOne() {
        VillageHistory existing = history("Old overview");

        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(historyRepository.findByVillageId(VILLAGE_ID))
                .thenReturn(Optional.of(existing));
        when(auditService.currentUsername()).thenReturn("editor2");
        when(historyRepository.saveAndFlush(any(VillageHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VillageHistoryResponse response = historyService.save(
                VILLAGE_ID, new VillageHistoryRequest("New overview", null));

        assertEquals("New overview", response.overview());
        assertEquals("editor2", response.updatedBy());

        verify(auditService).record(
                eq("VILLAGE_HISTORY"), any(), eq("UPDATED"), anyString());
    }

    @Test
    void saveIsRejectedWhenVillageIsNotEditable() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenThrow(new IllegalStateException(
                        "Only DRAFT or REJECTED villages can be modified"));

        assertThrows(IllegalStateException.class,
                () -> historyService.save(
                        VILLAGE_ID, new VillageHistoryRequest("Text", null)));

        verify(historyRepository, never()).saveAndFlush(any());
        verify(auditService, never()).record(
                anyString(), any(), anyString(), anyString());
    }

    // ---------- read ----------

    @Test
    void getHistoryReturnsTheOverview() {
        when(historyRepository.findByVillageId(VILLAGE_ID))
                .thenReturn(Optional.of(history("Some overview")));

        VillageHistoryResponse response = historyService.getHistory(VILLAGE_ID);

        assertEquals("Some overview", response.overview());
    }

    @Test
    void getHistoryThrowsWhenVillageHasNoOverview() {
        when(historyRepository.findByVillageId(VILLAGE_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> historyService.getHistory(VILLAGE_ID));
    }

    // ---------- delete ----------

    @Test
    void deleteRemovesTheOverviewAndRecordsAudit() {
        VillageHistory existing = history("Some overview");

        when(historyRepository.findByVillageId(VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        historyService.delete(VILLAGE_ID);

        verify(historyRepository).delete(existing);
        verify(auditService).record(
                eq("VILLAGE_HISTORY"), any(), eq("DELETED"), anyString());
    }
}