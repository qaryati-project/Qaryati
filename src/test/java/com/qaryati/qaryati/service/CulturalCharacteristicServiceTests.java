package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.CulturalCharacteristicRequest;
import com.qaryati.qaryati.dto.CulturalCharacteristicResponse;
import com.qaryati.qaryati.entity.CulturalCharacteristic;
import com.qaryati.qaryati.entity.Village;
import com.qaryati.qaryati.enums.CulturalCharacteristicType;
import com.qaryati.qaryati.exception.ResourceNotFoundException;
import com.qaryati.qaryati.repository.CulturalCharacteristicRepository;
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
class CulturalCharacteristicServiceTests {

    private static final long VILLAGE_ID = 1L;
    private static final long CHARACTERISTIC_ID = 6L;

    @Mock
    private CulturalCharacteristicRepository characteristicRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private VillageAccessGuard villageAccessGuard;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private CulturalCharacteristicService characteristicService;

    private CulturalCharacteristic characteristic(
            String nameAr, CulturalCharacteristicType type) {

        CulturalCharacteristic characteristic = new CulturalCharacteristic();
        characteristic.setVillage(new Village());
        characteristic.setNameAr(nameAr);
        characteristic.setCharacteristicType(type);
        return characteristic;
    }

    // ---------- create ----------

    @Test
    void createStoresCharacteristicWithoutSourceAndWritesAudit() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(auditService.currentUsername()).thenReturn("editor1");
        when(characteristicRepository
                .saveAndFlush(any(CulturalCharacteristic.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CulturalCharacteristicRequest request =
                new CulturalCharacteristicRequest(
                        "  Olive oil pressing  ",
                        "Olive oil pressing",
                        CulturalCharacteristicType.AGRICULTURAL_PRACTICE,
                        null,
                        null);

        CulturalCharacteristicResponse response =
                characteristicService.create(VILLAGE_ID, request);

        assertEquals("Olive oil pressing", response.nameAr());
        assertEquals(CulturalCharacteristicType.AGRICULTURAL_PRACTICE,
                response.characteristicType());
        assertEquals("editor1", response.createdBy());
        assertNull(response.sourceId());

        verify(auditService).record(
                eq("CULTURAL_CHARACTERISTIC"), any(), eq("CREATED"),
                anyString());
    }

    @Test
    void createThrowsWhenSourceDoesNotExist() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenReturn(new Village());
        when(sourceRepository.findById(9L)).thenReturn(Optional.empty());

        CulturalCharacteristicRequest request =
                new CulturalCharacteristicRequest(
                        "Embroidery",
                        null,
                        CulturalCharacteristicType.TRADITIONAL_CRAFT,
                        null,
                        9L);

        assertThrows(ResourceNotFoundException.class,
                () -> characteristicService.create(VILLAGE_ID, request));

        verify(characteristicRepository, never()).saveAndFlush(any());
    }

    @Test
    void createIsRejectedWhenVillageIsNotEditable() {
        when(villageAccessGuard.requireWritableVillage(VILLAGE_ID))
                .thenThrow(new IllegalStateException(
                        "Only DRAFT or REJECTED villages can be modified"));

        CulturalCharacteristicRequest request =
                new CulturalCharacteristicRequest(
                        "Maqluba",
                        null,
                        CulturalCharacteristicType.TRADITIONAL_FOOD,
                        null,
                        null);

        assertThrows(IllegalStateException.class,
                () -> characteristicService.create(VILLAGE_ID, request));

        verify(characteristicRepository, never()).saveAndFlush(any());
        verify(auditService, never()).record(
                anyString(), any(), anyString(), anyString());
    }

    // ---------- update / delete ----------

    @Test
    void updateChangesCharacteristicAndRecordsAudit() {
        CulturalCharacteristic existing = characteristic(
                "Old name", CulturalCharacteristicType.OTHER);

        when(characteristicRepository
                .findByIdAndVillageId(CHARACTERISTIC_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));
        when(auditService.currentUsername()).thenReturn("editor2");
        when(characteristicRepository
                .saveAndFlush(any(CulturalCharacteristic.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CulturalCharacteristicRequest request =
                new CulturalCharacteristicRequest(
                        "New name",
                        null,
                        CulturalCharacteristicType.TRADITIONAL_CRAFT,
                        "Details",
                        null);

        CulturalCharacteristicResponse response =
                characteristicService.update(
                        VILLAGE_ID, CHARACTERISTIC_ID, request);

        assertEquals("New name", response.nameAr());
        assertEquals(CulturalCharacteristicType.TRADITIONAL_CRAFT,
                response.characteristicType());
        assertEquals("editor2", response.updatedBy());

        verify(auditService).record(
                eq("CULTURAL_CHARACTERISTIC"), any(), eq("UPDATED"),
                anyString());
    }

    @Test
    void updateThrowsWhenCharacteristicDoesNotBelongToVillage() {
        when(characteristicRepository
                .findByIdAndVillageId(CHARACTERISTIC_ID, VILLAGE_ID))
                .thenReturn(Optional.empty());

        CulturalCharacteristicRequest request =
                new CulturalCharacteristicRequest(
                        "Name",
                        null,
                        CulturalCharacteristicType.CUSTOM,
                        null,
                        null);

        assertThrows(ResourceNotFoundException.class,
                () -> characteristicService.update(
                        VILLAGE_ID, CHARACTERISTIC_ID, request));
    }

    @Test
    void deleteRemovesCharacteristicAndRecordsAudit() {
        CulturalCharacteristic existing = characteristic(
                "Embroidery", CulturalCharacteristicType.TRADITIONAL_CRAFT);

        when(characteristicRepository
                .findByIdAndVillageId(CHARACTERISTIC_ID, VILLAGE_ID))
                .thenReturn(Optional.of(existing));

        characteristicService.delete(VILLAGE_ID, CHARACTERISTIC_ID);

        verify(characteristicRepository).delete(existing);
        verify(auditService).record(
                eq("CULTURAL_CHARACTERISTIC"), eq(CHARACTERISTIC_ID),
                eq("DELETED"), anyString());
    }

    // ---------- read ----------

    @Test
    void getAllWithoutTypeReturnsEverythingOfTheVillage() {
        when(characteristicRepository.findByVillageIdOrderByIdAsc(VILLAGE_ID))
                .thenReturn(List.of(
                        characteristic("Embroidery",
                                CulturalCharacteristicType.TRADITIONAL_CRAFT),
                        characteristic("Maqluba",
                                CulturalCharacteristicType.TRADITIONAL_FOOD)));

        List<CulturalCharacteristicResponse> result =
                characteristicService.getAll(VILLAGE_ID, null);

        assertEquals(2, result.size());
        verify(characteristicRepository, never())
                .findByVillageIdAndCharacteristicTypeOrderByIdAsc(
                        any(), any());
    }

    @Test
    void getAllFiltersByType() {
        when(characteristicRepository
                .findByVillageIdAndCharacteristicTypeOrderByIdAsc(
                        VILLAGE_ID,
                        CulturalCharacteristicType.TRADITIONAL_FOOD))
                .thenReturn(List.of(
                        characteristic("Maqluba",
                                CulturalCharacteristicType.TRADITIONAL_FOOD)));

        List<CulturalCharacteristicResponse> result =
                characteristicService.getAll(
                        VILLAGE_ID,
                        CulturalCharacteristicType.TRADITIONAL_FOOD);

        assertEquals(1, result.size());
        assertEquals(CulturalCharacteristicType.TRADITIONAL_FOOD,
                result.get(0).characteristicType());
        verify(characteristicRepository, never())
                .findByVillageIdOrderByIdAsc(any());
    }

    @Test
    void getByIdThrowsWhenCharacteristicDoesNotExist() {
        when(characteristicRepository
                .findByIdAndVillageId(CHARACTERISTIC_ID, VILLAGE_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> characteristicService.getById(
                        VILLAGE_ID, CHARACTERISTIC_ID));
    }
}