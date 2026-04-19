# 🎬 Movie Ticket Booking Platform

A modular, domain-driven **online movie ticket booking** backend built with **Spring Boot 4**, **Spring Modulith**, and **Hexagonal (Onion) Architecture**.

---

## Table of Contents

- [Architecture Overview](#architecture-overview)
- [Module Breakdown](#module-breakdown)
- [Authorization & Security](#authorization--security)
- [API Endpoints](#api-endpoints)
- [Test Coverage](#test-coverage)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Docker](#docker)
- [Database](#database)

---

## Architecture Overview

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

## Module Breakdown

Each business module follows the same four-layer structure:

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

Handles ticket reservations, cancellations, and bulk operations.

```
booking/
├── presentation/          BookingController
├── application/           BookingService
│   └── dto/               CreateBookingRequest, BookingDto
├── domain/                Booking, BookingStatus, BookingRepository
└── infrastructure/
    └── persistence/       BookingJpaEntity, BookingRepositoryImpl
```

### 🎬 Show Module

Manages movie screenings — scheduling, seat availability, and browse/search.

```
show/
├── presentation/          ShowController
├── application/           ShowService
│   └── dto/               CreateShowRequest, ShowDto, ShowSearchResult
├── domain/                Show, ShowSeat, ShowTime, ShowRepository
└── infrastructure/
    └── persistence/       ShowJpaEntity, ShowSeatJpaEntity, ShowRepositoryImpl
```

### 🏛️ Theatre Module

Theatre and seat management for B2B theatre partners.

```
theatre/
├── presentation/          TheatreController
├── application/           TheatreService, SeatService
│   └── dto/               CreateTheatreRequest, TheatreDto, CreateSeatsRequest, SeatDto
├── domain/                Theatre, Seat, SeatType, TheatreRepository, SeatRepository
└── infrastructure/
    └── persistence/       TheatreJpaEntity, SeatJpaEntity, TheatreRepositoryImpl
```

### 🎥 Movie Module

Movie catalog management (CRUD).

```
movie/
├── presentation/          MovieController
├── application/           MovieService
│   └── dto/               CreateMovieRequest, MovieDto
├── domain/                Movie, MovieRepository
└── infrastructure/
    └── persistence/       MovieJpaEntity, MovieRepositoryImpl
```

### 👤 Customer Module

Customer profile management (admin only).

```
customer/
├── presentation/          CustomerController
├── application/           CustomerService
│   └── dto/               CreateCustomerRequest, CustomerDto
├── domain/                Customer, CustomerRepository
└── infrastructure/
    └── persistence/       CustomerJpaEntity, CustomerRepositoryImpl
```

### 🔐 Security Module

Authentication, authorization, and JWT token management.

```
security/
├── presentation/          AuthController (register, login, /me)
├── application/           AuthService, JwtTokenProvider, AppUserDetailsService
│   └── dto/               LoginRequest, RegisterRequest, AuthResponse
├── domain/                User, Role, UserRepository
└── infrastructure/
    ├── config/            SecurityConfig, LiquibaseConfig, GlobalExceptionHandler
    ├── filter/            JwtAuthenticationFilter
    └── persistence/       UserJpaEntity, UserRepositoryImpl
```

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

## Authorization & Security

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

| Endpoint               | Method        | USER | ADMIN |
|------------------------|---------------|:----:|:-----:|
| `/api/auth/**`         | POST          | ✅   | ✅    |
| `/api/shows/**`        | GET           | ✅   | ✅    |
| `/api/shows/**`        | POST/PATCH    | ❌   | ✅    |
| `/api/theatres/**`     | GET           | ✅   | ✅    |
| `/api/theatres/**`     | POST/DELETE   | ❌   | ✅    |
| `/api/movies/**`       | GET           | ✅   | ✅    |
| `/api/movies/**`       | POST/DELETE   | ❌   | ✅    |
| `/api/bookings/**`     | ALL           | ✅   | ✅    |
| `/api/customers/**`    | ALL           | ❌   | ✅    |
| `/swagger-ui/**`       | GET           | ✅   | ✅    |
| `/actuator/**`         | GET           | ✅   | ✅    |

---

## API Endpoints

### Auth
| Method | Path                  | Description            |
|--------|-----------------------|------------------------|
| POST   | `/api/auth/register`  | Register new user      |
| POST   | `/api/auth/login`     | Login, receive JWT     |
| GET    | `/api/auth/me`        | Current user info      |

### Movies
| Method | Path              | Description         |
|--------|-------------------|---------------------|
| GET    | `/api/movies`     | List all movies     |
| GET    | `/api/movies/{id}`| Get movie by ID     |
| POST   | `/api/movies`     | Create movie (ADMIN)|
| DELETE | `/api/movies/{id}`| Delete movie (ADMIN)|

### Theatres
| Method | Path                          | Description              |
|--------|-------------------------------|--------------------------|
| GET    | `/api/theatres`               | List all theatres        |
| GET    | `/api/theatres/{id}`          | Get theatre by ID        |
| POST   | `/api/theatres`               | Create theatre (ADMIN)   |
| POST   | `/api/theatres/{id}/seats`    | Create seats (ADMIN)     |

### Shows
| Method | Path                              | Description                  |
|--------|-----------------------------------|------------------------------|
| GET    | `/api/shows/{id}`                 | Get show details             |
| GET    | `/api/shows/browse`               | Browse shows (movie/city/date)|
| GET    | `/api/shows/{id}/seats/available` | Get available seats          |
| POST   | `/api/shows`                      | Create show (ADMIN)          |

### Bookings
| Method | Path                                  | Description            |
|--------|---------------------------------------|------------------------|
| GET    | `/api/bookings`                       | List all bookings      |
| GET    | `/api/bookings/{id}`                  | Get booking by ID      |
| GET    | `/api/bookings/customer/{customerId}` | Bookings by customer   |
| POST   | `/api/bookings`                       | Create booking         |
| POST   | `/api/bookings/bulk`                  | Bulk create bookings   |
| PATCH  | `/api/bookings/{id}/cancel`           | Cancel booking         |
| POST   | `/api/bookings/bulk-cancel`           | Bulk cancel bookings   |

### Swagger UI

Interactive API docs available at: **`http://localhost:8080/swagger-ui.html`**

---

## End-to-End Booking Walkthrough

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

Save the token — you'll use it in every subsequent request.

### Step 2 — Login (if already registered)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "password123"
  }'
```

**Response:**
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

> 💡 Set a variable for convenience:
> ```bash
> TOKEN="eyJhbGciOiJIUzI1NiJ9..."
> ```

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

Pick a movie — let's use **movieId = 1** (Inception).

### Step 4 — Browse Shows for the Movie

Find theatres running Inception in Mumbai on a specific date:

```bash
curl "http://localhost:8080/api/shows/browse?movieId=1&city=Mumbai&date=2026-04-20" \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  {
    "showId": 1,
    "movieTitle": "Inception",
    "theatreName": "PVR Mumbai",
    "city": "Mumbai",
    "showDate": "2026-04-20",
    "showTime": "MORNING",
    "showTimeDisplay": "09:00 Morning",
    "availableSeats": 15,
    "originalPrice": 300.00,
    "discountedPrice": 300.00
  },
  {
    "showId": 2,
    "movieTitle": "Inception",
    "theatreName": "PVR Mumbai",
    "city": "Mumbai",
    "showDate": "2026-04-20",
    "showTime": "AFTERNOON",
    "showTimeDisplay": "14:00 Afternoon",
    "availableSeats": 15,
    "originalPrice": 300.00,
    "discountedPrice": 240.00,
    "discountLabel": "20% Afternoon Discount"
  }
]
```

Pick a show — let's use **showId = 2** (Afternoon, has 20% discount!).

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
  { "showSeatId": 18, "seatId": 3, "rowLabel": "A", "seatNumber": 3, "seatType": "REGULAR", "status": "AVAILABLE" },
  { "showSeatId": 21, "seatId": 6, "rowLabel": "B", "seatNumber": 1, "seatType": "PREMIUM", "status": "AVAILABLE" },
  { "showSeatId": 22, "seatId": 7, "rowLabel": "B", "seatNumber": 2, "seatType": "PREMIUM", "status": "AVAILABLE" }
]
```

Pick seats — let's book **seatIds: [1, 2, 3]** (Row A, seats 1-3).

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
  "id": 1,
  "showId": 2,
  "movieId": 1,
  "customerId": 1,
  "numberOfSeats": 3,
  "seatIds": [1, 2, 3],
  "pricePerSeat": 300.00,
  "discountAmount": 180.00,
  "totalPrice": 720.00,
  "status": "CONFIRMED",
  "bookingTime": "2026-04-19T10:30:00"
}
```

✅ **Booking confirmed!** 3 seats booked with 20% afternoon discount applied.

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

**Response:**
```json
{
  "id": 1,
  "status": "CANCELLED"
}
```

Seats are released back to AVAILABLE.

### Visual Flow Summary

```
┌──────────────────────────────────────────────────────────────────┐
│                    BOOKING JOURNEY                                │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  1. Register/Login ──▶ Get JWT Token                             │
│          │                                                       │
│          ▼                                                       │
│  2. Browse Movies ──▶ Pick a movie (movieId)                     │
│          │                                                       │
│          ▼                                                       │
│  3. Browse Shows  ──▶ Pick theatre, date, time (showId)          │
│          │             See discounts (afternoon 20%)              │
│          ▼                                                       │
│  4. View Seats    ──▶ Pick available seats (seatIds)             │
│          │                                                       │
│          ▼                                                       │
│  5. Book Tickets  ──▶ POST /api/bookings                         │
│          │             Pessimistic lock prevents double-booking   │
│          │             Discount auto-applied (afternoon / 3rd)    │
│          ▼                                                       │
│  6. CONFIRMED ✅   ──▶ Seats marked BOOKED                       │
│                        Booking ID returned                       │
│                                                                  │
│  Optional: Cancel ──▶ PATCH /api/bookings/{id}/cancel            │
│                        Seats released back to AVAILABLE           │
└──────────────────────────────────────────────────────────────────┘
```

### Discount Rules

| Rule | Discount | Condition |
|------|----------|-----------|
| Afternoon show | **20% off** | Show time = `AFTERNOON` |
| 3rd booking | **50% off** | Customer already has 2 confirmed bookings |

> The higher discount wins — they don't stack.

---

## Test Coverage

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

| Module    | Test Class                             | Type            | Description                                |
|-----------|----------------------------------------|-----------------|--------------------------------------------|
| **Booking** | `BookingControllerTest`              | `@WebMvcTest`   | REST endpoints, HTTP status codes          |
|           | `BookingServiceTest`                   | Unit (Mockito)  | Booking creation, cancellation logic       |
|           | `BookingApplicationIntegrationTest`    | `@SpringBootTest`| End-to-end: Theatre → Seats → Show → Book |
|           | `BookingRepositoryIntegrationTest`     | `@DataJpaTest`  | JPA persistence with H2                   |
|           | `BookingArchitectureTest`              | ArchUnit        | Onion architecture, module isolation       |
| **Show**  | `ShowControllerTest`                   | `@WebMvcTest`   | Show browsing, seat availability endpoints |
|           | `ShowServiceTest`                      | Unit (Mockito)  | Show creation, search, seat management     |
|           | `ShowApplicationIntegrationTest`       | `@SpringBootTest`| Multi-module show workflows               |
|           | `ShowRepositoryIntegrationTest`        | `@DataJpaTest`  | Show JPA queries with FK constraints       |
|           | `ShowArchitectureTest`                 | ArchUnit        | DTO isolation, no booking dependency       |
| **Theatre** | `TheatreServiceTest`                 | Unit (Mockito)  | Theatre CRUD, seat creation logic          |
|           | `TheatreApplicationIntegrationTest`    | `@SpringBootTest`| Theatre + seat hierarchy                  |
|           | `TheatreRepositoryIntegrationTest`     | `@DataJpaTest`  | Theatre/seat JPA persistence              |
|           | `TheatreArchitectureTest`              | ArchUnit        | Module isolation, repository placement     |

### Architecture Rules Enforced

| Rule                         | Enforced By                  |
|------------------------------|------------------------------|
| DTOs isolated within module  | `testDtoIsolation()`         |
| Domain has no cross-module deps | `testNoCrossDependency()` |
| Onion layer compliance       | `testLayeredArchitecture()`  |
| Repos only in domain package | `testRepositoryLocation()`   |

---

## Tech Stack

| Category            | Technology                                    |
|---------------------|-----------------------------------------------|
| Framework           | Spring Boot 4.0.5                             |
| Language            | Java 21                                       |
| Modularity          | Spring Modulith 2.0                           |
| Security            | Spring Security + JWT (jjwt 0.12.6)           |
| Persistence         | Spring Data JPA + Hibernate                   |
| Database            | H2 (in-memory, dev/test) — swap for Postgres  |
| Migrations          | Liquibase                                     |
| API Docs            | SpringDoc OpenAPI 3 (Swagger UI)              |
| Monitoring          | Spring Boot Actuator                          |
| Architecture Tests  | ArchUnit 1.3                                  |
| Build               | Maven Wrapper                                 |
| Containerization    | Docker (multi-stage build)                    |

---

## Getting Started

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

## Docker

### Dockerfile

The project includes a **multi-stage Dockerfile** for optimized production images:

| Stage       | Base Image            | Purpose                            |
|-------------|-----------------------|------------------------------------|
| `builder`   | `eclipse-temurin:21-jdk` | Compile source, build fat JAR   |
| `runtime`   | `eclipse-temurin:21-jre` | Minimal runtime (~200 MB image) |

**Features:**
- Non-root user (`appuser`) for container security
- JVM tuned for containers (`-XX:+UseContainerSupport`, `MaxRAMPercentage=75%`)
- Built-in health check via `/api/health`
- `.dockerignore` to exclude IDE files, `.git`, and `target/`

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

## Database

### Dev / Test (default)

Uses **H2 in-memory** database — no setup required.

- **H2 Console:** http://localhost:8080/h2-console
- **JDBC URL:** `jdbc:h2:mem:testdb`
- **Username:** `sa` / **Password:** `password`

### Schema Management

Database schema is managed by **Liquibase** changelogs at `src/main/resources/db/changelog/`.

- Production: `spring.jpa.hibernate.ddl-auto=none` (Liquibase manages schema)
- Test profile: `spring.liquibase.enabled=false` + `ddl-auto=create-drop`

---

## License

This project is for demonstration and learning purposes.

