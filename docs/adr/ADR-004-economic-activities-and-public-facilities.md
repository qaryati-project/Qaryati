# ADR-004: Separate models for economic activities and public facilities

**Status:** Accepted

## Context

Qaryati documents agricultural products, crops, crafts, industries,
and selected public facilities as part of each village's profile.

These records provide descriptive village information rather than
municipal service or complaint management.

## Decision

- Create two independent tables: `economic_activities` and
  `public_facilities`.
- Associate each record with a village through a mandatory foreign key.
- Use dedicated Java enums and database CHECK constraints for categories.
- Support Arabic names and optional English names and descriptions.
- Allow optional references to the shared `sources` table.
- Protect referenced sources from deletion through `SourceService`.
- Use ON DELETE CASCADE for village-owned records.
- Maintain database changes through Flyway migrations V14 and V15.
- Add indexes for village-based category filtering and source lookups.
- Reuse the provenance principles established in ADR-001 and ADR-003.

## Alternatives considered

- Store economic and facility information as text in the villages table:
  simpler, but makes filtering and structured validation difficult.
- Use one generic village information table:
  reduces table count but weakens domain-specific constraints.
- Require a source for every record:
  improves provenance but prevents documenting information whose
  original source is unavailable.

## Consequences

- Independent and maintainable domain models.
- Consistent validation at application and database levels.
- Efficient village-based filtering.
- Missing sources are supported without inventing references.
- Additional tables, repositories, services and migrations are required.
- New categories require coordinated enum and database constraint changes.

## Verification

- Flyway migrations V14 and V15 applied successfully.
- Unit, integration and HTTP CRUD tests passed.
- Source deletion protection covered by regression tests.
