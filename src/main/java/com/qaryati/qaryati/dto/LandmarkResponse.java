package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.Landmark;
import com.qaryati.qaryati.enums.LandmarkType;

import java.time.OffsetDateTime;

public record LandmarkResponse(
        Long id,
        Long villageId,
        String nameAr,
        String nameEn,
        LandmarkType landmarkType,
        String description,
        Double latitude,
        Double longitude,
        SourceResponse source,
        String createdBy,
        OffsetDateTime createdAt,
        String updatedBy,
        OffsetDateTime updatedAt
) {

    public static LandmarkResponse from(Long villageId, Landmark landmark) {
        return new LandmarkResponse(
                landmark.getId(),
                villageId,
                landmark.getNameAr(),
                landmark.getNameEn(),
                landmark.getLandmarkType(),
                landmark.getDescription(),
                landmark.getLatitude(),
                landmark.getLongitude(),
                landmark.getSource() == null
                        ? null
                        : SourceResponse.from(landmark.getSource()),
                landmark.getCreatedBy(),
                landmark.getCreatedAt(),
                landmark.getUpdatedBy(),
                landmark.getUpdatedAt()
        );
    }
}