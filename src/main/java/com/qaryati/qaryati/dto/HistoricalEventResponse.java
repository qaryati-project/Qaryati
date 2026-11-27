package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.HistoricalEvent;

import java.time.OffsetDateTime;

public record HistoricalEventResponse(
        Long id,
        Long villageId,
        String title,
        String description,
        int startYear,
        Integer endYear,
        SourceResponse source,
        String createdBy,
        OffsetDateTime createdAt,
        String updatedBy,
        OffsetDateTime updatedAt
) {

    public static HistoricalEventResponse from(
            Long villageId, HistoricalEvent event) {
        return new HistoricalEventResponse(
                event.getId(),
                villageId,
                event.getTitle(),
                event.getDescription(),
                event.getStartYear(),
                event.getEndYear(),
                event.getSource() == null
                        ? null
                        : SourceResponse.from(event.getSource()),
                event.getCreatedBy(),
                event.getCreatedAt(),
                event.getUpdatedBy(),
                event.getUpdatedAt()
        );
    }
}