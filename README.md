# Ticket Booking Engine

![Work in Progress](https://img.shields.io/badge/Status-Work_in_Progress-amber?style=for-the-badge)

<br/>

<div align="left">
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/java/java-original.svg" height="40" alt="java logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/spring/spring-original.svg" height="40" alt="spring boot logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/hibernate/hibernate-original.svg" height="40" alt="hibernate logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/postgresql/postgresql-original.svg" height="40" alt="postgresql logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/redis/redis-original.svg" height="40" alt="redis logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/react/react-original.svg" height="40" alt="react logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/typescript/typescript-original.svg" height="40" alt="typescript logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/vitejs/vitejs-original.svg" height="40" alt="vite logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/tailwindcss/tailwindcss-original.svg" height="40" alt="tailwindcss logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/nginx/nginx-original.svg" height="40" alt="nginx logo" />&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/docker/docker-original.svg" height="40" alt="docker logo" />
</div>

<br/>

A full-stack ticket booking system built as a **Modular Monolith** in **Java & Spring Boot**, paired with a **React + TypeScript (Vite)** single-page application served by **Nginx** and orchestrated via **Docker Compose**.

The project was engineered to practice **Domain-Driven Design (DDD)**, **CQRS**, tactical design patterns, and concurrency control in high-contention booking workflows while maintaining strict code quality and test coverage. It also serves as the architectural foundation for a Master's thesis investigating **semantic event search using PostgreSQL `pgvector` (cosine similarity)** and comparative evaluation against recommendation engines.

## Architectural Overview

### Why a Modular Monolith?
Microservices were intentionally avoided at this stage to prevent premature distributed-system overhead—such as network latency, operational/deployment complexity, and distributed transaction management across a single-developer codebase. Instead, strict bounded contexts (`auth`, `user_management`, `events`, `booking_engine`, `core`) communicate exclusively through explicit facades, ports, and the **Transactional Outbox**, preserving low-latency in-process calls while keeping a clean extraction path if independent service scaling becomes necessary later.

### Modular Monolith & Bounded Contexts

The backend (`com.portfolio.ticketing`) is organized into cohesive modules with explicit public contracts:

* **`events` (DDD + CQRS):** Manages the event lifecycle (`DRAFT`, `PUBLISHED`, `CANCELLED`, `COMPLETED`), domain invariants, `@Version` optimistic locking, read-side `JdbcClient` projections (`EventJdbcQueryRepository`), and exposes `EventsFacade` to other modules.
* **`booking_engine` (DDD + CQRS):** Handles `Reservation` and `Seat` aggregates, seat locking/expiration/payment workflows, `JdbcClient` query projections, and exposes `EventBookingPort`.
* **`user_management` (Repository Pattern + Public API Boundary):** Separates public cross-module contracts (`api/port/UserFacade`, `api/dto`) from `internal` persistence, controllers, password management, and startup user seeding (`DemoUsersCommandLineRunner`).
* **`auth` (Stateless Access + Stateful Refresh):** Issues short-lived JWT access tokens and manages revocable refresh tokens stored in **Redis** and delivered via **`HttpOnly` cookies**.
* **`core` (Shared Kernel & Infrastructure):** Provides the **Transactional Outbox** (`OutboxService`, `OutboxRelay`), security filter chain (`SecurityConfig`, `CookieUtils`), and standardized domain error handling (`GlobalExceptionHandler`).

### Key Design Patterns & Engineering Decisions

* **CQRS Read/Write Separation:**
  * **Write Side (Commands):** Passes through rich **Domain Models** enforcing business invariants before persisting via JPA repositories/adapters.
  * **Read Side (Queries):** Bypasses ORM entity mapping overhead by querying flat DTO projections directly via Spring's **`JdbcClient`** (`EventJdbcQueryRepository`, `SeatJdbcQueryRepository`, `ReservationJdbcQueryRepository`).
* **Transactional Outbox Pattern:** Creating an event persists an `OutboxMessage` within the same ACID transaction. A scheduled `OutboxRelay` polls pending records and publishes `OutboxEventPublished`, which is consumed idempotently by `SeatGenerationOutboxHandler` to generate up to 100,000 numbered seats (`A1`, `A2`, ...).
* **Strategy & Dispatcher Pattern:** Event status transitions are routed dynamically through `EventStatusDispatcher` to dedicated handlers (`PublishEventHandler`, `CancelEventHandler`, `CompleteEventHandler`) based on the requested target state.
* **End-to-End Optimistic Locking (`@Version`):** Concurrent updates to shared event resources by multiple `EDITOR` users are detected via JPA `@Version` (`EventVersionConflictException`) and handled cleanly in the React UI.

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot, Spring Security, Spring Data JPA, Spring `JdbcClient`, Hibernate |
| **Frontend** | React, TypeScript, Vite, Zustand, React Hook Form, Zod, Axios, Tailwind CSS, Base UI / shadcn |
| **Database & Cache** | PostgreSQL (`pgvector/pgvector` image), Redis |
| **Infrastructure & Testing** | Docker, Docker Compose, Nginx (multi-stage build), JUnit 5, Spring Boot Test |

## Repository Structure

```text
distributed-ticket-system/
├── booking-engine/                     # Spring Boot Modular Monolith
│   ├── src/main/java/com/portfolio/ticketing/
│   │   ├── auth/                       # Login, token refresh, logout, Redis RefreshToken repository
│   │   ├── booking_engine/             # DDD + CQRS: Reservation & Seat aggregates, Outbox seat listener
│   │   ├── core/                       # Outbox engine, SecurityConfig, JWT/Cookie utils, exception handling
│   │   ├── events/                     # DDD + CQRS: Event aggregate, status strategy dispatcher, EventsFacade
│   │   └── user_management/            # Public UserFacade API + internal user service & demo seeder
│   ├── src/test/                       # Unit & persistence/web integration tests
│   └── Dockerfile
├── frontend/                           # Feature-based React + TypeScript SPA
│   ├── src/
│   │   ├── features/                   # auth, events, users (API clients, hooks, pages, Zod schemas)
│   │   ├── components/                 # Layouts, Navbar, reusable UI & state cards
│   │   └── lib/                        # Axios client, error normalization, notification service
│   ├── Dockerfile                      # Multi-stage Node build -> Nginx runtime
│   └── nginx.conf                      # SPA routing fallback configuration
├── docker-compose.yml                  # Multi-container orchestration (Postgres, Redis, Backend, Frontend)
└── .env.example                        # Root environment variable template
```

## Getting Started (Local Deployment)

### Prerequisites

* [Docker](https://docs.docker.com/get-docker/) & Docker Compose
* Git

### 1. Configure Environment Variables

Copy the template file to `.env` in the repository root:

```bash
cp .env.example .env
```

Example `.env` configuration:

```env
# PostgreSQL
DB_USER=ticket-user
DB_PASSWORD=ticket-password
DB_NAME=ticket-db

# Hibernate DDL strategy ('update' for initial schema creation, 'validate' afterwards)
JPA_DDL_AUTO=update

# Security & JWT (minimum 32 characters for HS256)
JWT_SECRET=local-secret-key-at-least-32-characters-long-for-hmac-sha

# CORS & Cookies (local HTTP defaults)
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
COOKIE_SECURE=false
COOKIE_SAME_SITE=Lax
# COOKIE_DOMAIN=

# Frontend (Docker build arg)
VITE_API_BASE_URL=http://localhost:8080/api

# Hibernate SQL Logging (WARN by default; override locally if needed)
LOG_HIBERNATE_SQL=WARN
LOG_HIBERNATE_BIND=WARN
```

> **Database Schema Initialization Note:** The backend defaults to `validate` when `JPA_DDL_AUTO` is unset. For the very first startup on an empty database volume, keep `JPA_DDL_AUTO=update` in `.env` so Hibernate creates the tables. Once initialized, switch it to `JPA_DDL_AUTO=validate` in `.env` and restart `booking-engine`.

### 2. Build & Start All Services

```bash
docker compose up --build -d
```

After the initial database schema is generated, update `JPA_DDL_AUTO=validate` in `.env` and recreate the backend container:

```bash
docker compose up -d booking-engine
```

### 3. Service Endpoints

* **Frontend (Nginx):** `http://localhost:3000`
* **Backend REST API:** `http://localhost:8080/api`

## Demo Accounts

When `app.seed.users.enabled` is enabled (default in local environments), `DemoUsersCommandLineRunner` inside `user_management` idempotently seeds two test accounts on startup:

| Role | Email | Password | Capabilities |
| :--- | :--- | :--- | :--- |
| **`CUSTOMER`** | `customer.demo@example.com` | `CustomerPass2026!` | Browse published events, inspect seat availability, manage profile & password |
| **`EDITOR`** | `editor.demo@example.com` | `EditorPass2026#` | Create/update events (with `@Version` conflict detection), transition event statuses, trigger outbox seat generation |

## Roadmap & Planned Enhancements

### Engineering & Product Backlog

* [ ] **Domain Factory Invariant Validation (`Reservation` & `Seat`):** Enforce complete domain-level validation inside `Reservation.create(...)` and `Seat.create(...)` (e.g., non-null value objects `UserId`, `EventId`, `SeatId`, `Instant`, and valid `seatNumber` formatting) so aggregates remain strictly self-validating regardless of the caller.
* [ ] **Sector-Based Seat Partitioning:** Introduce venue sectors/zones so seat queries and UI rendering load seats per sector rather than transferring entire large-venue seat maps in a single response.
- [ ] **Session Persistence & Automatic Token Refresh (`401` Retry):** Restore user authentication state on page reload via silent refresh (`/api/v1/auth/refresh` using the `HttpOnly` refresh cookie) and add an Axios response interceptor to transparently renew expired access tokens and replay failed requests.
* [ ] **Frontend Reservation Checkout & History Views:** Build the customer seat-selection, reservation payment/cancellation, and booking history pages on top of the existing `booking_engine` REST endpoints.

### Master's Thesis Research Track (`pgvector` & Recommendations)

* [ ] **Semantic Event Search (`pgvector`):** Generate dense vector embeddings from event titles, descriptions, and attributes, store them in PostgreSQL (`pgvector` container image already provisioned), and rank similar events using **cosine distance (`<=>`)**.
* [ ] **Recommendation Engine Evaluation:** Compare pure vector similarity search against collaborative/hybrid recommendation approaches across relevance metrics, query latency, and cold-start scenarios.
