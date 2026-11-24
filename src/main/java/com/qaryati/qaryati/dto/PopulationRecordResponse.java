package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.PopulationRecord;
import com.qaryati.qaryati.enums.PopulationStatus;

import java.time.OffsetDateTime;

public record PopulationRecordResponse(
        Long id,
        Long villageId,
        int population,
        int referenceYear,
        SourceResponse source,
        PopulationStatus status,
        String notes,
        String createdBy,
        OffsetDateTime createdAt,
        String updatedBy,
        OffsetDateTime updatedAt,
        String verifiedBy,
        OffsetDateTime verifiedAt
) {

    public static PopulationRecordResponse from(
            Long villageId, PopulationRecord record) {
        return new PopulationRecordResponse(
                record.getId(),
                villageId,
                record.getPopulation(),
                record.getReferenceYear(),
                SourceResponse.from(record.getSource()),
                record.getStatus(),
                record.getNotes(),
                record.getCreatedBy(),
                record.getCreatedAt(),
                record.getUpdatedBy(),
                record.getUpdatedAt(),
                record.getVerifiedBy(),
                record.getVerifiedAt()
        );
    }
}
