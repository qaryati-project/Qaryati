package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.CulturalCharacteristic;
import com.qaryati.qaryati.enums.CulturalCharacteristicType;

import java.time.OffsetDateTime;

public record CulturalCharacteristicResponse(
    Long id,
    Long villageId,
    String nameAr,
    String nameEn,
    CulturalCharacteristicType characteristicType,
    String description,
    Long sourceId,
    String createdBy,
    OffsetDateTime createdAt,
    String updatedBy,
    OffsetDateTime updatedAt
) {

    public static CulturalCharacteristicResponse from(
            Long villageId, CulturalCharacteristic characteristic) {

        return new CulturalCharacteristicResponse(
            characteristic.getId(),
            villageId,
            characteristic.getNameAr(),
            characteristic.getNameEn(),
            characteristic.getCharacteristicType(),
            characteristic.getDescription(),
            characteristic.getSource() == null
                ? null
                : characteristic.getSource().getId(),
            characteristic.getCreatedBy(),
            characteristic.getCreatedAt(),
            characteristic.getUpdatedBy(),
            characteristic.getUpdatedAt()
        );
    }
}