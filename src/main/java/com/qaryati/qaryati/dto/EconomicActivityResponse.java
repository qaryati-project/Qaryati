package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.EconomicActivity;
import com.qaryati.qaryati.enums.EconomicActivityType;

import java.time.OffsetDateTime;

public record EconomicActivityResponse(
    Long id,
    Long villageId,
    String nameAr,
    String nameEn,
    EconomicActivityType activityType,
    String description,
    Long sourceId,
    String createdBy,
    OffsetDateTime createdAt,
    String updatedBy,
    OffsetDateTime updatedAt
) {

    public static EconomicActivityResponse from(
            Long villageId, EconomicActivity activity) {

        return new EconomicActivityResponse(
            activity.getId(),
            villageId,
            activity.getNameAr(),
            activity.getNameEn(),
            activity.getActivityType(),
            activity.getDescription(),
            activity.getSource() == null
                ? null
                : activity.getSource().getId(),
            activity.getCreatedBy(),
            activity.getCreatedAt(),
            activity.getUpdatedBy(),
            activity.getUpdatedAt()
        );
    }
}
