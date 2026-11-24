# ADR-001: Population as historical records with a conflict strategy

**Status:** Accepted

## Context
Population figures come from different sources (censuses, books, local records)
and often disagree for the same year. The specification forbids modelling
population as one permanent number and forbids silently overwriting conflicting data.

## Decision
- Table `population_records` (village, year, value, source, status, audit columns).
- A source is mandatory (`source_id NOT NULL`, FK to `sources`).
- `UNIQUE (village_id, reference_year, source_id)`: one source gives one value per year.
- Different sources may disagree. Nothing is overwritten: when values differ for the same
  village and year, every non-verified record of that year becomes `DISPUTED`.
  Statuses are re-computed on create, update and delete, so a dispute disappears by itself
  when the conflicting record is corrected or removed.
- A `VERIFIER` (or `ADMIN`) can mark one record `VERIFIED`. A verified record is never
  downgraded automatically; editing it resets it to `UNVERIFIED`.
- Two verified records with different values for the same year are not allowed.

## Consequences
+ Full history and provenance are preserved; disagreement is visible to API consumers.
+ Status is derived by one function (`reevaluateStatuses`), easy to unit test.
- A year with a disputed value needs a human decision (verification) to settle it.
