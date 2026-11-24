package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.AuditLog;

import java.time.OffsetDateTime;

public record AuditLogResponse(
        Long id,
        String entityType,
        Long entityId,
        String action,
        String performedBy,
        OffsetDateTime performedAt,
        String details
) {

    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getEntityType(),
                log.getEntityId(),
                log.getAction(),
                log.getPerformedBy(),
                log.getPerformedAt(),
                log.getDetails()
        );
    }
}
