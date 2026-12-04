# ADR-007: Trigram indexes for village name search

**Status:** Accepted

## Context
Village search filters by name with `LOWER(col) LIKE '%term%'` on `name_ar`, `name_en`
and `old_names`. A leading wildcard cannot use a B-tree index, so each search scanned
the whole `villages` table, and it ran twice per request (the page query and the count
query behind pagination). Load testing with k6 on 30,000 villages showed this as the
bottleneck of the read scenario: slow p95 latency and low throughput, while village
details by id, the governorate filter and the write path were fast. The measurements
and `EXPLAIN (ANALYZE, BUFFERS)` plans are in `docs/performance-report.md`.

## Decision
- Add `pg_trgm` GIN indexes on `lower(name_ar)`, `lower(name_en)` and `lower(old_names)`
  (migration `V17__add_village_search_indexes.sql`). The index expressions match the
  ones the query uses, so PostgreSQL can use them for `LIKE '%term%'`.
- Add a B-tree index on `lower(governorate)` for the governorate filter, which compares
  `LOWER(governorate) = LOWER(:value)`.
- Keep the query unchanged: the fix is in the schema, not in application code.

## Alternatives considered
- **PostgreSQL full-text search (`tsvector`)**: matches whole words, not partial names, so
  users typing part of a village name would find less than today.
- **Caching search results**: the number of distinct search/page combinations is large and
  results become stale when villages change; it hides the problem instead of fixing it.
- **Dropping the count query**: removes the total count that clients use for pagination.
- **External search engine**: far too heavy for this system.

## Consequences
+ Name search no longer scans the whole table; the effect is measured in the report.
+ No change in the API or in application code.
- Extra disk space and slightly slower writes to `villages` (GIN index maintenance).
  The write scenario shows no visible regression.
- Requires the `pg_trgm` extension (available on PostgreSQL and on Neon).
- A very common term still matches many rows, so the gain is smaller for it than for a
  selective term; the report states this.