# Auth & Security

## JWT Token Pair

| Token | Expiry | Storage (server) | Storage (client) |
|---|---|---|---|
| Access token | 1 h (`jwt.access-token-expiration=3600`) | Stateless — not stored | `localStorage.accessToken` |
| Refresh token | 7 d (`jwt.refresh-token-expiration=604800`) | Redis key `refresh::{username}` | `localStorage.refreshToken` |

On logout, the access token is blacklisted in Redis (`blacklist::{token}`) until it naturally expires.
On refresh, both tokens are rotated.

**Secret:** Read from `JWT_SECRET` env var. Must be ≥ 256 bits. The app fails at startup with a short secret.

**Claims included in access token:** `sub` (username), `role`, `glvPosition` (nullable), `id` (user ID).

---

## Login Flow

```
POST /api/auth/login
  → RateLimitService: check 5-attempts-per-hour limit (Redis key per IP/username)
  → Load user by username
  → Check: account not LOCKED / DISABLED / PENDING_VERIFICATION
  → BCrypt password compare
  → On failure: increment failedLoginAttempts; if ≥ 5: set lockedUntil = now + 1h
  → On success: reset failedLoginAttempts, update lastLoginAt
  → Generate access + refresh tokens, store refresh in Redis
  → Return { accessToken, refreshToken, role, glvPosition }
```

---

## Registration & OTP Flow

```
POST /api/auth/register
  → Create User with status=PENDING_VERIFICATION
  → Generate 6-digit OTP (ttl=300s, stored in Redis key otp::{email})
  → Send OTP via Gmail SMTP (Spring Mail)

POST /api/auth/verify-otp  { email, otp }
  → Validate OTP from Redis
  → Set user.emailVerified=true, status=ACTIVE
  → Delete OTP from Redis
```

Rate limit: 3 OTP resend requests with 60 s cooldown between requests.

---

## Roles & Authorization

| Role | Access Level |
|---|---|
| `ADMIN` | Full access to all endpoints including user management |
| `QUAN_LY_TNTT` | Can manage attendance config; same read access as GLV |
| `GLV` | Can record/batch attendance, manage classes and students |
| `USER` | Read-only access to most domain data |

Method-level security uses `@PreAuthorize("hasAnyRole('ADMIN', 'GLV')")` annotations on controllers.
`@EnableMethodSecurity(prePostEnabled = true)` is active in `SecurityConfig`.

---

## Spring Security Filter Chain

Order of filters (first match wins in `authorizeHttpRequests`):

1. `JwtAuthenticationFilter` — extracts `Authorization: Bearer <token>`, validates JWT, populates `SecurityContextHolder`.
2. Public routes (no auth needed):
   - `POST /api/auth/login`
   - `POST /api/auth/register`
   - `POST /api/auth/verify-otp`
   - `POST /api/auth/resend-otp`
   - `POST /api/auth/refresh-token`
   - `GET /api/public/**`
   - `GET /actuator/health`, `GET /actuator/info`
3. Admin-only: `POST /api/auth/create-user` → requires `ROLE_ADMIN`.
4. Everything else → `authenticated()`.

On 401: `JwtAuthenticationEntryPoint` returns JSON error.
On 403: `JwtAccessDeniedHandler` returns JSON error.

---

## CORS

Configured in `SecurityConfig.corsConfigurationSource()`.

- Allowed origins: from `cors.allowed-origins` property (comma-separated, set via `CORS_ALLOWED_ORIGINS` env var).
- Allowed methods: `GET, POST, PUT, DELETE, OPTIONS, PATCH`.
- Allowed headers: `*`.
- `allowCredentials: true`.

Dev default: `http://localhost:5173`.
Production: must include the Vercel frontend URL.

---

## Rate Limiting (Redis-backed)

`RateLimitService` in `com.tientien.core.service`:

| Operation | Limit | Window | Redis Key Pattern |
|---|---|---|---|
| Login attempts | 5 | 1 hour | `rate_limit::login::{username}` |
| OTP resend | 3 requests | sliding | `rate_limit::otp::{email}` |
| OTP resend cooldown | 1 per 60 s | — | `rate_limit::otp_cooldown::{email}` |

Exceeding the limit throws `BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED)`.

---

## Frontend Auth State

`AuthContext` (`src/contexts/AuthContext.tsx`):
- Reads `localStorage.accessToken` + `localStorage.user` on mount.
- `login()` decodes the JWT payload (`atob(token.split('.')[1])`) to extract `id`.
- `logout()` calls `POST /api/auth/logout` then clears localStorage.

Axios interceptor in `src/services/api.ts`:
- On 401: triggers silent token refresh via `POST /api/auth/refresh-token`.
- Concurrent 401s are deduplicated — only one refresh request is made (promise caching).
- If refresh fails: clears localStorage and redirects to `/login`.

---

## Password

- Stored as BCrypt hash in `users.password`.
- Change password: `POST /api/auth/change-password` (requires current password, returns new tokens).
- Admin-created users (`POST /api/auth/create-user`) skip OTP verification — status set to `ACTIVE` immediately.
