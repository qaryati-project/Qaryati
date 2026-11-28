package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.HistoricalEventRequest;
import com.qaryati.qaryati.dto.HistoricalEventResponse;
import com.qaryati.qaryati.entity.HistoricalEvent;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.HistoricalEventRepository;
import com.qaryati.qaryati.repository.SourceRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoricalEventServiceTests {

    private static final long VILLAGE_ID = 1L;
    private static final long EVENT_ID = 7L;

    @Mock
    private HistoricalEventRepository eventRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private VillageAccessGuard villageAccessGuard;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private HistoricalEventService eventService;

    private HistoricalEvent event(String title, int startYear) {
        HistoricalEvent event = new HistoricalEvent();
        event.setVillage(new Village());
        event.setTitle(title);
        event.setStartYear(startYear);
        return event;
    }

    // ---------- create ----------

    @Test
    void createStoresEventWithoutSourceAndWritesAudit() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(auditService.currentUsername()).thenReturn("editor1");
        when(eventRepository.saveAndFlush(any(HistoricalEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HistoricalEventRequest request = new HistoricalEventRequest(
                "  Roman period  ", null, 100, 300, null);

        HistoricalEventResponse response =
                eventService.create(VILLAGE_ID, request);

        assertEquals("Roman period", response.title());
        assertEquals(100, response.startYear());
        assertEquals(300, response.endYear());
        assertEquals("editor1", response.createdBy());
        assertNull(response.source());

        verify(auditService).record(
                eq("HISTORICAL_EVENT"), any(), eq("CREATED"), anyString());
    }

    @Test
    void createRejectsEndYearBeforeStartYear() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());

        HistoricalEventRequest request = new HistoricalEventRequest(
                "Invalid period", null, 500, 100, null);

        assertThrows(IllegalArgumentException.class,
                () -> eventService.create(VILLAGE_ID, request));

        verify(eventRepository, never()).saveAndFlush(any());
    }

    @Test
    void createThrowsWhenSourceDoesNotExist() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(sourceRepository.findById(5L)).thenReturn(Optional.empty());

        HistoricalEventRequest request = new HistoricalEventRequest(
                "Ottoman period", null, 1516, 1917, 5L);

        assertThrows(ResourceNotFoundException.class,
                () -> eventService.create(VILLAGE_ID, request));

        verify(eventRepository, never()).saveAndFlush(any());
    }

    @Test
    void createIsRejectedWhenVillageIsNotEditable() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenThrow(new IllegalStateException(
                        "Only DRAFT or REJECTED villages can be modified"));

        HistoricalEventRequest request = new HistoricalEventRequest(
                "Roman period", null, 100, 300, null);

        assertThrows(IllegalStateException.class,
                () -> eventService.create(VILLAGE_ID, request));

        verify(eventRepository, never()).saveAndFlush(any());
        verify(auditService, never()).record(
                anyString(), any(), anyString(), anyString());
    }

    // ---------- update ----------

    @Test
    void updateChangesEventAndRecordsBeforeAndAfter() {
        HistoricalEvent existing = event("Old title", 100);

        when(eventRepository.findByIdAndVillageId(EVENT_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));
        when(auditService.currentUsername()).thenReturn("editor2");
        when(eventRepository.saveAndFlush(any(HistoricalEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HistoricalEventRequest request = new HistoricalEventRequest(
                "New title", "Details", 150, null, null);

        HistoricalEventResponse response =
                eventService.update(VILLAGE_ID, EVENT_ID, request);

        assertEquals("New title", response.title());
        assertEquals(150, response.startYear());
        assertEquals("editor2", response.updatedBy());

        verify(auditService).record(
                eq("HISTORICAL_EVENT"), any(), eq("UPDATED"), anyString());
    }

    @Test
    void updateThrowsWhenEventDoesNotBelongToVillage() {
        when(eventRepository.findByIdAndVillageId(EVENT_ID, VILLAGE_ID))
                .thenReturn(Optional.empty());

        HistoricalEventRequest request = new HistoricalEventRequest(
                "Title", null, 100, null, null);

        assertThrows(ResourceNotFoundException.class,
                () -> eventService.update(VILLAGE_ID, EVENT_ID, request));
    }

    // ---------- delete ----------

    @Test
    void deleteRemovesEventAndRecordsAudit() {
        HistoricalEvent existing = event("Roman period", 100);

        when(eventRepository.findByIdAndVillageId(EVENT_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        eventService.delete(VILLAGE_ID, EVENT_ID);

        verify(eventRepository).delete(existing);
        verify(auditService).record(
                eq("HISTORICAL_EVENT"), eq(EVENT_ID), eq("DELETED"), anyString());
    }

    // ---------- read ----------

    @Test
    void getTimelineReturnsEventsInRepositoryOrder() {
        when(eventRepository.findByVillageIdOrderByStartYearAscIdAsc(VILLAGE_ID))
                .thenReturn(List.of(
                        event("Roman period", 100),
                        event("Ottoman period", 1516)));

        List<HistoricalEventResponse> timeline =
                eventService.getTimeline(VILLAGE_ID);

        assertEquals(2, timeline.size());
        assertEquals("Roman period", timeline.get(0).title());
        assertEquals("Ottoman period", timeline.get(1).title());
    }
}