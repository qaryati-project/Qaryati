package com.qaryati.qaryati.service;

import com.qaryati.qaryati.dto.AuditLogResponse;
import com.qaryati.qaryati.entity.AuditLog;
import com.qaryati.qaryati.repository.AuditLogRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Records who changed what and when. record() joins the caller's transaction,
 * so a change and its audit entry are saved (or rolled back) together.
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(String entityType, Long entityId,
                       String action, String details) {
        auditLogRepository.save(new AuditLog(
                entityType, entityId, action, currentUsername(), details));
    }

    public String currentUsername() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return "system";
        }

        return authentication.getName();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'VERIFIER')")
    public Page<AuditLogResponse> search(
            String entityType, Long entityId, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid page number or page size");
        }

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(Sort.Direction.DESC, "performedAt"));

        boolean hasType = entityType != null && !entityType.isBlank();

        Page<AuditLog> result;
        if (hasType && entityId != null) {
            result = auditLogRepository.findByEntityTypeAndEntityId(
                    entityType.trim(), entityId, pageable);
        } else if (hasType) {
            result = auditLogRepository.findByEntityType(
                    entityType.trim(), pageable);
        } else {
            result = auditLogRepository.findAll(pageable);
        }

        return result.map(AuditLogResponse::from);
    }
}
