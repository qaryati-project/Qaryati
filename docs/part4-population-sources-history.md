# Part 4: sources, audit, population records, history and landmarks

This document explains the provenance, audit and history features. The data model is in
[erd-part4.md](erd-part4.md); the main decisions are in
[ADR-001](adr/ADR-001-population-records-and-conflict-strategy.md),
[ADR-002](adr/ADR-002-audit-log-in-same-transaction.md) and
[ADR-003](adr/ADR-003-history-and-landmarks-model.md).

## Scope
- **Sources**: a shared table of references (book, census, ...) that population records,
  history, events and landmarks point to.
- **Population records**: population as history (value, reference year, source, status),
  with a conflict strategy instead of silent overwriting.
- **History, events and landmarks**: a historical overview, a timeline and landmarks per village.
- **Audit log**: who changed what and when, for every write.

## Endpoints (all under `/api/v1`, all require a JWT)

| Method and path | Purpose | Roles |
|---|---|---|
| `GET /sources?title=&page=&size=` | List and search sources | all |
| `GET /sources/{id}` | One source | all |
| `POST /sources` | Create a source | ADMIN, EDITOR |
| `PUT /sources/{id}` | Update a source | ADMIN, EDITOR |
| `DELETE /sources/{id}` | Delete a source (409 if it is used) | ADMIN |
| `GET /villages/{id}/population` | Population history of a village | all |
| `POST /villages/{id}/population` | Add a population record | ADMIN, EDITOR |
| `PUT /villages/{id}/population/{recordId}` | Update a record | ADMIN, EDITOR |
| `POST /villages/{id}/population/{recordId}/verify` | Verify a record | ADMIN, VERIFIER |
| `DELETE /villages/{id}/population/{recordId}` | Delete a record | ADMIN |
| `GET /population/latest?governorate=` | Latest population of every village | all |
| `GET, PUT, DELETE /villages/{id}/history` | Historical overview (one per village) | read: all; PUT: ADMIN, EDITOR; DELETE: ADMIN |
| `GET, POST /villages/{id}/history-events` | Timeline | read: all; POST: ADMIN, EDITOR |
| `PUT, DELETE /villages/{id}/history-events/{eventId}` | Change or remove an event | PUT: ADMIN, EDITOR; DELETE: ADMIN |
| `GET, POST /villages/{id}/landmarks?type=` | Landmarks, optionally by type | read: all; POST: ADMIN, EDITOR |
| `PUT, DELETE /villages/{id}/landmarks/{landmarkId}` | Change or remove a landmark | PUT: ADMIN, EDITOR; DELETE: ADMIN |
| `GET /audit-log?entityType=&entityId=&page=&size=` | Search the audit log | ADMIN, VERIFIER |

## Who can see and change what
- **Reading:** regular users (`USER`) only see data of `APPROVED` villages (404 otherwise);
  the other roles see all villages. This is `VillageAccessGuard.requireVisibleVillage`.
- **Writing:** population records, the overview, events and landmarks can be created,
  updated and deleted only while the village is `DRAFT` or `REJECTED` (409 otherwise), the same
  rule `VillageService` uses for editing a village. It is implemented once in
  `VillageAccessGuard.requireWritableVillage` and reused everywhere.
- **Verifying** a population record is allowed on any village status: it is a review step
  by a `VERIFIER`, not an edit of the village.

## Data quality and conflicts (population)
- Every record needs a source and a reference year that is not in the future.
- The same source cannot give two values for the same village and year (409); a second
  record from the same source must update the first one.
- Different sources may disagree. Both records are kept, and while no record is verified
  all non-verified records of that year are `DISPUTED`. Nothing is overwritten.
- A `VERIFIER` confirms one record (`VERIFIED`). Verifying is refused (409) if another
  verified record with a different value already exists for the same year.
- When the values agree again, records return to `UNVERIFIED`.
- `GET /population/latest` returns one row per village. For the same year a `VERIFIED`
  record wins over `UNVERIFIED`, and that over `DISPUTED`.

## Audit
Every create, update, delete and verify writes a row to `audit_log` (entity type, entity id,
action, user, time, details) in the **same transaction** as the change, so a change cannot
exist without its audit entry (ADR-002). Updates store the values before and after. The audit
log has no foreign keys, so it also keeps the history of deleted records. For the long
historical overview only its length is stored.

## Native SQL
`GET /population/latest` uses a native query (`PopulationRecordRepository.findLatestPerVillage`)
with PostgreSQL `DISTINCT ON (village_id)`. It gets the most recent record of every village in a
single pass, with a custom ranking (year, then status, then id), which is awkward to express in
JPQL. Everything else uses JPA repositories.

## Error model
Errors are JSON with a single `error` field:

| Status | When |
|---|---|
| 400 | Validation error, malformed JSON, unknown enum value, `end_year` before `start_year`, only one of latitude and longitude |
| 401 | Missing or invalid token, wrong credentials |
| 403 | The role is not allowed to perform the action |
| 404 | Village, source, record, event or landmark not found, or village not visible to the user |
| 409 | Village is not `DRAFT` or `REJECTED`, duplicate record for the same source and year, source still in use, verifying against a conflicting verified record |

Example: `{"error": "Only DRAFT or REJECTED villages can be modified"}`.

## Tests
- Unit tests (Mockito) for the services: `PopulationServiceTests`, `SourceServiceTests`,
  `HistoricalEventServiceTests`, `LandmarkServiceTests`, `VillageHistoryServiceTests`. They
  cover the conflict strategy, the write rule, optional sources, coordinate and year
  validation, and the audit calls.
- The behaviour was also checked manually against a running application with PostgreSQL
  (create, read, filter, 400 and 409 cases, audit entries).