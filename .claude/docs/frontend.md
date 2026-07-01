# Frontend

**Location:** `CatNgoiReact/tntt/`  
**Stack:** React 19 + TypeScript 6 + Vite 8 + Tailwind CSS 4

---

## Directory Structure

```
src/
  main.tsx                        ← ReactDOM.createRoot entry point
  App.tsx                         ← BrowserRouter + all route definitions
  index.css                       ← Global styles + Tailwind base
  App.css                         ← App-level styles

  contexts/
    AuthContext.tsx                ← Auth state (user, login, logout, isAuthenticated)

  hooks/
    useAuth.ts                     ← useContext(AuthContext) shorthand
    usePermissions.ts             ← Role-based helpers (isAdmin, isGlv, canEdit, etc.)
    index.ts                       ← Re-exports

  types/
    index.ts                       ← All TypeScript interfaces for domain objects

  services/
    api.ts                         ← Axios instance with JWT + auto-refresh interceptors
    authService.ts
    studentService.ts
    classService.ts
    glvService.ts
    attendanceService.ts
    attendanceConfigService.ts
    attendanceWarningService.ts
    reportService.ts
    userService.ts

  components/
    Layout.tsx                     ← Sidebar nav + <Outlet /> content area
    ProtectedRoute.tsx             ← Redirects unauthenticated users to /login
    AdminOnlyRoute.tsx             ← Redirects non-ADMIN users
    ui/
      Button.tsx
      Card.tsx
      Input.tsx
      Modal.tsx
      Toast.tsx                    ← Toast notification system (ToastProvider context)

  pages/
    Dashboard.tsx                  ← Stats cards, unacknowledged warnings, export
    auth/
      LoginPage.tsx
      RegisterPage.tsx             ← Register form + inline OTP verification step
    students/StudentListPage.tsx   ← CRUD table; ADMIN only (wrapped with AdminOnlyRoute)
    classes/ClassListPage.tsx      ← Class CRUD + student enrollment management
    glv/GlvListPage.tsx            ← GLV CRUD
    attendance/AttendancePage.tsx  ← Manual attendance + live QR scanner (jsQR + webcam)
    reports/ReportPage.tsx         ← Monthly report viewer + Excel/PDF download
    analytics/AnalyticsPage.tsx    ← Top/bottom attendance rankings
    users/UserListPage.tsx         ← Admin user management
    settings/SettingsPage.tsx      ← Attendance config (lateThreshold, startTime)

  utils/
    cn.ts                          ← clsx + tailwind-merge utility for conditional classes
```

---

## Routing

All routes are defined in `App.tsx`.

```
/login                 → LoginPage          (public)
/register              → RegisterPage       (public)
/dashboard             → Dashboard          (protected)
/students              → StudentListPage    (protected + AdminOnlyRoute)
/classes               → ClassListPage      (protected)
/glv                   → GlvListPage        (protected)
/attendance            → AttendancePage     (protected)
/reports               → ReportPage         (protected)
/analytics             → AnalyticsPage      (protected)
/users                 → UserListPage       (protected)
/settings              → SettingsPage       (protected)
/                      → redirect /login
/*                     → redirect /login
```

`ProtectedRoute` checks `localStorage.accessToken`. If absent, redirects to `/login`.
`AdminOnlyRoute` checks `user.role === 'ADMIN'`. If not, redirects to `/dashboard`.

---

## State Management

No external state library (no Redux, no Zustand). Two React Contexts:

### AuthContext (`src/contexts/AuthContext.tsx`)

```typescript
interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  login(username: string, password: string): Promise<void>;
  logout(): Promise<void>;
  isAuthenticated: boolean;
}
```

- `user` is persisted in `localStorage.user` (JSON-serialized `User` object).
- `login()` stores `accessToken`, `refreshToken`, and `user` to localStorage.
- `logout()` calls `DELETE /api/auth/logout` then clears localStorage.
- JWT payload is decoded client-side (`atob(token.split('.')[1])`) to extract `userId`.

All other state is local to each page component (`useState`).

### ToastContext (`src/components/ui/Toast.tsx`)

Provides `useToast()` hook. Call `toast.success(msg)` / `toast.error(msg)` from any component.

---

## HTTP / API Layer

**`src/services/api.ts`** — exports a configured Axios instance.

- Base URL: `import.meta.env.VITE_API_BASE_URL` (fallback: `http://localhost:8080`).
- Request interceptor: attaches `Authorization: Bearer <token>` from localStorage.
- Response interceptor:
  - On 401: triggers silent refresh via `POST /api/auth/refresh-token`.
  - Concurrent 401s deduplicated via promise caching (`refreshTokenPromise`).
  - If refresh fails: clear localStorage + `window.location.href = '/login'`.

Each domain service file (`attendanceService.ts`, etc.) imports this Axios instance and wraps calls in typed functions returning `Promise<ApiResponse<T>>`.

---

## QR Attendance (AttendancePage)

QR scanning uses the browser camera API + `jsQR` library:

1. User selects a class from dropdown.
2. Camera stream opened via `getUserMedia({ video: true })`.
3. `jsQR` decodes frames from a `<canvas>` element drawn over the video.
4. On successful decode: calls `POST /api/attendance/qr` with `{ qrCode, classId, checkInTime: new Date().toISOString() }`.
5. Result shown as toast (success / already recorded / error).

QR code generation (for printing student cards) uses `react-qr-code` component rendering `Student.qrCode` value.

---

## Permissions / Role Checks

`src/hooks/usePermissions.ts` — computed from `user.role`:

```typescript
isAdmin: role === 'ADMIN'
isGlv: role === 'GLV'
canEdit: role === 'ADMIN' || role === 'GLV'
canViewReports: role === 'ADMIN' || role === 'QUAN_LY_TNTT'
```

Used to conditionally render buttons and form controls inside page components.

---

## Build & Deploy

```bash
npm run build    # outputs to dist/
```

Deployed to Vercel. `vercel.json` configures SPA routing (`rewrites` all paths to `index.html`).

Environment variable required at build time:
- `VITE_API_BASE_URL` — production backend URL.

---

## TypeScript Types (`src/types/index.ts`)

Key interfaces:

```typescript
User          { id, username, email, role, status, glvPosition? }
Student       { id, studentCode, qrCode, christianName?, fullName, dateOfBirth?, parentPhone?, status, joinDate? }
Class         { id, className, gradeLevel, academicYear, teacherId?, leaderGlvId?, maxStudents?, description? }
GLV           { id, christianName, fullName, email, phoneNumber, position, responsibleClass?, truongNghanh? }
Attendance    { id, student, studentId, attendanceDate, status, checkInTime?, notes? }
AttendanceConfig { id, dayOfWeek, startTime, lateThreshold, isActive, description? }
AttendanceWarning { id, studentId, studentCode, studentName, className?, level, reason, warningDate, acknowledged, ... }
MonthlyReportDTO  { year, month, monthName, week1-5?, weeklySummaries, monthlySummary }
```

All service functions are typed to return `Promise<ApiResponse<T>>` where T matches these interfaces.
