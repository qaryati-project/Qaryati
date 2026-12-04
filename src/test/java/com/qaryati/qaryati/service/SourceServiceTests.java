package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.SourceRequest;
import com.qaryati.qaryati.dto.SourceResponse;
import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.enums.SourceType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.HistoricalEventRepository;
import com.qaryati.qaryati.repository.LandmarkRepository;
import com.qaryati.qaryati.repository.PopulationRecordRepository;
import com.qaryati.qaryati.repository.SourceRepository;
import com.qaryati.qaryati.repository.EconomicActivityRepository;
import com.qaryati.qaryati.repository.PublicFacilityRepository;
import com.qaryati.qaryati.repository.CulturalCharacteristicRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SourceServiceTests {

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private PopulationRecordRepository populationRecordRepository;

    @Mock
    private HistoricalEventRepository historicalEventRepository;

    @Mock
    private LandmarkRepository landmarkRepository;

    @Mock
    private VillageHistoryRepository villageHistoryRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private EconomicActivityRepository economicActivityRepository;

    @Mock
    private PublicFacilityRepository publicFacilityRepository;

    @Mock
    private CulturalCharacteristicRepository culturalCharacteristicRepository;

    @InjectMocks
    private SourceService sourceService;

    @Test
    void createStoresSourceAndRecordsWhoCreatedIt() {
        when(auditService.currentUsername()).thenReturn("editor1");
        when(sourceRepository.save(any(Source.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SourceResponse response = sourceService.create(new SourceRequest(
                "  Palestinian Census 1997  ",
                SourceType.CENSUS,
                "PCBS", null, 1997, "https://www.pcbs.gov.ps"));

        assertEquals("Palestinian Census 1997", response.title());
        assertEquals("editor1", response.createdBy());
        assertEquals(SourceType.CENSUS, response.sourceType());
    }

    @Test
    void deleteIsBlockedWhileSourceIsReferenced() {
        Source source = new Source();
        source.setTitle("Census");

        when(sourceRepository.findById(1L)).thenReturn(Optional.of(source));
        when(populationRecordRepository.existsBySourceId(1L)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> sourceService.delete(1L));

        verify(sourceRepository, never()).delete(any(Source.class));
    }

    @Test
    void deleteIsBlockedWhileSourceIsUsedByAHistoricalEvent() {
        Source source = new Source();
        source.setTitle("Book");

        when(sourceRepository.findById(2L)).thenReturn(Optional.of(source));
        when(populationRecordRepository.existsBySourceId(2L)).thenReturn(false);
        when(historicalEventRepository.existsBySourceId(2L)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> sourceService.delete(2L));

        verify(sourceRepository, never()).delete(any(Source.class));
    }

    @Test
    void getThrowsWhenSourceDoesNotExist() {
        when(sourceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> sourceService.get(99L));
    }

    @Test
    void deleteIsBlockedWhileSourceIsUsedByEconomicActivity() {
        Source source = new Source();
        source.setTitle("Agriculture Report");

        when(sourceRepository.findById(3L))
                .thenReturn(Optional.of(source));

        when(economicActivityRepository.existsBySourceId(3L))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> sourceService.delete(3L));

        verify(sourceRepository, never())
                .delete(any(Source.class));
    }

    @Test
    void deleteIsBlockedWhileSourceIsUsedByPublicFacility() {
        Source source = new Source();
        source.setTitle("Community Facilities Report");

        when(sourceRepository.findById(4L))
                .thenReturn(Optional.of(source));

        when(publicFacilityRepository.existsBySourceId(4L))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> sourceService.delete(4L));

        verify(sourceRepository, never())
                .delete(any(Source.class));
    }


    @Test
    void deleteIsBlockedWhileSourceIsUsedByACulturalCharacteristic() {
        Source source = new Source();
        source.setTitle("Heritage book");

        when(sourceRepository.findById(5L))
                .thenReturn(Optional.of(source));

        when(culturalCharacteristicRepository.existsBySourceId(5L))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> sourceService.delete(5L));

        verify(sourceRepository, never())
                .delete(any(Source.class));
    }
}
