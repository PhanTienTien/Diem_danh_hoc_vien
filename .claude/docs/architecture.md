# Architecture

## Repository Layout

```
WebsiteCongGiao/
  CatNgoiBE/Module-parent/     ← Spring Boot multi-module backend
  CatNgoiReact/tntt/           ← React + TypeScript frontend
```

---

## Backend: Maven Multi-Module

The backend is a single deployable JAR assembled from 5 modules. Dependency order matters:

```
application   ← depends on all modules below; contains main class + Flyway migrations
  └── tntt    ← core business domain (students, classes, GLV, attendance)
  └── auth    ← JWT, Spring Security, OTP, User entity
  └── core    ← infrastructure: Redis, JPA base, rate limiting, AOP logging
  └── common  ← shared: enums, exceptions, response wrappers (no Spring deps)
```

### Module Responsibilities

| Module | Package | Key Classes |
|---|---|---|
| `common` | `com.tientien.common` | `ApiResponse`, `PageResponse`, `BusinessException`, `ErrorCode`, all enums |
| `core` | `com.tientien.core` | `BaseEntity`, `RedisService`, `RateLimitService`, `GlobalExceptionHandler`, `SpecificationBuilder`, `LoggingAspect` |
| `auth` | `com.tientien.auth` | `User`, `SecurityConfig`, `JwtAuthenticationFilter`, `AuthServiceImpl`, `JwtServiceImpl`, `OtpServiceImpl` |
| `tntt` | `com.tientien.tntt` | All domain entities, repositories, services, controllers |
| `application` | `com.tientien.application` | `TnttApplication`, `DotenvEnvironmentPostProcessor`, `application*.yml`, Flyway SQL |

### Component Scan

`@SpringBootApplication(scanBasePackages = "com.tientien")` — scans all 5 modules at runtime.

---

## Layer Pattern (per module)

```
Controller  →  Service (interface)  →  ServiceImpl  →  Repository (JPA)  →  Entity
                                    ↘  RedisService  (for caching/rate-limiting)
```

- **Controllers** return `ResponseEntity<ApiResponse<T>>` or `ResponseEntity<ApiResponse<Page<T>>>`.
- **Services** contain all business logic. Interface + Impl split is enforced.
- **Repositories** extend Spring Data JPA; custom JPQL queries defined with `@Query`.
- **Entities** extend `BaseEntity` (soft delete, optimistic locking, audit fields).

---

## BaseEntity

All JPA entities extend `com.tientien.core.base.BaseEntity`:

```java
Long id              // auto-increment PK
LocalDateTime createdAt   // set by JPA auditing (@CreatedDate)
LocalDateTime updatedAt   // set by JPA auditing (@LastModifiedDate)
String createdBy          // set manually in service before save
String updatedBy          // set manually in service before save
Boolean isDeleted = false // soft delete flag
Long version             // optimistic locking (@Version)
```

**Soft delete:** Nothing is physically deleted. Always check `is_deleted = false` in queries.
**Optimistic locking:** Catch `OptimisticLockException` / `ObjectOptimisticLockingFailureException` in services.

---

## Cross-Cutting Concerns

| Concern | Where |
|---|---|
| Global error responses | `GlobalExceptionHandler` (`@RestControllerAdvice`) in `core` |
| Request logging | `LoggingAspect` (AOP, opt-in via `@Loggable`) in `core` |
| Redis access | `RedisService` wrapper in `core` |
| Rate limiting | `RateLimitService` in `core` — Redis-backed counters |
| JWT filter | `JwtAuthenticationFilter` in `auth` — runs before every request |
| Timezone | Forced to `Asia/Ho_Chi_Minh` in `TnttApplication.@PostConstruct` |
| Env variables | `DotenvEnvironmentPostProcessor` loads `.env` before Spring context |

---

## Spring Profiles

| Profile | Trigger | Notes |
|---|---|---|
| `dev` | default (`SPRING_PROFILES_ACTIVE` unset or `dev`) | local MySQL + Redis, logs SQL |
| `prod` | `SPRING_PROFILES_ACTIVE=prod` | all config from env vars, Redis SSL, Hikari tuned |

Config files:
- `application/src/main/resources/application.yml` — shared base
- `application-dev.yml` — dev overrides
- `application-prod.yml` — prod overrides

---

## Docker

`docker-compose.yml` starts three containers with dependency order: MySQL → Redis → App.
The app waits for a healthy MySQL (TCP check) before starting.
App container runs as non-root user `spring` (defined in `Dockerfile`).

---

## Frontend Architecture

Single-page app with no backend-for-frontend layer. The React app calls the Spring Boot REST API directly via Axios.

```
main.tsx
  └── App.tsx  (BrowserRouter + AuthProvider + ToastProvider + Routes)
        └── Layout.tsx  (sidebar nav + Outlet)
              └── page components (per route)
```

See `.claude/docs/frontend.md` for routing and state detail.
