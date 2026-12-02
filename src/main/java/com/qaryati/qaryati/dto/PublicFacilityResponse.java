package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.PublicFacility;
import com.qaryati.qaryati.enums.PublicFacilityType;

import java.time.OffsetDateTime;

public record PublicFacilityResponse(
    Long id,
    Long villageId,
    String nameAr,
    String nameEn,
    PublicFacilityType facilityType,
    String description,
    Long sourceId,
    String createdBy,
    OffsetDateTime createdAt,
    String updatedBy,
    OffsetDateTime updatedAt
) {

    public static PublicFacilityResponse from(
            Long villageId, PublicFacility facility) {

        return new PublicFacilityResponse(
            facility.getId(),
            villageId,
            facility.getNameAr(),
            facility.getNameEn(),
            facility.getFacilityType(),
            facility.getDescription(),
            facility.getSource() == null
                ? null
                : facility.getSource().getId(),
            facility.getCreatedBy(),
            facility.getCreatedAt(),
            facility.getUpdatedBy(),
            facility.getUpdatedAt()
        );
    }
}
