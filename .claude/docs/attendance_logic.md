# Attendance Logic

## Status Calculation

**Source:** `AttendanceServiceImpl.calculateStatus(LocalDateTime checkInTime)`
(`CatNgoiBE/Module-parent/tntt/src/main/java/com/tientien/tntt/service/impl/AttendanceServiceImpl.java`)

```
1. Query AttendanceConfig: findFirstByIsActiveTrueOrderByCreatedAtDesc()
2. If no active config → default lateThreshold = 07:40
3. If checkInTime.toLocalTime().isAfter(lateThreshold) → LATE
4. Else → PRESENT
```

**Status enum values:** `PRESENT`, `ABSENT`, `LATE`, `EXCUSED`

Rules for when `calculateStatus` is called vs skipped:

| Caller | Input status | Behavior |
|---|---|---|
| Manual record (new) | `PRESENT` or `null` | Auto-calculate |
| Manual record (new) | `ABSENT` or `EXCUSED` | Use as-is, skip calculation |
| Manual record (update) | `PRESENT` | Recalculate based on current time |
| Manual record (update) | `LATE`, `ABSENT`, `EXCUSED` | Use as-is |
| QR check-in | always | Auto-calculate; if already recorded → return existing |

---

## QR Check-in Anti-Manipulation

**Source:** `AttendanceServiceImpl.recordAttendanceByQrCode()`

- Client sends `{ qrCode, classId, checkInTime }`.
- Server compares `clientCheckInTime` with `LocalDateTime.now()`.
- If difference > 300 seconds (5 min): discard client time, use server time.
- This prevents back-dating or future-dating check-ins.

QR code is stored on `Student.qrCode` (UUID, unique). Student is looked up by QR, then enrollment in the selected class is validated before recording.

Race condition on duplicate QR scan: `DataIntegrityViolationException` is caught and returns the existing attendance record rather than an error.

---

## Attendance Config (Singleton)

**Table:** `attendance_config`  
**Entity:** `AttendanceConfig`  
**Active config query:** `findFirstByIsActiveTrueOrderByCreatedAtDesc()` — the newest active row wins.

Only one row should be `is_active = true`. When creating a new config, the old one should be deactivated first (this is enforced in `AttendanceConfigServiceImpl`).

Fields that matter for status calculation:
- `lateThreshold` (`TIME`) — cutoff time; arrival after this → `LATE`
- `startTime` (`TIME`) — session start time (informational, not used in calculation)
- `dayOfWeek` (`INT`) — 0=Sunday, 1=Monday … 6=Saturday (informational)

---

## Absence Warning Auto-Generation

**Source:** `AttendanceWarningServiceImpl.checkAndCreateWarning(studentId, triggeredBy)`

Triggered automatically after every `ABSENT` record is saved (fire-and-forget; warning failure does NOT roll back the attendance save).

### Thresholds

| Level | Condition | Checked |
|---|---|---|
| `WARNING` | ≥ 3 consecutive absences | `countConsecutiveAbsences()` |
| `CRITICAL` | ≥ 5 absences in current calendar month | `countMonthlyAbsences()` |

### Consecutive Absence Logic

```
countConsecutiveAbsences(studentId, fromDate):
  Load all non-deleted attendances for student, filter ≤ fromDate
  Sort descending by date (newest first)
  Walk records:
    ABSENT  → increment counter
    PRESENT or LATE → STOP (streak broken)
    EXCUSED → skip (does not increment, does not break streak)
  Return counter
```

### Duplicate Prevention

Before creating a warning, the service checks `findByStudentAndLevelAndDate(studentId, level, today)`. If a warning of that level already exists for today, no new warning is created.

### Acknowledgement

Warnings are acknowledged via `POST /api/attendance-warnings/{id}/acknowledge`. Sets `acknowledged=true`, `acknowledgedBy`, `acknowledgedAt`. Optional notes are appended to `reason`.

---

## Attendance Rate Calculation

**Source:** `ReportServiceImpl.calculateWeeklyAttendance()`

```
attendanceRate = (present + late) / totalSessions × 100
```
Rounded to 1 decimal place using `Math.round(rate * 10.0) / 10.0`.

Used in:
- Weekly student report DTOs
- Student ranking queries (top/bottom attendance)

### Report Session Grouping

Reports group data by **Sundays** within the month (sessions are held on Sundays). The `getSundaysInMonth()` method finds all Sundays in the requested `YearMonth` and creates one weekly bucket per Sunday — up to 5 weeks.

---

## Batch Attendance

`POST /api/attendance/batch` accepts a list of `AttendanceRecordRequest`. Each record is processed individually via `recordAttendance()`. Failures for individual students are logged and skipped (null is filtered from the result list); the batch does not fail atomically.

---

## ClassAttendanceSummary

`POST /api/attendance/summary` saves a pre-computed summary (totalStudents, presentCount, lateCount, absentCount) for a class on a date. This is an explicit save by the teacher — it is NOT auto-computed from individual `Attendance` rows. If a summary already exists for `(classId, date)`, it is updated (upsert behavior).
