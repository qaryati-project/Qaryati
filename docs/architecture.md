# Qaryati — Software Architecture

## 1. System Overview

Qaryati is a knowledge platform for documenting Palestinian
villages and their geographical, historical, demographic,
and cultural information.

The system supports authenticated access, role-based
authorization, village management, a review and approval
workflow, nearby places, population records, historical
events, landmarks, sources, and audit logging.

The architecture described in this document reflects the
implementation available in the current integration branch.

## 2. Architectural Style

The backend follows a layered monolithic architecture.

The business functionality is organized into separate
packages and services within a single Spring Boot
application.

The frontend is a separate React application that
communicates with the backend through REST APIs.

PostgreSQL provides relational data storage, while the
OpenStreetMap Nominatim API provides external geocoding.

## 3. High-Level Architecture Diagram

```mermaid
flowchart TD
    U["Platform Users"]
    F["React / Vite Frontend"]

    subgraph B["Spring Boot Backend - Java 21"]
        SEC["Spring Security<br/>JWT Authentication and RBAC"]
        C["REST Controllers<br/>Request Validation and DTOs"]
        S["Business Services<br/>Business Rules and Transactions"]
        G["Village Access Guard"]
        A["Audit Service"]
        R["Repository Layer<br/>Spring Data JPA / Hibernate"]
        GC["Village Geocoding Service"]
        GI["GeocodingClient Interface"]
        N["Nominatim Client<br/>Cache, Rate Limit, Timeouts"]
        E["Exception Handlers"]
        M["Flyway Migrations"]

        SEC --> C
        C --> S
        S --> R
        S --> G
        S --> A
        G --> R
        A --> R
        S --> GC
        GC --> GI
        GI --> N
        C -.-> E
        S -.-> E
    end

    DB[("PostgreSQL Database")]
    API["OpenStreetMap Nominatim API"]

    U --> F
    F -->|"REST / JSON / JWT"| SEC
    R -->|"JDBC"| DB
    M -->|"Schema migrations"| DB
    N -->|"HTTPS / JSON"| API

    classDef client fill:#dbeafe,stroke:#2563eb,color:#172554
    classDef security fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef business fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef data fill:#ede9fe,stroke:#7c3aed,color:#4c1d95
    classDef external fill:#ffedd5,stroke:#ea580c,color:#7c2d12

    class U,F,C client
    class SEC,G security
    class S,A,E business
    class R,DB,M data
    class GC,GI,N,API external
```

The diagram represents the main logical components and
their relationships. Not every service uses every
cross-cutting component shown in the diagram.

## 4. Technology Stack

| Component | Technology | Rationale |
|---|---|---|
| Backend language | Java 21 | Type safety and long-term support |
| Backend framework | Spring Boot 4.0.8 | Dependency injection and application configuration |
| REST API | Spring Web MVC | HTTP-based communication |
| Security | Spring Security and JWT | Authentication and role-based authorization |
| Persistence | Spring Data JPA and Hibernate | Relational persistence and repository abstraction |
| Database | PostgreSQL | Relational integrity and transaction support |
| Database migrations | Flyway | Version-controlled schema evolution |
| Frontend | React and Vite | Component-based user interface |
| External API | OpenStreetMap Nominatim | Geographic coordinate retrieval |
| Build tool | Maven | Dependency and build management |
| Testing | JUnit and Mockito | Automated unit and integration testing |
| Deployment | Docker and Docker Compose | Reproducible local deployment |

## 5. Layer Responsibilities

### 5.1 Presentation Layer

The React frontend provides the user interface.

Its responsibilities include:

- User registration and login.
- Protected frontend routes.
- Village browsing and village details.
- Geographical information and map presentation.
- Historical and heritage information.
- Communication with backend APIs through frontend services.

Relevant frontend directories:

- frontend/src/pages/auth
- frontend/src/pages/villages
- frontend/src/services

Frontend route protection improves the user experience,
but backend authorization remains the security boundary.

### 5.2 Controller Layer

The controller package exposes REST endpoints and delegates
business operations to application services.

Responsibilities include:

- Receiving HTTP requests.
- Mapping endpoint paths and HTTP methods.
- Validating request DTOs where applicable.
- Delegating operations to services.
- Returning HTTP responses.

Business APIs generally use the /api/v1 namespace.
Authentication endpoints use /api/v1/auth.

### 5.3 Service Layer

The service package contains application business logic.

Responsibilities include:

- Applying business rules.
- Managing village operations and workflow.
- Enforcing method-level authorization.
- Defining transaction boundaries.
- Coordinating repositories.
- Invoking geocoding and audit services where required.

The service layer separates business operations from
HTTP-specific controller responsibilities.

### 5.4 Repository Layer

The repository package provides access to persistent data.

Spring Data JPA repositories separate persistence operations
from application business logic.

Repositories support entity retrieval, persistence,
filtering, pagination, and application-specific queries.

### 5.5 Entity and DTO Packages

Entities represent persistent domain objects and their
database relationships.

DTOs define request and response structures for many
application operations.

DTOs help separate the external API contract from internal
persistence models and support input validation.

The current implementation does not necessarily use DTOs
for every endpoint.

### 5.6 Configuration and Exception Handling

The config package includes security configuration,
password configuration, and exception handlers.

Relevant components include:

- SecurityConfig
- PasswordConfig
- GlobalExceptionHandler
- MalformedRequestExceptionHandler
- ResourceExceptionHandler

Custom exceptions represent application-specific failures,
including missing villages and invalid credentials.

Centralized exception handling reduces duplicated error
handling logic in controllers.

### 5.7 External Integration

The geocoding package isolates communication with the
external Nominatim provider.

The GeocodingClient interface separates the application
from the provider-specific implementation.

The integration includes bounded caching, rate limiting,
network timeouts, and graceful degradation.

See [External API Integration](external-api-integration.md)
for implementation details and limitations.

## 6. Main Functional Components

| Component | Main Responsibility |
|---|---|
| AuthService | User authentication and registration-related operations |
| AdminService | Administrative user operations |
| VillageService | Village management and visibility rules |
| VillageWorkflowService | Village review and approval workflow |
| NearbyPlaceService | Geographical relationships and nearby places |
| VillageGeocodingService | Automatic coordinate retrieval |
| PopulationService | Population records |
| VillageHistoryService | Village historical information |
| HistoricalEventService | Historical events |
| LandmarkService | Landmarks |
| SourceService | Information sources |
| AuditService | Audit trail recording and retrieval |
| VillageAccessGuard | Village visibility and writable-state checks |

These components are logical functional boundaries within
one application, not independently deployed microservices.

## 7. Authentication and Authorization

Spring Security protects backend endpoints.

The system uses JWT-based stateless authentication and
role-based authorization.

The supported roles are:

| Role | General Responsibility |
|---|---|
| USER | Access permitted published information |
| EDITOR | Create and edit permitted content |
| VERIFIER | Review and verify submitted content |
| ADMIN | Administrative and authorized management operations |

Exact permissions depend on the individual endpoint and
service method.

### Village Visibility

Regular users can access APPROVED villages.

Staff roles can access additional village states according
to their permissions.

VillageAccessGuard provides reusable visibility checks for
child resources such as population records, history,
historical events, and landmarks.

Its writable-state check permits modification only when
a village is DRAFT or REJECTED. Role authorization must
also be enforced by the calling service.

NearbyPlaceService reuses VillageService.getVillageById()
to enforce the same parent-village visibility rule when
reading nearby places.

This prevents regular users from accessing nearby-place
information attached to unapproved villages.

### Authentication Flow

```mermaid
sequenceDiagram
    participant U as User
    participant F as Frontend
    participant B as Backend
    participant D as PostgreSQL

    U->>F: Enter login credentials
    F->>B: POST /api/v1/auth/login
    B->>D: Retrieve user information
    D-->>B: User record
    B->>B: Validate credentials
    B-->>F: JWT token
    F->>B: Authenticated request with Bearer token
    B->>B: Validate JWT and permissions
    B->>D: Authorized data operation
    D-->>B: Result
    B-->>F: HTTP response
```

The diagram illustrates a successful authentication
and authorized data-access scenario.

## 8. Database and Persistence Architecture

PostgreSQL stores application data in relational tables.

The current domain includes:

- Users
- Villages
- Nearby places
- Sources
- Population records
- Village history
- Historical events
- Landmarks
- Audit logs

Relational storage supports foreign keys, constraints,
structured queries, and transactions.

Flyway manages database schema changes through versioned
SQL migrations.

The reviewed implementation contains migrations V1
through V13.

All thirteen migrations were successfully applied to
fresh PostgreSQL databases during Docker deployment
and isolated integration testing.

Hibernate automatic schema modification is disabled.
Schema evolution is managed through Flyway.

See the existing [Part 4 ERD](erd-part4.md) for its
documented database relationships.

## 9. Transaction Management and Audit Logging

Spring transaction management defines atomic business
operations where transactional annotations are applied.

Read-only transactions are used for selected retrieval
operations.

AuditService records the entity type, entity identifier,
action, acting user, timestamp, and details.

AuditService.record() joins the caller's transaction
when invoked within an existing transaction.

Consequently, an audited change and its audit entry
can be committed or rolled back together.

The acting username is obtained from the Spring
Security context. The system identity is used when
no authenticated user is available.

Audit log search is restricted to ADMIN and VERIFIER.

Audit records are explicitly created by participating
services. Audit logging is not automatically applied
to every application operation.

See [ADR-002](adr/ADR-002-audit-log-in-same-transaction.md)
for the accepted decision and alternatives.

## 10. Geocoding Request Flow

```mermaid
sequenceDiagram
    participant C as Village Controller
    participant S as Village Service
    participant G as Geocoding Service
    participant N as Nominatim Client
    participant A as External API
    participant D as PostgreSQL

    C->>S: Create village
    S->>S: Validate business rules

    opt Both coordinates are missing
        S->>G: Find village coordinates
        G->>N: Lookup Arabic village name

        alt Cache hit
            N-->>G: Cached coordinates
        else Cache miss
            N->>N: Apply rate limit
            N->>A: HTTPS geocoding request

            alt Successful response
                A-->>N: Coordinates
                N->>N: Cache result
                N-->>G: Coordinates
            else Failure or no result
                N-->>G: Empty result
            end
        end

        G-->>S: Geocoding outcome
    end

    S->>D: Save village
    D-->>S: Saved entity
    S-->>C: Result
```

Geocoding failure does not prevent an otherwise valid
village from being created.

## 11. Deployment Architecture

```mermaid
flowchart TD
    CLIENT["Frontend or API Client"]

    subgraph HOST["Docker Host"]
        subgraph NET["Docker Compose Network"]
            BACKEND["Backend Container<br/>Spring Boot / Java 21"]
            DB[("PostgreSQL 16 Container")]
        end

        VOL[("Persistent Docker Volume")]
    end

    NOM["External Nominatim API"]

    CLIENT -->|"HTTP :8080"| BACKEND
    BACKEND -->|"JDBC :5432"| DB
    DB --- VOL
    BACKEND -->|"HTTPS"| NOM
```

The Docker Compose configuration runs the backend and
PostgreSQL in separate containers.

The database is accessible to the backend through the
Docker network and does not publish a host port.

A persistent Docker volume preserves database contents
when the containers are recreated.

Database credentials and the JWT secret are supplied
through environment variables.

The frontend is not included in the current Compose
deployment.

The local deployment uses its own PostgreSQL database,
independent of the team's shared Neon database.

See [Deployment Documentation](deployment.md) for
installation, configuration, and verification instructions.

## 12. Architectural Decisions and Trade-offs

### 12.1 Layered Monolith vs Microservices

Selected approach: Layered monolithic backend.

Benefits:

- Simpler deployment and configuration.
- Lower infrastructure complexity.
- Easier local development and integration testing.
- Straightforward transaction management.

Trade-offs:

- Functional components cannot be deployed independently.
- Scaling generally applies to the whole backend.
- Package and dependency boundaries require discipline.

Microservices could provide independent deployment and
scaling, but would introduce network communication,
distributed consistency, and operational complexity.

The layered monolith is appropriate for the current
project size and educational scope.

### 12.2 Relational Database vs Document Database

Selected approach: PostgreSQL.

Village information includes structured relationships
between villages, population records, sources,
nearby places, and historical information.

A relational database provides foreign keys, constraints,
transactions, and structured querying.

A document database could provide flexible schemas,
but relationship integrity would require additional
application-level handling.

### 12.3 Repository Abstraction vs Direct SQL Everywhere

Selected approach: Spring Data JPA repositories.

Repository abstractions reduce repetitive persistence
code and separate data access from business logic.

Direct SQL can provide greater control for complex
or performance-sensitive queries.

ORM abstractions require careful attention to generated
queries, indexes, and database access patterns.

### 12.4 Stateless JWT vs Server-Side Sessions

Selected approach: JWT-based authentication.

JWT avoids maintaining a server-side session for
each authenticated client.

Trade-offs include token expiration, secure secret
management, and additional considerations for
token revocation.

### 12.5 In-Memory Cache vs Distributed Cache

Selected approach: bounded in-memory geocoding cache.

This avoids introducing additional infrastructure
such as Redis for the current deployment.

The cache is limited to 500 successful lookup results.

Trade-offs include loss of cached data on restart
and lack of cache sharing between backend instances.

### 12.6 Application-Level Audit vs Database Triggers

Selected approach: application-level audit logging.

The application has access to the authenticated user
and business-operation context.

Audit records can participate in the same transaction
as the audited operation.

The main limitation is that participating services
must explicitly invoke AuditService.record().

This decision is documented in the accepted ADR-002.

### 12.7 Docker Compose vs Manual Installation

Selected approach: Docker Compose for local deployment.

Containers provide a reproducible environment for
the application and its database.

Trade-offs include container runtime requirements,
image storage, and additional resource usage.

The current deployment does not provide production
orchestration or high availability.

## 13. Testing and Operational Verification

The project uses automated unit and integration tests.

The geography-related test suite includes:

- External API response handling.
- Geocoding service behavior.
- Cache capacity and duplicate-request prevention.
- Rate limiting and read timeout handling.
- HTTP 429 handling without automatic retry.
- Nearby-place business logic.
- Nearby-place authorization.

On 2026-11-30, all 29 selected geography-related
automated tests passed with zero failures, errors,
or skipped tests.

Database-dependent tests used an isolated PostgreSQL
Docker test database.

Local deployment verification also included:

- Docker image build.
- Backend startup.
- Database connectivity.
- Flyway migrations.
- Authentication.
- Authenticated and unauthenticated API requests.
- Database persistence after container recreation.

These results represent selected geography tests and
deployment smoke tests, not a complete project-wide
regression or performance test report.

## 14. Architectural Limitations and Future Improvements

- The geocoding integration uses synchronous requests.
- The geocoding cache and rate limiter are instance-local.
- Audit logging requires explicit service participation.
- Village visibility rules exist in both VillageService
  and VillageAccessGuard; further consolidation could
  reduce duplication.
- The local deployment does not include the frontend.
- Production HTTPS termination, monitoring, backup
  policies, and high availability require further work.
- Project-wide performance conclusions require the
  dedicated performance testing results.
- This document should be updated after additional
  functional branches are integrated.

## 15. Related Documentation

- [Deployment Guide](deployment.md)
- [External API Integration](external-api-integration.md)
- [Part 4 ERD](erd-part4.md)
- [Population Records, Sources and History](part4-population-sources-history.md)
- [ADR-001: Population Records and Conflict Strategy](adr/ADR-001-population-records-and-conflict-strategy.md)
- [ADR-002: Audit Logging](adr/ADR-002-audit-log-in-same-transaction.md)
- [ADR-003: History and Landmarks Model](adr/ADR-003-history-and-landmarks-model.md)

## 16. Conclusion

Qaryati uses a layered monolithic backend with a
separate frontend, relational persistence, role-based
security, and an isolated external geocoding integration.

The architecture prioritizes maintainability,
separation of responsibilities, testability,
data consistency, and reproducible deployment.

The documented trade-offs reflect the current
application size and project requirements.

## Final Architecture Verification

**Date:** November 30, 2026

The current architecture was verified through automated
regression testing and manual HTTP security testing.

| Verification | Result |
|---|---|
| Geography automated tests | 29/29 passed |
| Complete backend regression suite | 124/124 passed |
| Nearby Places HTTP security tests | 4/4 passed |
| Flyway migration validation | 13/13 validated |
| Docker deployment | Successful |
| Data persistence verification | Successful |

The Nearby Places service reuses the existing village
visibility rules through VillageService.getVillageById(),
avoiding a separate authorization implementation.

HTTP verification confirmed that regular users can access
nearby places of approved villages but cannot access
nearby places of draft villages or create nearby places.

All verification was performed using local Docker
PostgreSQL databases without modifying the shared Neon
database.

The 29 geography tests are included in the 124 regression
tests and are not an additional test count.

These results apply to the current branch snapshot.
Project-wide performance testing and verification after
final branch integration remain separate activities.

## Post-Merge Architecture Verification

Date: November 30, 2026.

The architecture was verified after integrating main (cae539b)
into the deployment branch.

The integration included frontend redesign, versioned
authentication endpoints, and user role audit logging.

| Verification | Result |
|---|---|
| Full automated test suite | 125/125 passed |
| Failures | 0 |
| Errors | 0 |
| Skipped tests | 0 |
| Maven build | BUILD SUCCESS |
| Test execution time | 27.074 seconds |
| Nearby Places HTTP security tests | 4/4 passed |
| Versioned authentication API | Verified |
| JWT authentication | Verified |
| Docker deployment | Successful |
| Flyway migrations validated | 13/13 |
| Backend startup time | 6.155 seconds |

The authentication endpoints now use the /api/v1/auth namespace.

The Nearby Places security fix remains effective after
integration with the latest main branch.

The post-merge results supersede the previous automated
test count of 124.

Testing was performed using an isolated PostgreSQL test
environment and a local Docker deployment.

These results apply to the integrated branch snapshot.
Project-wide performance testing and subsequent team
changes require separate verification.
