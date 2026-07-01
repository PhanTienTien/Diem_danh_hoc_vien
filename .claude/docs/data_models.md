# Data Models

All tables are managed by Flyway. Source: `application/src/main/resources/db/migration/V1__initial_schema.sql`.
All entities extend `BaseEntity` (see `architecture.md`) — every table has `created_at`, `updated_at`, `created_by`, `updated_by`, `is_deleted`, `version`.

---

## Entity Map

```
User
Student ──< Enrollment >── Class
Student ──< Attendance
Student ──< AttendanceWarning
Class   ──< ClassAttendanceSummary
GLV         (standalone, linked by Class.leaderGlvId and Class.teacherId as Long FK)
AttendanceConfig  (singleton — only 1 active row)
```

---

## Tables & Fields

### `users`
Auth module entity. Implements Spring Security `UserDetails`.

| Column | Type | Notes |
|---|---|---|
| `username` | VARCHAR(50) UNIQUE | Login identifier |
| `email` | VARCHAR(100) UNIQUE | Used for OTP delivery |
| `password` | VARCHAR(255) | BCrypt hash |
| `role` | ENUM | `ADMIN`, `QUAN_LY_TNTT`, `GLV`, `USER` |
| `glv_position` | ENUM NULL | `TRUONG_GLV`, `GLV`, `HUYNH_TRUONG`, `TRUONG_XU_DOAN` |
| `status` | ENUM | `ACTIVE`, `LOCKED`, `DISABLED`, `PENDING_VERIFICATION` |
| `failed_login_attempts` | INT | Reset to 0 on successful login |
| `locked_until` | TIMESTAMP NULL | Auto-unlock when past this timestamp |
| `otp_secret` | VARCHAR(255) NULL | Current OTP hash |
| `otp_expires_at` | TIMESTAMP NULL | OTP expiry |
| `email_verified` | BOOLEAN | Set true after OTP verification |

---

### `students`

| Column | Type | Notes |
|---|---|---|
| `student_code` | VARCHAR(20) UNIQUE | Auto-generated unique code |
| `qr_code` | VARCHAR(255) UNIQUE | UUID used for QR check-in |
| `christian_name` | VARCHAR(50) NULL | Catholic baptismal name |
| `full_name` | VARCHAR(100) | Vietnamese full name |
| `date_of_birth` | DATE NULL | |
| `parent_phone` | VARCHAR(20) NULL | |
| `status` | ENUM | `ACTIVE`, `INACTIVE`, `GRADUATED` |
| `join_date` | DATE NULL | |

---

### `classes`

| Column | Type | Notes |
|---|---|---|
| `class_name` | VARCHAR(100) | |
| `grade_level` | INT | Numeric grade/year level |
| `academic_year` | VARCHAR(20) | e.g. `"2024-2025"` |
| `teacher_id` | BIGINT NULL | FK to `glv.id` (not enforced in DB, enforced in app) |
| `leader_glv_id` | BIGINT NULL | Lead GLV FK |
| `max_students` | INT DEFAULT 30 | |

UNIQUE constraint: `(class_name, academic_year)`.

---

### `glv` (Giáo Lý Viên — catechism teachers)

| Column | Type | Notes |
|---|---|---|
| `christian_name` | VARCHAR(100) | Catholic name |
| `full_name` | VARCHAR(100) | |
| `email` | VARCHAR(100) UNIQUE | |
| `phone_number` | VARCHAR(20) UNIQUE | |
| `position` | ENUM | `TRUONG_GLV`, `GLV`, `HUYNH_TRUONG`, `TRUONG_XU_DOAN` |
| `responsible_class` | VARCHAR(100) NULL | Text label (not a FK) |
| `responsible_subject` | VARCHAR(100) NULL | |
| `truong_nghanh` | ENUM NULL | `CHIEN`, `AU`, `THIEU`, `NGHIA` (branch categories) |

---

### `attendance`

| Column | Type | Notes |
|---|---|---|
| `student_id` | BIGINT FK → students | ON DELETE CASCADE |
| `attendance_date` | DATE | |
| `status` | ENUM | `PRESENT`, `ABSENT`, `LATE`, `EXCUSED` |
| `check_in_time` | TIMESTAMP NULL | Exact timestamp of check-in |

UNIQUE constraint: `(student_id, attendance_date)` — one record per student per day.

---

### `attendance_config`

Singleton table. Only one row should have `is_active = true` at a time.

| Column | Type | Notes |
|---|---|---|
| `day_of_week` | INT | 0=Sunday … 6=Saturday |
| `start_time` | TIME | When session begins |
| `late_threshold` | TIME | Check-ins after this time → `LATE` |
| `is_active` | BOOLEAN | App queries `findFirstByIsActiveTrueOrderByCreatedAtDesc` |
| `description` | VARCHAR(255) NULL | Human label |

---

### `attendance_warnings`

Auto-generated when a student accrues absences. See `attendance_logic.md` for thresholds.

| Column | Type | Notes |
|---|---|---|
| `student_id` | BIGINT FK → students | |
| `level` | VARCHAR(50) | `WARNING` or `CRITICAL` |
| `reason` | VARCHAR(500) | Human-readable reason string |
| `warning_date` | DATE | Day the warning was generated |
| `acknowledged` | BOOLEAN DEFAULT false | |
| `acknowledged_by` | VARCHAR(255) NULL | Username of acknowledger |
| `acknowledged_at` | DATETIME NULL | |

---

### `enrollments`

Junction table linking students to classes for a given academic year.

| Column | Type | Notes |
|---|---|---|
| `student_id` | BIGINT FK → students | ON DELETE CASCADE |
| `class_id` | BIGINT FK → classes | ON DELETE CASCADE |
| `academic_year` | VARCHAR(20) | |
| `enroll_date` | TIMESTAMP | |

UNIQUE constraint: `(student_id, academic_year)` — one class per student per year.

---

### `class_attendance_summary`

Pre-aggregated daily rollup per class (saved explicitly via `POST /api/attendance/summary`).

| Column | Type |
|---|---|
| `class_id` | BIGINT FK → classes |
| `attendance_date` | DATE |
| `total_students` | INT |
| `present_count` | INT |
| `late_count` | INT |
| `absent_count` | INT |
| `notes` | TEXT NULL |

UNIQUE constraint: `(class_id, attendance_date)`.

---

## Key Relationships

- A student can enroll in only **one class per academic year**.
- A student can have only **one attendance record per date**.
- `AttendanceConfig` is effectively a singleton — only the most recently created active config is used.
- `Class.teacherId` and `Class.leaderGlvId` are bare `Long` columns pointing to `glv.id`. There is no JPA `@ManyToOne` association on `Class` — the app resolves them in the service layer.
