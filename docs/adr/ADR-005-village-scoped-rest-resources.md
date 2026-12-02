# ADR-005: Village-scoped REST resources and consistent access control

**Status:** Accepted

## Context

Economic activities and public facilities belong to individual villages.
The API must prevent cross-village access and unauthorized modifications
while preserving the existing village approval workflow.

## Decision

- Expose versioned, nested REST endpoints:

  /api/v1/villages/{villageId}/economic-activities

  /api/v1/villages/{villageId}/public-facilities

- Support GET, POST, PUT and DELETE operations.
- Resolve individual resources using both resource ID and village ID.
- Support optional filtering through the type query parameter.
- Use request and response DTOs instead of exposing JPA entities.
- Apply Jakarta Bean Validation to incoming requests.
- Reuse the existing village visibility and write-access rules.
- Allow ADMIN and EDITOR to create and update records.
- Restrict deletion to ADMIN.
- Restrict writes to villages in DRAFT or REJECTED status.
- Require JWT authentication.
- Record creation, modification and deletion using the existing
  transactional audit service described in ADR-002.
- Return standard HTTP status codes, including 201, 204, 400,
  401, 403 and 404.
- Document endpoints, schemas, authentication and errors using
  OpenAPI and the shared Apidog project.

## Alternatives considered

- Use global resource endpoints without a village identifier:
  simpler URLs but less explicit ownership.
- Introduce an independent approval workflow for every record:
  increases complexity and duplicates existing village rules.
- Add pagination immediately:
  unnecessary for the expected small collections of records per village.

## Consequences

- Clear resource ownership and consistent REST semantics.
- Protection against accessing a record through another village.
- Consistent authorization across village modules.
- Auditable changes without duplicating audit infrastructure.
- Approved village information requires reopening the village workflow
  before editing.
- Pagination may be introduced if collection sizes grow.

## Verification

- EconomicActivityServiceTests: 8 tests passed.
- PublicFacilityServiceTests: 8 tests passed.
- VillageCoreIntegrationTests: 13 tests passed.
- Full regression suite: 156 tests passed.
- All 10 CRUD endpoints tested through HTTP.
- HTTP 400, 401, 403 and 404 responses verified.
- Apidog live POST request returned 201 Created.
