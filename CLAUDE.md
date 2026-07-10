# TNTT Management System

## 1. Project Overview

Web-based management system for **Thiếu Nhi Thánh Thể (TNTT)** — a Vietnamese Catholic youth organization.
Manages students, catechism classes, teachers (GLV), and Sunday session attendance with QR check-in, automated absence warnings, and monthly Excel/PDF report export.
The system is **not** a generic goal planner; all domain terminology (GLV, Ngành, TNTT) is Catholic youth ministry-specific.

---

## 2. Tech Stack

**Backend** (`CatNgoiBE/Module-parent/`):
- Java 17 + Spring Boot 3.5.13 (Maven multi-module)
- MySQL 8 — schema `cat_ngoi`, managed by Flyway
- Redis 7 — OTP storage, token blacklist, rate limiting
- JJWT 0.12.3 — access (1 h) + refresh (1 d) tokens
- Apache POI 5 — Excel export; OpenPDF — PDF export
- Lombok, Jakarta Validation, dotenv-java 3.0.0

**Frontend** (`CatNgoiReact/tntt/`):
- React 19.2 + TypeScript 6 + Vite 8
- Tailwind CSS 4.2, React Router 7, Axios 1.15
- jsQR + react-qr-code — QR scan/generate in-browser
- Deployed to Vercel

---

## 3. Dev Commands

**Backend prerequisites:** Java 17, MySQL 8, Redis 7 running locally.

```bash
cd CatNgoiBE/Module-parent
cp .env.example .env          # fill DB_URL, DB_USERNAME, DB_PASSWORD, REDIS_HOST,
                               # MAIL_*, JWT_SECRET, CORS_ALLOWED_ORIGINS
./mvnw clean install -DskipTests
./mvnw spring-boot:run -pl application
# Server starts on http://localhost:8082  (PORT env overrides)
```

**Docker (all-in-one):**
```bash
cd CatNgoiBE/Module-parent
cp .env.example .env          # fill values
docker-compose up --build
```

**Frontend prerequisites:** Node 18+.

```bash
cd CatNgoiReact/tntt
cp .env.example .env          # set VITE_API_BASE_URL=http://localhost:8082
npm install
npm run dev                   # http://localhost:5173
npm run build                 # production dist/
```

---

## 4. Core Logic Summary

**Attendance status** is auto-calculated at check-in time:
- Reads the single active `AttendanceConfig` row (table `attendance_config`).
- Default late threshold: `07:40`. If `checkInTime > lateThreshold` → `LATE`, else → `PRESENT`.
- Explicit `ABSENT` or `EXCUSED` always overrides auto-calculation.
- QR check-in: client timestamp accepted only if within ±300 s of server time.

**Warning auto-generation** (triggered after every ABSENT save):
- `WARNING` → 3+ consecutive absences.
- `CRITICAL` → 5+ absences within the calendar month.

**Attendance rate** (used in reports and rankings):
```
rate = (PRESENT + LATE) / totalSessions × 100
```
Rounded to 1 decimal place. See `.claude/docs/attendance_logic.md` for full detail.

---

## 5. Key Constraints

- **Never** set `spring.jpa.hibernate.ddl-auto` to anything other than `validate`. Flyway owns the schema.
- **Never** commit `.env` or any file containing real credentials. Only `.env.example` is tracked.
- **Never** remove the `TimeZone.setDefault("Asia/Ho_Chi_Minh")` call in `TnttApplication`. All date logic depends on it.
- **Never** apply Lombok `@Builder` or `@SuperBuilder` on entities that extend `BaseEntity` — there is a known Lombok + `@SuperBuilder` incompatibility. All entity builder classes are hand-written.
- The `CORS_ALLOWED_ORIGINS` env var is comma-separated and must include the deployed frontend URL in production. Do not hardcode origins.
- `JWT_SECRET` must be at minimum 256 bits (32 bytes). The application fails to start with a short secret.
- All entities use **soft delete** (`is_deleted = true`). Never issue raw `DELETE` statements.
- All entities use **optimistic locking** (`version` column). Services must handle `OptimisticLockException`.
- Branch management: **never commit directly to `main`**. Use `bug/[desc]` for fixes, `feature/[desc]` for features.

---

## 6. Additional Documentation

| Topic | File |
|---|---|
| Module architecture & layer patterns | [`.claude/docs/architecture.md`](.claude/docs/architecture.md) |
| Database schema & entity relationships | [`.claude/docs/data_models.md`](.claude/docs/data_models.md) |
| Auth flow, JWT, OTP, roles, CORS | [`.claude/docs/auth_security.md`](.claude/docs/auth_security.md) |
| Attendance status, warnings, QR logic | [`.claude/docs/attendance_logic.md`](.claude/docs/attendance_logic.md) |
| All REST API endpoints | [`.claude/docs/api_endpoints.md`](.claude/docs/api_endpoints.md) |
| Frontend routing, state, services | [`.claude/docs/frontend.md`](.claude/docs/frontend.md) |
