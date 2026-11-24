# ADR-002: Application-level audit log written in the same transaction

**Status:** Accepted

## Context
Important changes must be auditable: who changed what and when.

## Decision
- Table `audit_log` (entity type, entity id, action, user, timestamp, details).
- `AuditService.record(...)` joins the caller's transaction (`REQUIRED`), so a change and
  its audit entry are committed or rolled back together.
- The acting user comes from the Spring Security context (`system` if none).
- No foreign key on `entity_id`: the log must survive deletion of the audited entity.
- Read access (`GET /api/v1/audit-log`) is limited to `ADMIN` and `VERIFIER`.

## Alternatives considered
- Database triggers: they do not know the application user.
- JPA/Hibernate Envers: heavier, versions every column; we only need a readable trail.

## Consequences
+ Simple, explicit, testable. - Every service must call `record(...)` deliberately.
