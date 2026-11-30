# External API Integration

## 1. Overview

Qaryati integrates with the OpenStreetMap Nominatim Geocoding API
to retrieve geographic coordinates for Palestinian villages.

The integration reduces manual data entry and supports the
geographical information and map features of the platform.

Geocoding is optional during village creation. A temporary
failure of the external service does not prevent the village
from being created.

## 2. External API Provider

| Property | Value |
|---|---|
| Provider | OpenStreetMap Nominatim |
| Purpose | Forward geocoding |
| Protocol | HTTPS |
| HTTP Method | GET |
| Endpoint | /search |
| Response Format | JSON |
| Authentication | No API key required |
| Base URL | https://nominatim.openstreetmap.org |

The request includes the following query parameters:

- `q`: Village or place name.
- `format`: JSON.
- `limit`: 1.

The client identifies itself using the following User-Agent:

`Qaryati/1.0 (educational project)`

## 3. Integration Architecture

The integration is separated into the following components:

| Component | Responsibility |
|---|---|
| VillageService | Manages village creation and persistence |
| VillageGeocodingService | Coordinates the geocoding operation |
| GeocodingClient | Defines the external geocoding abstraction |
| NominatimGeocodingClient | Implements communication with Nominatim |
| GeoCoordinates | Represents latitude and longitude |
| VillageRepository | Persists village information |

The dependency flow is:

    VillageService
        -> VillageGeocodingService
            -> GeocodingClient
                -> NominatimGeocodingClient
                    -> Nominatim API

The GeocodingClient interface separates business logic from
the external provider implementation.

This design improves testability and allows another geocoding
provider to be introduced without changing the core village
business logic.

## 4. Geocoding Workflow

1. An authorized ADMIN or EDITOR creates a village.
2. VillageService checks whether both latitude and longitude
   are missing.
3. VillageGeocodingService requests coordinates using the
   Arabic village name.
4. NominatimGeocodingClient validates the input.
5. The client checks its local cache.
6. On a cache miss, the client applies rate limiting and
   sends an HTTP request to Nominatim.
7. A successful response is converted into GeoCoordinates.
8. Coordinates are converted to BigDecimal with six decimal
   places using HALF_UP rounding.
9. The village is saved in PostgreSQL.

If geocoding fails, the village can still be saved without
automatically retrieved coordinates.

Existing manually supplied coordinates are not overwritten
by automatic geocoding.

## 5. Caching Strategy

The integration uses a bounded in-memory cache implemented
using LinkedHashMap.

| Property | Implementation |
|---|---|
| Cache type | In-memory |
| Maximum size | 500 entries |
| Cache key | Trimmed, lowercase place name |
| Cached value | Successful GeoCoordinates result |
| Eviction policy | FIFO |
| Expiration | No time-based expiration |
| Persistence | Not persisted across application restarts |

Only successful geocoding results are cached.

When the maximum size is exceeded, the oldest inserted
entry is removed.

### Design Rationale

Caching reduces duplicate external requests, improves
response times for repeated lookups, and reduces load on
the external provider.

An in-memory cache was selected instead of Redis because
the current application has a small deployment scope and
does not require additional caching infrastructure.

### Trade-offs

- Cached results are lost when the application restarts.
- Cache contents are not shared between application instances.
- Cached coordinates may become outdated.
- Unsuccessful lookups are not cached and may be requested again.

## 6. Rate Limiting

The client enforces a minimum interval of 1000 milliseconds
between the completion of one external request and the
start of the next request.

The geocoding method is synchronized to prevent concurrent
requests through the same client instance.

Cache hits do not generate external HTTP requests.

### Design Rationale

Rate limiting reduces unnecessary pressure on the external
service and helps avoid excessive request frequency.

### Trade-offs

Synchronization and waiting may increase response times
when multiple geocoding requests arrive concurrently.

The rate limit applies to a single client instance rather
than globally across multiple deployed application instances.

## 7. Timeout Configuration

| Timeout | Value |
|---|---|
| Connection timeout | 5 seconds |
| Read timeout | 10 seconds |

The timeouts are configured using SimpleClientHttpRequestFactory
and Spring RestClient.

Connection timeouts prevent indefinite waiting while establishing
a connection.

Read timeouts limit waiting for data from the external service.

These are separate network timeout settings, not a guaranteed
maximum duration for the entire village creation operation.

## 8. Error Handling and Graceful Degradation

The geocoding client returns Optional.empty() when a lookup
cannot produce usable coordinates.

Handled scenarios include:

- Null or blank place names.
- Empty API responses.
- No matching locations.
- HTTP server errors.
- HTTP 429 Too Many Requests.
- Invalid JSON responses.
- Connection failures and timeouts.
- Coordinate parsing failures.

External service failures do not prevent village creation.

This approach reduces coupling between the availability of
Nominatim and the availability of the Qaryati application.

## 9. Retry Strategy

Automatic retries are not implemented in the current version.

This is an intentional design choice because:

- Geocoding is not essential for saving a village.
- Repeated requests may increase pressure on the provider.
- Retries may increase response latency.
- A failed lookup can be corrected by supplying coordinates
  manually.

HTTP 429 responses are handled without immediate retries.

The current implementation does not process the Retry-After
header or implement exponential backoff.

A future asynchronous geocoding mechanism could support
bounded retries with exponential backoff and provider-aware
rate limiting.

## 10. Configuration and Security

The provider base URL is configured in application.properties:

    geocoding.nominatim.base-url=https://nominatim.openstreetmap.org

The integration uses HTTPS for the external provider.

No external API credentials are required.

The external request contains the place name rather than
application passwords, JWT tokens, or user credentials.

The provider URL can be replaced with a local HTTP server
during automated testing.

## 11. Automated Testing

The NominatimGeocodingClientTests class contains the
following eleven automated test cases:

| Test Scenario | Result |
|---|---|
| Null place name | PASS |
| Blank place name | PASS |
| Successful coordinate retrieval | PASS |
| No matching location | PASS |
| HTTP 500 server error | PASS |
| Duplicate request caching | PASS |
| Maximum cache size and eviction | PASS |
| Invalid JSON response | PASS |
| Minimum request interval | PASS |
| Read timeout handling | PASS |
| HTTP 429 without automatic retry | PASS |

The tests use a local HTTP server to simulate external
API responses without depending on the live Nominatim service.

The cache capacity test directly inspects the internal
cache to verify its size and eviction behavior.

Additional tests verify the geocoding service, its integration
with village creation, and nearby-place business logic and
authorization.

### Geography Test Execution Results

Execution date: 2026-11-30

| Metric | Result |
|---|---|
| Total tests | 29 |
| Passed | 29 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Execution time | 21.548 seconds |
| Build status | BUILD SUCCESS |

Tests requiring PostgreSQL were executed using an isolated
Docker test database named qaryati_test.

The shared Neon database was not used for this test execution.

## 12. Current Limitations and Future Improvements

The current implementation is suitable for the educational
project and its small deployment scope.

Known limitations include:

- The first geocoding result may not always identify the
  intended Palestinian village.
- Coordinates are not independently verified for geographical
  accuracy.
- The cache does not implement expiration or distributed storage.
- External requests are synchronous and may extend the village
  creation transaction.
- External failures are not currently recorded through
  dedicated structured logging or monitoring.
- Automatic retry and Retry-After handling are not implemented.
- Automatic geocoding is performed during creation, not during
  village updates.
- Connection timeout behavior has not been independently
  verified by a dedicated automated test.
- Live Nominatim integration has not been verified during
  this final automated test execution.

Potential future improvements include:

- More precise geographical search queries.
- Coordinate validation and result disambiguation.
- Cache expiration.
- Structured logging and monitoring.
- Asynchronous geocoding.
- Distributed rate limiting for multi-instance deployments.
- Review of provider usage and attribution requirements
  before production deployment.

## 13. Conclusion

The external API integration provides an abstraction-based
geocoding mechanism with bounded caching, rate limiting,
network timeouts, and graceful degradation.

The selected design prioritizes simplicity, maintainability,
testability, and application availability.

All 29 selected geography-related automated tests passed
successfully in the isolated test environment.
