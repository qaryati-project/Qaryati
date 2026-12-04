# Qaryati – Palestinian Villages Knowledge Platform

## 1. Project Overview

Qaryati is a web-based platform developed to document Palestinian villages and preserve their history, culture, and heritage.

The platform provides structured information about villages, including their geographical locations, population records, historical events, landmarks, and related sources.

The main goal is to collect village information in one platform while maintaining data quality, security, historical records, and reliable sources.

This project was developed as part of the Advanced Software Engineering course under the supervision of Dr. Amjad AbuHassan.

## 2. Team Responsibilities

| Member | Responsibilities |
|---|---|
| Member 1 | Authentication, Authorization, User Management, Frontend, and main project documentation |
| Member 2 | Village Core, Identity, Names, Administrative Information, Agriculture, Local Economy, Public Facilities, and ERD |
| Member 3 | Geography, External API Integration, Docker, Architecture Diagram, and Deployment |
| Member 4 | Population, Sources, History, Heritage, Landmarks, Cultural Characteristics, and Performance Testing |

## 3. Technologies Used

### Backend

- Java 21
- Spring Boot 4.0.8
- Spring Security
- Spring Data JPA
- Hibernate
- JWT
- BCrypt
- Maven
- Flyway

### Frontend

- React 19
- Vite 8
- React Router
- JavaScript
- HTML and CSS
- SVG for population charts

### Database

- PostgreSQL
- Neon Cloud
- pgAdmin 4

### Testing and Documentation

- JUnit
- Mockito
- Spring Boot Test
- MockMvc
- Apidog
- OpenAPI
- Git and GitHub

## 4. System Architecture

The project follows a layered architecture that separates the user interface, business logic, and database access.

The main layers are:

- Presentation Layer: React frontend.
- Controller Layer: REST API endpoints.
- Service Layer: Business logic, validation, authorization, and workflow rules.
- Repository Layer: Database access using Spring Data JPA.
- Database Layer: PostgreSQL hosted on Neon Cloud.

The frontend communicates with the backend through REST APIs. The backend processes requests, applies business and security rules, and communicates with the database.

### Architecture Diagram

The complete architecture diagram, layer responsibilities, architectural trade-offs, and deployment architecture are available in the [Software Architecture Documentation](docs/architecture.md).

## 5. Main Features

### Authentication and User Management

- User registration.
- User login.
- Password hashing using BCrypt.
- JWT-based authentication.
- Role-based authorization.
- User role management.
- Audit logging for user role changes.

### Village Management

- Village information and identity.
- Village names and administrative information.
- Village search and filtering.
- Village review and approval workflow.

### Geography

- Village coordinates.
- Location descriptions.
- Map presentation.
- Nearby places.
- External geographical API integration.

### Population and Sources

- Historical population records.
- Reference years and data sources.
- Population record verification.
- Conflict detection between different sources.
- Latest population records using a native SQL query.

### History and Heritage

- Historical overview.
- Historical timeline.
- Historical landmarks.
- Source references.
- Audit logging.

### User Interface

- Home page.
- Login and registration pages.
- Village listing.
- Village details.
- Historical timeline.
- Population table and dynamic chart.
- Landmarks.
- Photo gallery.
- Maps and nearby places.

## 6. Authentication and Authorization

The application uses Spring Security and JWT for authentication.

New users receive the USER role by default. Passwords are hashed using BCrypt before being stored in the database.

After a successful login, the backend generates a signed JWT with a lifetime of one hour.

Protected API requests must include the token in the Authorization header:

`Authorization: Bearer <JWT_TOKEN>`

The application uses stateless authentication.

### User Roles

| Role | Main Permissions |
|---|---|
| USER | Read approved village information |
| EDITOR | Create and update village information and submit villages for review |
| VERIFIER | Review and verify information, approve or reject villages, and access audit records |
| ADMIN | Manage user roles and perform authorized administrative operations |

Role permissions are enforced in the backend using Spring Security and method-level authorization.

Administrators cannot assign the ADMIN role through the role management endpoint or change their own role.

## 7. Village Review Workflow

Village information follows a review process before it becomes visible to regular users.

The main workflow is:

DRAFT → PENDING_REVIEW → APPROVED

A village may also be rejected during the review process.

ADMIN and EDITOR can submit villages for review. ADMIN and VERIFIER can approve or reject them.

Regular users can only access approved villages.

For the population, history, and landmark modules, editing is allowed only while the village is in DRAFT or REJECTED status.

## 8. Database

The application uses PostgreSQL as its relational database.

A shared database named `qaryati_db` is hosted on Neon Cloud, allowing team members to work with the same project data.

Flyway is used to manage database schema changes and maintain consistent database versions.

Database credentials are configured using environment variables and are not included in the source code.

### Database Configuration

The following environment variables are required:

| Variable | Description |
|---|---|
| DB_URL | PostgreSQL JDBC connection URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| JWT_SECRET | Base64-encoded JWT signing secret |

### Entity Relationship Diagram

The ERD for population, sources, history, landmarks, and audit records is available in:

[Part 4 ERD](docs/erd-part4.md)

The complete project ERD will be added after final team integration.

### Seed Data

Initial demonstration data was added to the shared database using SQL.

The data includes Palestinian villages, historical information, population records, sources, landmarks, and nearby places.

Direct SQL insertion is used for preparing demonstration data and is not considered evidence of API testing or application-level audit logging.

## 9. Data Quality and Provenance

Population records are stored as historical records instead of one fixed population value.

Each population record includes a village, population value, reference year, source, and verification status.

The supported statuses are:

- UNVERIFIED
- VERIFIED
- DISPUTED

When different sources provide conflicting population values for the same year, the records are preserved instead of silently overwriting existing data.

A verifier can review and verify population records.

Historical information and landmarks may reference documented sources when available.

More details are available in:

[Population, Sources, History and Audit Documentation](docs/part4-population-sources-history.md)

## 10. Audit Logging

The application uses an audit log to record important changes.

Audit records include:

- Entity type.
- Entity ID.
- Action.
- User who performed the action.
- Date and time.
- Change details.

Audit logging is implemented for sources, population records, historical overviews, historical events, landmarks, and user role changes.

The audit entry is saved in the same transaction as the corresponding application change.

This allows the change and its audit entry to be committed or rolled back together.

Audit records can be accessed by ADMIN and VERIFIER users.

## 11. External API Integration

The project uses Nominatim, which provides geographical information based on OpenStreetMap data.

The integration supports geographical information used by the village platform.

The frontend also presents village locations using OpenStreetMap-based maps.

The external integration documentation covers caching, rate limiting, timeout configuration, retry strategy, error handling, graceful degradation, and automated tests. See [External API Integration](docs/external-api-integration.md).

## 12. Native SQL

The project uses a native PostgreSQL query to retrieve the latest population record for each village.

The query uses `DISTINCT ON (village_id)` to select records based on reference year and verification status.

This avoids retrieving all population records and processing them individually in application code.

## 13. Running the Project

### Prerequisites

- Java 21.
- Node.js and npm.
- PostgreSQL database access.
- Git.

### Step 1: Clone the Repository

```bash
git clone https://github.com/qaryati-project/Qaryati.git
cd Qaryati
```

### Step 2: Configure Environment Variables

For Windows PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/qaryati_db"
$env:DB_USERNAME = "your_database_username"
$env:DB_PASSWORD = "your_database_password"
$env:JWT_SECRET = "your_base64_encoded_secret"
```

Replace the example values with valid local or authorized shared database configuration.

Never commit actual database credentials or JWT secrets to GitHub.

### Step 3: Run the Backend

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL:

`http://localhost:8080`

### Step 4: Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Default frontend URL:

`http://localhost:5173`

### Step 5: Build the Frontend

```bash
npm run build
```

## 14. Docker and Deployment

The backend and PostgreSQL database are containerized using Docker and Docker Compose.

The Docker Compose configuration includes:

- Spring Boot backend exposed on port 8080.
- PostgreSQL 16 database container.
- Persistent database storage using a Docker volume.
- Database health checks and service startup dependencies.
- Environment variables for database credentials and JWT secrets.

Required Docker environment variables:

| Variable | Description |
|---|---|
| QARYATI_DOCKER_DB_PASSWORD | PostgreSQL container password |
| QARYATI_DOCKER_JWT_SECRET | Base64-encoded JWT signing secret |

After configuring these variables, run:

```bash
docker compose up --build -d
```

The Docker database is separate from the shared Neon database. The React frontend is started separately using npm.

For complete configuration, startup instructions, testing results, persistence, and troubleshooting, see the [Docker Deployment Guide](docs/deployment.md).

## 15. API Documentation

The project uses REST APIs under the `/api/v1` base path for its main application resources.

The API documentation is maintained using Apidog and OpenAPI.

### Authentication and Administration APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/register` | Register a new user |
| POST | `/api/v1/auth/login` | Authenticate and obtain a JWT |
| PUT | `/api/v1/admin/users/{userId}/role` | Change a user's role |

Authentication and administration OpenAPI specification:

[OpenAPI Documentation](docs/api/qaryati-auth-openapi.yaml)

The complete API documentation is being collected in the shared Qaryati API Documentation project on Apidog.

### Error Handling

| Status Code | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 400 | Invalid request or validation error |
| 401 | Authentication required or invalid credentials |
| 403 | Insufficient permissions |
| 404 | Resource not found |
| 409 | Data or workflow conflict |

Application-level errors handled by the global exception handlers use a JSON error field.

Example:

```json
{
  "error": "Invalid username or password"
}
```

Security-filter errors may use a different response format.

## 16. Testing

The project includes unit and integration tests using JUnit, Mockito, Spring Boot Test, and MockMvc.

Tests cover areas including:

- Authentication and registration.
- Invalid and expired JWT tokens.
- User role permissions.
- Village access control.
- Village workflow security.
- Population records.
- Source management.
- Historical information.
- Landmarks.
- Audit logging.

### Test Database

A separate local PostgreSQL database named `qaryati_village_test` is used for database testing.

Tests must not run against the shared Neon database.

Before running Maven tests, configure the datasource and Flyway connection to use the local test database, and use a separate test JWT secret.

### Previous Authentication and Frontend Integration Test Results

Test execution date: November 30, 2026.

| Metric | Result |
|---|---|
| Total Tests | 113 |
| Passed | 113 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build Status | SUCCESS |
| Execution Time | 31.828 seconds |

These results were obtained before the Docker and geography updates were integrated.

### Latest Documented Post-Merge Results

Following the integration of the Docker and geography updates in Pull Request #16, the team documented the following results:

| Metric | Result |
|---|---|
| Total Backend Tests | 125 |
| Passed | 125 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven Build | SUCCESS |
| Nearby Places HTTP Security Checks | 4/4 passed |

Detailed verification results are available in the [Architecture Documentation](docs/architecture.md) and [Deployment Guide](docs/deployment.md).

The complete test suite must be executed again after all remaining team features are integrated.

### Frontend Testing

The production frontend build completed successfully.

The following features were also tested manually:

- User registration.
- User login.
- Logout.
- Protected routes.
- Navigation after authentication.
- Connection to the shared Neon database.

## 17. Performance Testing


Performance was evaluated with k6 on a local database of 30,000 villages and 125,000
population records: a read-heavy scenario (village search, filter, details) and an
authenticated write scenario (population records). The read scenario exposed one bottleneck:
the pagination count query of the name search scanned the whole `villages` table. Trigram
indexes (migration `V17`) fixed it.

| Read scenario | Before | After |
|---|---|---|
| Average response time | 2.35 s | 365 ms |
| p95 latency | 5.67 s | 954 ms |
| Throughput | 3.78 req/s | 24.1 req/s |
| Error rate | 0% | 0% |

Full report, `EXPLAIN` plans, the write scenario and limitations:
[docs/performance-report.md](docs/performance-report.md). Scripts and raw results are in `perf/`.

## 18. Architecture Decision Records

The following Architecture Decision Records document important design decisions:

- [ADR-001: Population Records and Conflict Strategy](docs/adr/ADR-001-population-records-and-conflict-strategy.md)
- [ADR-002: Audit Log in the Same Transaction](docs/adr/ADR-002-audit-log-in-same-transaction.md)
- [ADR-003: History and Landmarks Model](docs/adr/ADR-003-history-and-landmarks-model.md)
- [ADR-004: Economic Activities and Public Facilities](docs/adr/ADR-004-economic-activities-and-public-facilities.md)
- [ADR-005: Village-scoped REST Resources](docs/adr/ADR-005-village-scoped-rest-resources.md)
- [ADR-007: Trigram Indexes for Village Search](docs/adr/ADR-007-village-search-trigram-indexes.md)
## 19. Security Considerations

- Passwords are hashed using BCrypt.
- Protected APIs require authentication.
- JWT tokens have a limited lifetime.
- Role permissions are enforced by the backend.
- Database credentials and JWT secrets are configured through environment variables.
- Local secret files are excluded from Git.
- Application data changes are protected by validation and workflow rules.
- Important supported operations are recorded in the audit log.
- Integration and performance tests must use isolated databases.

## 20. Git Workflow

The team uses GitHub for version control and collaboration.

Each team member works on separate branches according to their assigned responsibilities.

Changes are integrated into the main branch using pull requests.

This workflow helps the team review changes, preserve individual contributions, and reduce conflicts.

## 21. Data and Image Sources

Village information is collected from historical, geographical, and statistical references.

The project stores source references to support data provenance.

Image attribution and reuse permissions must be reviewed before the final release.

## 22. Conclusion

Qaryati provides a structured platform for documenting Palestinian villages and preserving their history and heritage.

The project applies software engineering concepts such as layered architecture, REST API design, authentication, authorization, database migrations, data provenance, audit logging, automated testing, and team collaboration.

The remaining team modules and final deployment and performance documentation will be integrated before the final submission.
