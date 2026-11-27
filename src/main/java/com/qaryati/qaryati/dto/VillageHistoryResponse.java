package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.VillageHistory;

import java.time.OffsetDateTime;

public record VillageHistoryResponse(
        Long id,
        Long villageId,
        String overview,
        SourceResponse source,
        String createdBy,
        OffsetDateTime createdAt,
        String updatedBy,
        OffsetDateTime updatedAt
) {

    public static VillageHistoryResponse from(
            Long villageId, VillageHistory history) {
        return new VillageHistoryResponse(
                history.getId(),
                villageId,
                history.getOverview(),
                history.getSource() == null
                        ? null
                        : SourceResponse.from(history.getSource()),
                history.getCreatedBy(),
                history.getCreatedAt(),
                history.getUpdatedBy(),
                history.getUpdatedAt()
        );
    }
}
