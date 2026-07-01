# API Endpoints

Base URL: `http://localhost:8082` (dev). Override with `PORT` env var.
All responses: `{ "success": boolean, "message": string, "data": T }` via `ApiResponse<T>`.
All protected routes require `Authorization: Bearer <accessToken>`.

---

## Auth — `/api/auth`

| Method | Path | Auth | Body / Params | Returns |
|---|---|---|---|---|
| POST | `/login` | Public | `{ username, password }` | `{ accessToken, refreshToken, role, glvPosition }` |
| POST | `/register` | Public | `{ username, email, password }` | success message; sends OTP email |
| POST | `/verify-otp` | Public | `{ email, otp }` | success; activates account |
| POST | `/resend-otp` | Public | `?email=` | success |
| POST | `/refresh-token` | Public | `{ refreshToken }` | `{ accessToken, refreshToken }` |
| POST | `/logout` | Auth | — | success; blacklists token |
| POST | `/create-user` | ADMIN | `{ username, email, password, role, glvPosition? }` | User |
| POST | `/change-password` | Auth | `{ currentPassword, newPassword }` | new token pair |

---

## Students — `/api/students`

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | `/` | ADMIN, GLV | Create student; auto-generates `studentCode` and `qrCode` |
| GET | `/{id}` | Auth | |
| GET | `/code/{studentCode}` | Auth | Lookup by code |
| PUT | `/{id}` | ADMIN, GLV | |
| DELETE | `/{id}` | ADMIN | Soft delete |
| GET | `/` | Auth | `?status=&page=&size=` |
| GET | `/search` | Auth | `?keyword=&status=` |
| GET | `/class/{classId}` | Auth | `?academicYear=` |
| GET | `/{id}/attendance-rate` | Auth | `?startDate=&endDate=` returns `AttendanceRateDTO` |

---

## Classes — `/api/classes`

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | `/` | ADMIN | |
| GET | `/{id}` | Auth | |
| GET | `/` | Auth | `?academicYear=&gradeLevel=&page=&size=` |
| PUT | `/{id}` | ADMIN | |
| DELETE | `/{id}` | ADMIN | Soft delete |
| GET | `/search` | Auth | `?keyword=&academicYear=` |
| GET | `/{id}/attendance-summary` | Auth | `?startDate=&endDate=` |
| GET | `/{id}/glv` | Auth | GLVs linked to this class |
| GET | `/{id}/leader` | Auth | Lead GLV for class |
| GET | `/without-attendance-today` | ADMIN, GLV | Classes with no attendance recorded today |

---

## GLV — `/api/glv`

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | `/` | ADMIN | |
| GET | `/{id}` | Auth | |
| GET | `/` | Auth | `?page=&size=` |
| PUT | `/{id}` | ADMIN | |
| DELETE | `/{id}` | ADMIN | Soft delete |
| GET | `/search` | Auth | `?keyword=` |
| GET | `/by-position` | Auth | `?position=TRUONG_GLV\|GLV\|HUYNH_TRUONG\|TRUONG_XU_DOAN` |
| GET | `/by-class/{classId}` | Auth | GLVs responsible for a class |
| GET | `/leaders` | Auth | GLVs with `TRUONG_GLV` or `TRUONG_XU_DOAN` position |

---

## Attendance — `/api/attendance`

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | `/` | ADMIN, GLV | Single attendance record |
| POST | `/batch` | ADMIN, GLV | List of records; partial failures silently skipped |
| POST | `/qr` | Auth | `{ qrCode, classId, checkInTime? }` QR scan check-in |
| GET | `/student/{studentId}` | Auth | `?startDate=&endDate=` returns list |
| GET | `/date/{date}` | Auth | All records for a date (`yyyy-MM-dd`) |
| GET | `/search` | Auth | `?studentId=&startDate=&endDate=&status=&page=&size=` |
| GET | `/stats/{studentId}` | Auth | `?startDate=&endDate=` returns count of PRESENT sessions |
| GET | `/class/{classId}/students` | Auth | `?academicYear=` students eligible for attendance |
| POST | `/summary` | ADMIN, GLV | Save class attendance summary (upsert by classId+date) |

---

## Attendance Config — `/api/attendance/config`

| Method | Path | Auth | Notes |
|---|---|---|---|
| GET | `/` | Auth | Returns current active config |
| POST | `/` | ADMIN, QUAN_LY_TNTT | Create new config (deactivates current) |
| PUT | `/{id}` | ADMIN, QUAN_LY_TNTT | Update existing config |

---

## Attendance Warnings — `/api/attendance-warnings`

| Method | Path | Auth | Notes |
|---|---|---|---|
| GET | `/student/{studentId}` | Auth | Student's full warning history |
| GET | `/unacknowledged` | ADMIN, GLV | Pending warnings |
| GET | `/stats` | ADMIN, GLV | `{ totalWarnings, unacknowledgedWarnings, warningCount, criticalCount }` |
| POST | `/` | ADMIN, GLV | Manual warning `{ studentId, level, reason }` |
| POST | `/{id}/acknowledge` | ADMIN, GLV | `{ acknowledgedBy, notes? }` |
| POST | `/{id}/acknowledge-simple` | ADMIN, GLV | `?notes=` |
| DELETE | `/{id}` | ADMIN | Soft delete |

---

## Reports — `/api/reports`

| Method | Path | Auth | Notes |
|---|---|---|---|
| GET | `/monthly` | Auth | `?yearMonth=yyyy-MM&classId=` returns `MonthlyReportDTO` |
| GET | `/monthly/excel` | ADMIN | `?yearMonth=&classId=` downloads `.xlsx` |
| GET | `/monthly/pdf` | ADMIN | `?yearMonth=&classId=` downloads `.pdf` |
| GET | `/top-attendance` | Auth | `?startDate=&endDate=&academicYear=&classId=&limit=` |
| GET | `/low-attendance` | Auth | same params, ranked ascending |

---

## Users — `/api/users`

| Method | Path | Auth | Notes |
|---|---|---|---|
| GET | `/` | ADMIN | `?page=&size=` paginated user list |
| GET | `/{id}` | ADMIN | |
| PUT | `/{id}` | ADMIN | Update user details |
| DELETE | `/{id}` | ADMIN | Soft delete |
| PATCH | `/{id}/status` | ADMIN | `{ status: ACTIVE\|LOCKED\|DISABLED }` |

---

## Response Envelope

All endpoints return:
```json
{
  "success": true,
  "message": "Human-readable message",
  "data": {}
}
```

Paginated responses wrap `data` as `PageResponse<T>` with `{ content, totalElements, totalPages, currentPage, pageSize }`.

Error responses use the same envelope with `"success": false` and an error code string in `"message"`.
