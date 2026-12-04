# Performance Report

## 1. Goal
Measure Qaryati under a read-heavy workload and an authenticated write workload, find an
evidence-based bottleneck, apply one optimization, and compare before and after.

## 2. Environment and method
- One Windows laptop runs k6, the Spring Boot application (Java 25, Spring Boot 4.0.8) and
  PostgreSQL 16 together, so absolute numbers are indicative; the before/after ratio is
  what matters.
- Database: local `qaryati_perf` (the seed script is never run on the shared Neon database).
- Data (`perf/seed/seed-perf-data.sql`): 30,000 villages (25,000 APPROVED, 5,000 DRAFT),
  125,000 population records, 20 sources.
- Tool: k6 v2.4.0. Each scenario ramps to 10 virtual users in 5 s, holds 10 users for 40 s
  and ramps down in 5 s, with no think time. One run per scenario and phase.
- An ADMIN account is used; credentials are passed with `-e` and are not stored in the repository.

### Scenarios
| Scenario | Script | Requests |
|---|---|---|
| Read-heavy | `perf/k6/read-scenario.js` | 60% `GET /api/v1/villages?name=...` (random page), 20% `GET /api/v1/villages?governorate=...`, 20% `GET /api/v1/villages/{id}` |
| Write | `perf/k6/write-scenario.js` | `POST /api/v1/villages/{id}/population` on DRAFT villages. Each request validates, inserts the record, writes an audit-log row and re-evaluates the DISPUTED status for that year. |

## 3. Baseline (before)
| Metric | Read | Write |
|---|---|---|
| Average response time | 2.35 s | 45.3 ms |
| p95 latency | 5.67 s | 76.7 ms |
| Throughput | 3.78 req/s | 166.9 req/s |
| Error rate | 0% (0 of 207) | 0% (0 of 8,491) |

## 4. Bottleneck
The write path is fast. The read scenario is slow even though most of its requests are
simple. `EXPLAIN (ANALYZE, BUFFERS)` (`perf/results/explain-before.txt`) shows the cause:

| Query | Plan before | Execution time before |
|---|---|---|
| Name search, count query (Spring Data runs it for every page) | Seq Scan on `villages` | 628.4 ms |
| Name search, page query (`LIMIT 20 OFFSET 200`) | Index Scan on `idx_villages_name_ar` (ordered, filtered) | 128.1 ms |
| Governorate filter | Index Scan on `idx_villages_name_ar` | 3.1 ms |
| Village by id | Index Scan on `villages_pkey` | 0.26 ms |

Name search filters with `LOWER(col) LIKE '%term%'` on `name_ar`, `name_en` and `old_names`.
A leading wildcard cannot use a B-tree index, so the count query reads all 30,000 rows on every
list request. With 10 concurrent users this saturates the CPU, requests queue, and p95 grows
to 5.67 s.

## 5. Optimization
Migration `V17__add_village_search_indexes.sql` adds `pg_trgm` GIN indexes on
`lower(name_ar)`, `lower(name_en)` and `lower(old_names)`, plus a B-tree index on
`lower(governorate)`. The application code and the API are unchanged. The reasoning and the
rejected alternatives (full-text search, caching, removing the count query) are in
[ADR-007](adr/ADR-007-village-search-trigram-indexes.md).

## 6. Result (after)
| Metric | Read before | Read after | Change |
|---|---|---|---|
| Average response time | 2.35 s | 365 ms | -84% |
| p95 latency | 5.67 s | 954 ms | -83% |
| Throughput | 3.78 req/s | 24.1 req/s | x6.4 |
| Error rate | 0% | 0% | none |

| Query (`explain-after.txt`) | Plan after | Time before | Time after |
|---|---|---|---|
| Name search, count query | Bitmap Index Scan on the three trigram indexes (BitmapOr) | 628.4 ms | 12.2 ms |
| Name search, page query | Index Scan on `idx_villages_name_ar` (same plan) | 128.1 ms | 27.4 ms |
| Governorate filter | Index Scan on `idx_villages_name_ar` (same plan) | 3.1 ms | 0.57 ms |
| Village by id | Index Scan on `villages_pkey` | 0.26 ms | 0.16 ms |

The plan that changed is the count query: a sequential scan became an index scan, 628 ms to
12 ms. That query ran on every list request, which explains the throughput gain.

Write scenario, for reference: average 45.3 ms to 22.5 ms, p95 76.7 ms to 37.0 ms, throughput
166.9 to 350.9 req/s, 0% errors in both runs. The index change does not target the write path
(GIN indexes on `villages` do not affect inserts into `population_records`), so this improvement
is most likely run-to-run variation on a shared laptop and is not attributed to the optimization.

## 7. Limitations
- p95 after the change (954 ms) is still above the 800 ms threshold set in `read-scenario.js`.
  The remaining cost is the page query (about 27 ms per run, an ordered scan of
  `idx_villages_name_ar` that filters rows), JSON serialization, and k6, the application and
  the database competing for one laptop with no think time.
- The search term `Beit` matches 3,750 of 30,000 rows, so the index helps less than it would
  for a more selective term.
- The planner still uses `idx_villages_name_ar` for the governorate query because of
  `ORDER BY name_ar LIMIT 20`; the new governorate index was not chosen for that query.
- One run per scenario and phase; no repeated runs, so there is no confidence interval.
- Possible further work (not applied): keyset pagination, avoiding the count query, and
  caching hot searches.

## 8. How to reproduce
1. Create the database `qaryati_perf`, run the application on it so Flyway applies the migrations.
2. Load the data: `psql -U postgres -d qaryati_perf -f perf/seed/seed-perf-data.sql`.
3. Register an ADMIN user for the measurements.
4. Run `k6 run -e K6_USER=... -e K6_PASS=... perf/k6/read-scenario.js`, and the write scenario
   with `-e RUN=0` before the change and `-e RUN=1` after it.
5. Plans: `psql -U postgres -d qaryati_perf -f perf/seed/explain-queries.sql`.

Raw outputs are in `perf/results/`.