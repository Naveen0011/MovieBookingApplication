# 🎬 Movie Ticket Booking Platform

A modular, domain-driven **online movie ticket booking** backend built with **Spring Boot 4**, **Spring Modulith**, and **Hexagonal (Onion) Architecture**.

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.5-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-Demo-blue)](#license)

---

## 📑 Table of Contents

| Section | Description |
|---------|-------------|
| [Architecture Overview](#-architecture-overview) | Hexagonal / Onion Architecture |
| [UML Diagrams](#-uml-diagrams) | Use Case, Class & Activity Diagrams |
| [Module Breakdown](#-module-breakdown) | Per-module structure & dependency graph |
| [Authorization & Security](#-authorization--security) | JWT, RBAC & authentication flow |
| [API Endpoints](#-api-endpoints) | Complete REST API reference |
| [End-to-End Walkthrough](#-end-to-end-booking-walkthrough) | Step-by-step curl guide |
| [Test Coverage](#-test-coverage) | Test pyramid & architecture rules |
| [Tech Stack](#-tech-stack) | All technologies used |
| [Getting Started](#-getting-started) | Run locally or with Docker |
| [Database](#-database) | H2 dev setup & Liquibase migrations |

---

## 🏗️ Architecture Overview

The project follows **Onion / Hexagonal Architecture** per module, enforced by **ArchUnit** tests at compile time.

```
┌─────────────────────────────────────────────────────────────────────┐
│                        Presentation Layer                           │
│   BookingController · ShowController · TheatreController · etc.     │
├─────────────────────────────────────────────────────────────────────┤
│                       Application Layer                             │
│   BookingService · ShowService · TheatreService · MovieService      │
│   DTOs: CreateBookingRequest, BookingDto, ShowSearchResult, etc.    │
├─────────────────────────────────────────────────────────────────────┤
│                         Domain Layer                                │
│   Booking · Show · Theatre · Seat · Movie · Customer                │
│   BookingRepository · ShowRepository (interfaces / ports)           │
├─────────────────────────────────────────────────────────────────────┤
│                      Infrastructure Layer                           │
│   JPA Entities · Repository Impls · Liquibase · Security Config     │
└─────────────────────────────────────────────────────────────────────┘
```

### Cross-Cutting Concerns

```
┌───────────────────────────────────────┐
│           Security Module             │
│  JWT Authentication Filter            │
│  Role-based Authorization             │
│  BCrypt Password Encoding             │
│  Auth Controller (login/register)     │
└───────────────────────────────────────┘
```

---

## 📊 UML Diagrams

> All diagrams are auto-generated from PlantUML source in [`docs/DIAGRAMS.md`](docs/DIAGRAMS.md).

### 1️⃣ Use Case Diagram

Shows all actors (Customer, Admin, Payment Gateway) and their interactions with the system.

![Use Case Diagram](docs/images/UseCase_MovieTicketBooking.png)

<details>
<summary>📝 <strong>What this diagram shows</strong></summary>

- **Customer** can browse movies, search shows, book/cancel tickets, and manage bookings
- **Admin** manages theatres, movies, shows, and seats
- **Payment Gateway** processes CARD and UPI payments
- Booking includes automatic discount calculation (afternoon 20% / 3rd ticket 50%)
</details>

---

### 2️⃣ Class Diagram

Complete domain model with entities, enums, repository ports, application services, and infrastructure adapters.

![Class Diagram](docs/images/Class_MovieTicketBooking.png)

<details>
<summary>📝 <strong>Key design decisions</strong></summary>

- **Repository interfaces** live in the domain layer (ports) — implementations are in infrastructure
- **Factory Pattern** (`PaymentGatewayFactory`) selects CARD or UPI payment adapter at runtime
- **Value Objects**: `ShowTime`, `BookingStatus`, `SeatType`, `PaymentType` are enums
- **Aggregate boundaries**: `Show` owns `ShowSeat`; `Theatre` owns `Seat`
</details>

---

### 3️⃣ Activity Diagram — Book Tickets

Step-by-step flow from seat selection to payment processing, including pessimistic locking and discount calculation.

![Book Tickets Activity Diagram](docs/images/Activity_BookTickets.png)

<details>
<summary>📝 <strong>Flow highlights</strong></summary>

1. **Pessimistic Lock** — `SELECT FOR UPDATE` prevents double-booking
2. **Discount Engine** — evaluates afternoon (20%) and loyalty (50%) discounts; highest wins
3. **Payment Factory** — routes to `CardPaymentGateway` or `UpiPaymentGateway`
4. **Failure handling** — payment failure sets status to `PAYMENT_FAILED` without releasing seats
</details>

---

### 4️⃣ Activity Diagram — Cancel Booking

Cancellation flow with seat release logic.

![Cancel Booking Activity Diagram](docs/images/Activity_CancelBooking.png)

<details>
<summary>📝 <strong>Flow highlights</strong></summary>

1. Validates booking exists and isn't already cancelled
2. Sets booking status to `CANCELLED`
3. Iterates through all linked `ShowSeat` records and releases them back to `AVAILABLE`
</details>

---

## 📦 Module Breakdown

Each business module follows the same **four-layer structure**:

```
module/
├── presentation/      # REST controllers (inbound adapter)
├── application/       # Service orchestration + DTOs
│   └── dto/           # Request/response records
├── domain/            # Entities, value objects, repository ports
└── infrastructure/
    └── persistence/   # JPA entities, Spring Data repos (outbound adapter)
```

### 🎟️ Booking Module

> Handles ticket reservations, cancellations, and bulk operations.

| Layer | Key Classes |
|-------|-------------|
| Presentation | `BookingController` |
| Application | `BookingService`, `PricingService` |
| Domain | `Booking`, `BookingStatus`, `BookingRepository`, `DiscountStrategy` |
| Infrastructure | `BookingJpaEntity`, `BookingRepositoryImpl` |

### 🎬 Show Module

> Manages movie screenings — scheduling, seat availability, and browse/search.

| Layer | Key Classes |
|-------|-------------|
| Presentation | `ShowController` |
| Application | `ShowService` |
| Domain | `Show`, `ShowSeat`, `ShowTime`, `ShowRepository` |
| Infrastructure | `ShowJpaEntity`, `ShowSeatJpaEntity`, `ShowRepositoryImpl` |

### 🏛️ Theatre Module

> Theatre and seat management for B2B theatre partners.

| Layer | Key Classes |
|-------|-------------|
| Presentation | `TheatreController` |
| Application | `TheatreService`, `SeatService` |
| Domain | `Theatre`, `Seat`, `SeatType`, `TheatreRepository`, `SeatRepository` |
| Infrastructure | `TheatreJpaEntity`, `SeatJpaEntity`, `TheatreRepositoryImpl` |

### 🎥 Movie Module

> Movie catalog management (CRUD).

| Layer | Key Classes |
|-------|-------------|
| Presentation | `MovieController` |
| Application | `MovieService` |
| Domain | `Movie`, `MovieRepository` |
| Infrastructure | `MovieJpaEntity`, `MovieRepositoryImpl` |

### 👤 Customer Module

> Customer profile management (admin only).

| Layer | Key Classes |
|-------|-------------|
| Presentation | `CustomerController` |
| Application | `CustomerService` |
| Domain | `Customer`, `CustomerRepository` |
| Infrastructure | `CustomerJpaEntity`, `CustomerRepositoryImpl` |

### 🔐 Security Module

> Authentication, authorization, and JWT token management.

| Layer | Key Classes |
|-------|-------------|
| Presentation | `AuthController` (register, login, `/me`) |
| Application | `AuthService`, `JwtTokenProvider`, `AppUserDetailsService` |
| Domain | `User`, `Role`, `UserRepository` |
| Infrastructure | `SecurityConfig`, `JwtAuthenticationFilter`, `UserJpaEntity` |

### Module Dependency Graph

```
  ┌──────────┐     ┌──────────┐     ┌───────────┐
  │ Booking  │────▶│   Show   │────▶│  Theatre  │
  └──────────┘     └──────────┘     └───────────┘
                        │
                        ▼
                   ┌──────────┐
                   │  Movie   │
                   └──────────┘

  ┌──────────┐                      ┌───────────┐
  │ Customer │   (independent)      │ Security  │  ← used by all modules
  └──────────┘                      └───────────┘
```

> **Rule:** Domain layers never depend on other modules. Cross-module calls happen only at the application/service layer, enforced by ArchUnit.

---

## 🔐 Authorization & Security

### Authentication Flow

```
Client                        Server
  │                              │
  │  POST /api/auth/register     │   ← Create account (public)
  │  POST /api/auth/login        │   ← Get JWT token  (public)
  │─────────────────────────────▶│
  │  { "token": "eyJhbG..." }   │
  │◀─────────────────────────────│
  │                              │
  │  GET /api/shows/browse       │
  │  Authorization: Bearer eyJ.. │   ← All subsequent requests
  │─────────────────────────────▶│
  │         200 OK               │
  │◀─────────────────────────────│
```

### JWT Details

| Property          | Value                          |
|-------------------|--------------------------------|
| Algorithm         | HMAC-SHA256                    |
| Token location    | `Authorization: Bearer <token>`|
| Default expiry    | 24 hours                       |
| Password encoding | BCrypt                         |

### Role-Based Access Control

| Endpoint               | Method        | 👤 USER | 🛡️ ADMIN |
|------------------------|---------------|:-------:|:---------:|
| `/api/auth/**`         | POST          | ✅      | ✅        |
| `/api/shows/**`        | GET           | ✅      | ✅        |
| `/api/shows/**`        | POST/PATCH    | ❌      | ✅        |
| `/api/theatres/**`     | GET           | ✅      | ✅        |
| `/api/theatres/**`     | POST/DELETE   | ❌      | ✅        |
| `/api/movies/**`       | GET           | ✅      | ✅        |
| `/api/movies/**`       | POST/DELETE   | ❌      | ✅        |
| `/api/bookings/**`     | ALL           | ✅      | ✅        |
| `/api/customers/**`    | ALL           | ❌      | ✅        |
| `/swagger-ui/**`       | GET           | ✅      | ✅        |
| `/actuator/**`         | GET           | ✅      | ✅        |

---

## 🌐 API Endpoints

### Auth

| Method | Path                  | Description            | Auth |
|--------|-----------------------|------------------------|------|
| POST   | `/api/auth/register`  | Register new user      | 🔓   |
| POST   | `/api/auth/login`     | Login, receive JWT     | 🔓   |
| GET    | `/api/auth/me`        | Current user info      | 🔒   |

### Movies

| Method | Path              | Description         | Auth |
|--------|-------------------|---------------------|------|
| GET    | `/api/movies`     | List all movies     | 🔒   |
| GET    | `/api/movies/{id}`| Get movie by ID     | 🔒   |
| POST   | `/api/movies`     | Create movie        | 🛡️   |
| DELETE | `/api/movies/{id}`| Delete movie        | 🛡️   |

### Theatres

| Method | Path                          | Description              | Auth |
|--------|-------------------------------|--------------------------|------|
| GET    | `/api/theatres`               | List all theatres        | 🔒   |
| GET    | `/api/theatres/{id}`          | Get theatre by ID        | 🔒   |
| POST   | `/api/theatres`               | Create theatre           | 🛡️   |
| POST   | `/api/theatres/{id}/seats`    | Create seats             | 🛡️   |

### Shows

| Method | Path                              | Description                  | Auth |
|--------|-----------------------------------|------------------------------|------|
| GET    | `/api/shows/{id}`                 | Get show details             | 🔒   |
| GET    | `/api/shows/browse`               | Browse shows (movie/city/date)| 🔒  |
| GET    | `/api/shows/{id}/seats/available` | Get available seats          | 🔒   |
| POST   | `/api/shows`                      | Create show                  | 🛡️   |

### Bookings

| Method | Path                                  | Description            | Auth |
|--------|---------------------------------------|------------------------|------|
| GET    | `/api/bookings`                       | List all bookings      | 🔒   |
| GET    | `/api/bookings/{id}`                  | Get booking by ID      | 🔒   |
| GET    | `/api/bookings/customer/{customerId}` | Bookings by customer   | 🔒   |
| POST   | `/api/bookings`                       | Create booking         | 🔒   |
| POST   | `/api/bookings/bulk`                  | Bulk create bookings   | 🔒   |
| PATCH  | `/api/bookings/{id}/cancel`           | Cancel booking         | 🔒   |
| POST   | `/api/bookings/bulk-cancel`           | Bulk cancel bookings   | 🔒   |

> 🔓 = Public &nbsp; 🔒 = Authenticated &nbsp; 🛡️ = Admin only

### Swagger UI

Interactive API docs available at: **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

---

## 🚀 End-to-End Booking Walkthrough

A complete step-by-step flow from user registration to booking confirmation using `curl`.

### Step 1 — Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "email": "alice@example.com",
    "password": "password123",
    "role": "USER"
  }'
```

**Response:**
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

> 💡 Save the token — you'll use it in every subsequent request.

### Step 2 — Login (if already registered)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "password123"
  }'
```

```bash
# Set a variable for convenience:
TOKEN="eyJhbGciOiJIUzI1NiJ9..."
```

### Step 3 — Browse Movies

```bash
curl http://localhost:8080/api/movies \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  { "id": 1, "title": "Inception", "genre": "Sci-Fi", "language": "English", "ticketPrice": 12.99 },
  { "id": 2, "title": "The Dark Knight", "genre": "Action", "language": "English", "ticketPrice": 14.99 }
]
```

### Step 4 — Browse Shows for a Movie

Find theatres running Inception in Mumbai:

```bash
curl "http://localhost:8080/api/shows/browse?movieId=1&city=Mumbai&date=2026-04-20" \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  {
    "showId": 1, "movieTitle": "Inception", "theatreName": "PVR Mumbai",
    "showTime": "MORNING", "availableSeats": 15, "originalPrice": 300.00
  },
  {
    "showId": 2, "movieTitle": "Inception", "theatreName": "PVR Mumbai",
    "showTime": "AFTERNOON", "availableSeats": 15,
    "originalPrice": 300.00, "discountedPrice": 240.00,
    "discountLabel": "20% Afternoon Discount"
  }
]
```

> 💰 The Afternoon show has a **20% discount** — let's pick **showId = 2**.

### Step 5 — Check Available Seats

```bash
curl http://localhost:8080/api/shows/2/seats/available \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  { "showSeatId": 16, "seatId": 1, "rowLabel": "A", "seatNumber": 1, "seatType": "REGULAR", "status": "AVAILABLE" },
  { "showSeatId": 17, "seatId": 2, "rowLabel": "A", "seatNumber": 2, "seatType": "REGULAR", "status": "AVAILABLE" },
  { "showSeatId": 21, "seatId": 6, "rowLabel": "B", "seatNumber": 1, "seatType": "PREMIUM", "status": "AVAILABLE" }
]
```

### Step 6 — Book the Tickets 🎟️

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "showId": 2,
    "customerId": 1,
    "seatIds": [1, 2, 3]
  }'
```

**Response:**
```json
{
  "id": 1, "showId": 2, "customerId": 1,
  "numberOfSeats": 3, "seatIds": [1, 2, 3],
  "pricePerSeat": 300.00, "discountAmount": 180.00,
  "totalPrice": 720.00, "status": "CONFIRMED"
}
```

> ✅ **Booking confirmed!** 3 seats booked with 20% afternoon discount applied.

### Step 7 — View Your Booking

```bash
curl http://localhost:8080/api/bookings/1 \
  -H "Authorization: Bearer $TOKEN"
```

### Step 8 — Cancel a Booking (if needed)

```bash
curl -X PATCH http://localhost:8080/api/bookings/1/cancel \
  -H "Authorization: Bearer $TOKEN"
```

**Response:** `{ "id": 1, "status": "CANCELLED" }` — Seats released back to `AVAILABLE`.

### 📋 Visual Flow Summary

```
 1. Register/Login ──▶ Get JWT Token
         │
         ▼
 2. Browse Movies ──▶ Pick a movie (movieId)
         │
         ▼
 3. Browse Shows  ──▶ Pick theatre, date, time (showId)
         │             See discounts (afternoon 20%)
         ▼
 4. View Seats    ──▶ Pick available seats (seatIds)
         │
         ▼
 5. Book Tickets  ──▶ POST /api/bookings
         │             Pessimistic lock prevents double-booking
         │             Discount auto-applied
         ▼
 6. CONFIRMED ✅   ──▶ Seats marked BOOKED
                       Booking ID returned

 Optional: Cancel ──▶ PATCH /api/bookings/{id}/cancel
                       Seats released back to AVAILABLE
```

### 💰 Discount Rules

| Rule | Discount | Condition |
|------|----------|-----------|
| Afternoon show | **20% off** | Show time = `AFTERNOON` |
| 3rd booking | **50% off** | Customer already has 2 confirmed bookings |

> ⚡ The **higher discount wins** — they don't stack.

---

## 🧪 Test Coverage

### Test Pyramid

```
        ╱  ╲          Controller Tests (@WebMvcTest)
       ╱ MVC ╲         └─ Mock security, HTTP contract
      ╱───────╲
     ╱ Service  ╲      Unit Tests (@MockitoBean)
    ╱─────────────╲     └─ Business logic in isolation
   ╱  Integration   ╲  Integration Tests (@SpringBootTest / @DataJpaTest)
  ╱───────────────────╲  └─ Full context, H2 database
 ╱    Architecture      ╲ ArchUnit Tests
╱─────────────────────────╲ └─ Module isolation, onion layers
```

### Test Classes by Module

| Module | Test Class | Type | Description |
|--------|-----------|------|-------------|
| **Booking** | `BookingControllerTest` | `@WebMvcTest` | REST endpoints, HTTP status codes |
| | `BookingServiceTest` | Unit (Mockito) | Booking creation, cancellation logic |
| | `BookingApplicationIntegrationTest` | `@SpringBootTest` | End-to-end: Theatre → Seats → Show → Book |
| | `BookingRepositoryIntegrationTest` | `@DataJpaTest` | JPA persistence with H2 |
| | `BookingArchitectureTest` | ArchUnit | Onion architecture, module isolation |
| **Show** | `ShowControllerTest` | `@WebMvcTest` | Show browsing, seat availability endpoints |
| | `ShowServiceTest` | Unit (Mockito) | Show creation, search, seat management |
| | `ShowApplicationIntegrationTest` | `@SpringBootTest` | Multi-module show workflows |
| | `ShowRepositoryIntegrationTest` | `@DataJpaTest` | Show JPA queries with FK constraints |
| | `ShowArchitectureTest` | ArchUnit | DTO isolation, no booking dependency |
| **Theatre** | `TheatreServiceTest` | Unit (Mockito) | Theatre CRUD, seat creation logic |
| | `TheatreApplicationIntegrationTest` | `@SpringBootTest` | Theatre + seat hierarchy |
| | `TheatreRepositoryIntegrationTest` | `@DataJpaTest` | Theatre/seat JPA persistence |
| | `TheatreArchitectureTest` | ArchUnit | Module isolation, repository placement |

### Architecture Rules Enforced

| Rule | Enforced By |
|------|-------------|
| DTOs isolated within module | `testDtoIsolation()` |
| Domain has no cross-module deps | `testNoCrossDependency()` |
| Onion layer compliance | `testLayeredArchitecture()` |
| Repos only in domain package | `testRepositoryLocation()` |

---

## 🛠️ Tech Stack

| Category | Technology |
|----------|-----------|
| **Framework** | Spring Boot 4.0.5 |
| **Language** | Java 21 |
| **Modularity** | Spring Modulith 2.0 |
| **Security** | Spring Security + JWT (jjwt 0.12.6) |
| **Persistence** | Spring Data JPA + Hibernate |
| **Database** | H2 (in-memory, dev/test) — swap for Postgres |
| **Migrations** | Liquibase |
| **API Docs** | SpringDoc OpenAPI 3 (Swagger UI) |
| **Monitoring** | Spring Boot Actuator |
| **Architecture Tests** | ArchUnit 1.3 |
| **Build** | Maven Wrapper |
| **Containerization** | Docker (multi-stage build) |

---

## 🚀 Getting Started

### Prerequisites

- **Java 21+** (Eclipse Temurin recommended)
- **Maven 3.9+** (or use the included `mvnw` wrapper)

### Run Locally

```bash
# Clone
git clone <repo-url> && cd demo

# Build & run
./mvnw spring-boot:run

# Or build JAR
./mvnw clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

The app starts at **http://localhost:8080** with the `dev` profile by default.

### Run Tests

```bash
# All tests
./mvnw test

# Specific module tests
./mvnw test -Dtest="BookingServiceTest"
./mvnw test -Dtest="*ArchitectureTest"
```

---

## 🐳 Docker

### Dockerfile

The project includes a **multi-stage Dockerfile** for optimized production images:

| Stage | Base Image | Purpose |
|-------|-----------|---------|
| `builder` | `eclipse-temurin:21-jdk` | Compile source, build fat JAR |
| `runtime` | `eclipse-temurin:21-jre` | Minimal runtime (~200 MB image) |

**Features:**
- 🔒 Non-root user (`appuser`) for container security
- ⚡ JVM tuned for containers (`-XX:+UseContainerSupport`, `MaxRAMPercentage=75%`)
- 💚 Built-in health check via `/api/health`
- 📦 `.dockerignore` to exclude IDE files, `.git`, and `target/`

### Build & Run

```bash
# Build image
docker build -t movie-booking:latest .

# Run container
docker run -d \
  --name movie-booking \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  -e JWT_SECRET=your-production-secret-key-at-least-32-chars \
  movie-booking:latest

# Check health
curl http://localhost:8080/api/health

# View logs
docker logs -f movie-booking
```

### Docker Compose (optional)

```yaml
version: "3.9"
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: dev
      JWT_SECRET: your-production-secret-key-at-least-32-chars
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/api/health"]
      interval: 30s
      timeout: 5s
      retries: 3
```

---

## 🗄️ Database

### Dev / Test (default)

Uses **H2 in-memory** database — no setup required.

| Property | Value |
|----------|-------|
| H2 Console | [http://localhost:8080/h2-console](http://localhost:8080/h2-console) |
| JDBC URL | `jdbc:h2:mem:testdb` |
| Username | `sa` |
| Password | `password` |

### Schema Management

Database schema is managed by **Liquibase** changelogs at `src/main/resources/db/changelog/`.

| Profile | Strategy |
|---------|----------|
| **Production** | `spring.jpa.hibernate.ddl-auto=none` (Liquibase manages schema) |
| **Test** | `spring.liquibase.enabled=false` + `ddl-auto=create-drop` |

---

## 📄 License

This project is for demonstration and learning purposes.

