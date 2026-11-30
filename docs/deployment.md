# Qaryati - Docker Deployment Guide

## 1. Overview

Qaryati uses Docker and Docker Compose to provide a
consistent and reproducible local deployment environment.

The backend and database run in separate containers,
allowing developers to start the application without
installing Java, Maven, or PostgreSQL directly on their
host machines.

## 2. Technology Stack

| Component | Technology |
|---|---|
| Backend | Spring Boot 4.0.8 |
| Java | Java 21 |
| Build Tool | Maven 3.9 |
| Database | PostgreSQL 16 |
| Database Migration | Flyway |
| Authentication | JWT |
| Containerization | Docker |
| Container Orchestration | Docker Compose |

## 3. Prerequisites

- Docker Desktop or Docker Engine with Docker Compose
- Git
- Internet connection for the initial image and dependency downloads
- Available host port 8080

Verify the installation:

```powershell
docker --version
docker compose version
```

## 4. Docker Configuration

### Dockerfile

The backend uses a multi-stage Docker build:

- Build stage: Maven and Java 21 compile and package the application.
- Runtime stage: Eclipse Temurin Java 21 JRE runs the generated JAR.
- The application runs as a non-root user.
- The backend listens on port 8080.

Automated tests are skipped during image packaging and
must be executed separately.

### Docker Compose

Docker Compose manages two services:

| Service | Responsibility |
|---|---|
| backend | Runs the Spring Boot application |
| db | Runs the PostgreSQL database |

The database health check uses pg_isready.
The backend starts after the database becomes healthy.

Both services communicate through the Docker network.

### Docker Ignore

The .dockerignore file excludes unnecessary files,
local environment files, Git metadata, frontend files,
and local build artifacts from the Docker build context.

## 5. Deployment Architecture

```mermaid
flowchart TD
    Client[API Client]
    Backend[Spring Boot Backend - Port 8080]
    DB[(PostgreSQL 16 - Port 5432)]
    Volume[(Persistent Docker Volume)]

    Client -->|HTTP / JWT| Backend
    Backend -->|JDBC| DB
    DB --- Volume
```

PostgreSQL is accessible internally through the Docker
network and is not published directly to the host.

The backend is accessible locally at:

http://localhost:8080

## 6. Environment Variables

Create a local file named .env.docker in the project root.

The following variables are required:

| Variable | Purpose |
|---|---|
| QARYATI_DOCKER_DB_PASSWORD | PostgreSQL password |
| QARYATI_DOCKER_JWT_SECRET | JWT signing secret |

On Windows PowerShell, generate the file using:

```powershell
if (Test-Path .env.docker) {
    Write-Host "Environment file already exists"
} else {
    $dbPassword = [guid]::NewGuid().ToString("N")
    $bytes = New-Object byte[] 64
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $rng.Dispose()
    $jwtSecret = [Convert]::ToBase64String($bytes)

    @(
        "QARYATI_DOCKER_DB_PASSWORD=$dbPassword"
        "QARYATI_DOCKER_JWT_SECRET=$jwtSecret"
    ) | Set-Content .env.docker -Encoding ascii
}
```

The environment file is excluded from Git and must
never be committed to the repository.

Keep the database password consistent when reusing
an existing PostgreSQL volume.

## 7. Build and Run

Run the following commands from the project root.

Validate the Docker Compose configuration:

```powershell
docker compose --env-file .env.docker config --quiet
```

Build and start the application:

```powershell
docker compose --env-file .env.docker up --build -d
```

Check the container status:

```powershell
docker compose --env-file .env.docker ps
```

Inspect the backend logs:

```powershell
docker compose --env-file .env.docker logs --tail=100 backend
```

The backend should start successfully, and the
PostgreSQL container should report a healthy status.

## 8. Database Configuration

The backend connects to the local PostgreSQL service
using the following JDBC URL:

jdbc:postgresql://db:5432/qaryati_db

Flyway automatically validates and applies database
migrations during application startup.

This deployment uses a separate local database and
does not modify the shared Neon PostgreSQL database.

Existing data from Neon is not automatically imported.

## 9. Data Persistence

PostgreSQL data is stored in a named Docker volume:

postgres_data

Stop and remove the containers:

```powershell
docker compose --env-file .env.docker down
```

Start the containers again:

```powershell
docker compose --env-file .env.docker up -d
```

The named volume preserves database records across
container removal and recreation.

WARNING: Using docker compose down -v removes the
database volume and its stored data.

## 10. Deployment Testing Results

Test date: November 30, 2026

The following manual deployment tests were performed
successfully on Windows using Docker Desktop.

| Test | Expected Result | Status |
|---|---|---|
| Compose configuration | Valid configuration | PASS |
| Docker image build | Successful build | PASS |
| Backend startup | Application running | PASS |
| PostgreSQL health check | Healthy | PASS |
| Database connection | Successful connection | PASS |
| Flyway migrations | All 13 migrations applied | PASS |
| User registration | Test user created | PASS |
| User login | JWT token returned | PASS |
| Unauthenticated API request | HTTP 401 | PASS |
| Authenticated village request | HTTP 200 | PASS |
| Container recreation | Services restarted | PASS |
| Data persistence | Existing user can log in again | PASS |

### API Verification

The following endpoints were used:

| Method | Endpoint | Result |
|---|---|---|
| POST | /api/v1/auth/register | User registered |
| POST | /api/v1/auth/login | JWT token received |
| GET | /api/v1/villages | HTTP 401 without JWT |
| GET | /api/v1/villages | HTTP 200 with JWT |

The authenticated village request returned an empty
paginated response because the local database did not
contain village records visible to the test user.

### Persistence Verification

A test user was registered in the local database.

The containers were removed using Docker Compose down
and recreated using Docker Compose up.

The same user successfully logged in again without
registering a second time, confirming data persistence.

## 11. Troubleshooting

### Docker is not running

Start Docker Desktop and wait until the Docker engine
is running.

### Port 8080 is already in use

Check whether another application is using port 8080
before starting the backend.

### Missing environment variables

Ensure that .env.docker exists and contains both
required variables.

### Backend startup failure

Inspect the backend logs:

```powershell
docker compose --env-file .env.docker logs --tail=100 backend
```

### Database connection failure

Check the database container status and verify that
the configured credentials match the existing database.

### HTTP 401 Unauthorized

Protected endpoints require a valid JWT token.
Register or log in before accessing protected APIs.

## 12. Deployment Scope and Limitations

The current Docker configuration provides a verified
local backend and PostgreSQL deployment environment.

The frontend is not included in the Docker Compose
configuration.

The backend port is published on host interfaces.
Production deployment would require additional security
configuration, HTTPS, monitoring, backup policies,
and production-grade secret management.

The results documented above represent manual deployment
and smoke tests, not a complete automated test suite.


## Final Regression and HTTP Verification

**Date:** November 30, 2026

### Automated Regression Testing

The complete backend test suite was executed using Maven,
Java 21, and a separate Docker PostgreSQL 16 test database.

| Metric | Result |
|---|---|
| Total tests | 124 |
| Passed | 124 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Execution time | 26.530 seconds |
| Build result | BUILD SUCCESS |

### Final HTTP Security Verification

The backend Docker image was rebuilt after the Nearby Places
authorization fix. Temporary APPROVED and DRAFT villages
were inserted into the local Docker database.

| Scenario | Expected | Actual | Result |
|---|---|---|---|
| USER reads nearby places of an approved village | 200 | 200 | PASS |
| USER reads nearby places of a draft village | 404 | 404 | PASS |
| USER attempts to create a nearby place | 403 | 403 | PASS |
| Request without JWT | 401 | 401 | PASS |

All four HTTP verification scenarios passed.

### Deployment Rebuild Verification

- Backend image rebuilt successfully.
- PostgreSQL container remained healthy.
- All 13 Flyway migrations were validated.
- Database schema remained at version 13.
- Tomcat started successfully on port 8080.
- Application startup time: 6.267 seconds.

### Test Data Cleanup

Both temporary test villages were deleted successfully.
Associated nearby places were removed through ON DELETE CASCADE.

Post-cleanup verification confirmed:

- Remaining test villages: 0.
- Remaining associated nearby places: 0.

All database operations for these verification scenarios
were performed against local Docker PostgreSQL databases,
not the shared Neon database.

These results apply to the tested branch snapshot.
They do not include k6 performance testing or changes
from other branches that have not yet been integrated.

## Post-Merge Deployment Verification

Date: November 30, 2026.

The deployment branch was integrated with main (cae539b),
including the versioned authentication API and frontend updates.

| Verification | Result |
|---|---|
| Full automated test suite | 125/125 passed |
| Failures | 0 |
| Errors | 0 |
| Skipped tests | 0 |
| Maven build | BUILD SUCCESS |
| Test execution time | 27.074 seconds |
| Docker image build | Successful |
| Docker build time | 92.2 seconds |
| PostgreSQL connection | Successful |
| Flyway migrations validated | 13/13 |
| Database schema version | 13 |
| Backend startup time | 6.155 seconds |
| POST /api/v1/auth/register | HTTP 201 |
| POST /api/v1/auth/login | JWT received |
| Authenticated GET /api/v1/villages | HTTP 200 |
| Nearby places for approved village | HTTP 200 |
| Nearby places for draft village as USER | HTTP 404 |
| Nearby place creation as USER | HTTP 403 |
| Nearby places without JWT | HTTP 401 |

All four nearby-place HTTP security checks passed.

Temporary test villages, nearby places, and the newly created
test user were removed successfully. The isolated test database
container and test network were also removed.

The main Docker deployment remains operational.

These post-merge results supersede the earlier regression
results of 124 automated tests. Verification was performed
locally and does not represent production deployment or
project-wide performance testing.
