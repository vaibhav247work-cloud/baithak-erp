# Approach Plan: Authentication Redesign

This document covers two related features being built together:
1. **Redis-Backed Session Management** — redesign of the auth flow with dynamic per-tenant configuration
2. **Change Password & Forgot Password** — self-service password management with email + WhatsApp notifications

---

## Part 1: Redis-Backed Session Management

### Current vs New

| Aspect | Current | New |
|---|---|---|
| Refresh token | JWT (signed, self-validating) | Opaque random string (stored as SHA-256 hash in Redis) |
| Access token expiry | Hardcoded `86400000ms` in `application.yml` | Per-tenant, in minutes, stored in Redis |
| Refresh token expiry | Hardcoded `604800000ms` in `application.yml` | Per-tenant, in minutes, stored in Redis |
| Session storage | None (stateless) | Redis hash per session |
| Concurrent sessions | Unlimited | Default 10, configurable per tenant in Redis |
| Token rotation | No (same refresh token reused) | Yes (new refresh token on every refresh) |
| Logout | No endpoint | Explicit logout deletes current Redis session only |
| Inactivity cleanup | None | Redis TTL = refresh token expiry (sliding window, resets on refresh) |

### Decisions

| Decision | Answer |
|---|---|
| Concurrent session limit hit | Evict oldest session (FIFO) |
| Refresh token delivery | `Authorization` header (keep current pattern) |
| Logout scope | Delete current session only; others expire naturally via Redis TTL |
| Device ID | Not used |

### Redis Key Structure

All keys use the `baithak:` prefix, lowercase, colon-separated hierarchy (standard Redis naming).

```
# 1. Tenant token/session configuration
baithak:{tenantId}:config
  Type: HASH
  Fields:
    access_token_expiry_minutes     (default: 1440 = 24h)
    refresh_token_expiry_minutes    (default: 10080 = 7 days)
    max_concurrent_sessions         (default: 10)

# 2. Individual session
baithak:{tenantId}:user:{userId}:session:{sessionId}
  Type: HASH
  Fields:
    refresh_token_hash    (SHA-256 of the opaque token)
    tenant_id
    user_id
    status                (ACTIVE)
    created_at
    last_activity_at
    ip_address
  TTL: refresh_token_expiry_minutes (resets on each refresh = sliding window)

# 3. User session index (tracks all active sessions for a user)
baithak:{tenantId}:user:{userId}:sessions
  Type: SET of sessionId strings
  (Used for concurrent session limit enforcement)

# 4. Token reverse lookup (find session from refresh token hash)
baithak:token:{sha256(refreshToken)}
  Type: STRING
  Value: {tenantId}:{userId}:{sessionId}
  TTL: same as session TTL
```

### Login Flow (revised)

```
1. Validate credentials (existing BCrypt + account lock logic — unchanged)
2. Get tenantId from TenantContext (already set by TenantFilter)
3. Read tenant config from Redis:
   baithak:{tenantId}:config -> access_token_expiry_minutes,
                                 refresh_token_expiry_minutes,
                                 max_concurrent_sessions
   (If missing, use defaults from application.yml)
4. Check concurrent sessions:
   SCARD baithak:{tenantId}:user:{userId}:sessions
   If >= max_concurrent_sessions -> evict oldest session (FIFO)
5. Generate sessionId (UUID)
6. Generate opaque refresh token (SecureRandom, 64-char alphanumeric)
7. Generate JWT access token with dynamic expiry (from Redis config)
8. Store in Redis:
   a. Session hash: baithak:{tenantId}:user:{userId}:session:{sessionId}
      TTL = refresh_token_expiry_minutes
   b. Token lookup: baithak:token:{sha256(refreshToken)}
      TTL = refresh_token_expiry_minutes
   c. SADD baithak:{tenantId}:user:{userId}:sessions -> sessionId
9. Return: access_token, refresh_token, token_type, expires_in, user_info
```

### Refresh Flow (revised)

```
1. Client sends refresh token in Authorization header (Bearer <token>)
2. Hash the refresh token (SHA-256)
3. Lookup: GET baithak:token:{hash} -> tenantId:userId:sessionId
4. If not found -> 401 "Invalid or expired refresh token"
5. Load session: HGETALL baithak:{tenantId}:user:{userId}:session:{sessionId}
6. Validate:
   - Session exists
   - refresh_token_hash matches
   - status == ACTIVE
   - tenant matches TenantContext (from X-Tenant-ID header)
7. Read tenant config for new expiry values
8. Generate NEW opaque refresh token (rotation)
9. Generate NEW JWT access token (dynamic expiry)
10. Update Redis:
    a. Update session hash: new refresh_token_hash, last_activity_at
    b. Reset session TTL to refresh_token_expiry_minutes (sliding window)
    c. DELETE old token lookup, SET new token lookup with TTL
11. Return: new access_token, new refresh_token, expires_in, user_info
```

### Logout Flow (new)

```
1. Client sends refresh token in Authorization header
2. Hash it, lookup session via baithak:token:{hash}
3. Delete: session hash key
4. Delete: token lookup key
5. SREM sessionId from user sessions set
6. Return success
```

### JWT Filter (unchanged)

No change in validation logic. JWT is still self-validating (signature + expiry). No Redis lookup on every request. The dynamic expiry only affects token **creation**, not validation.

---

## Part 2: Change Password & Forgot Password

### Endpoints

| Endpoint | Auth | Purpose |
|---|---|---|
| `POST /api/auth/change-password` | Authenticated (any role) | Logged-in user changes own password |
| `POST /api/auth/forgot-password` | Public | Request alphanumeric reset token sent via Email + WhatsApp |
| `POST /api/auth/reset-password` | Public | Submit token + new password to reset |

All three paths match the existing `/api/auth/**` permitAll rule. Authentication enforcement for change-password uses `@AuthenticationPrincipal User currentUser`.

### New Entity + Repository

- **`security/entity/PasswordResetToken.java`** — JPA entity in `password_reset_tokens` table
  - Fields: `id` (PK), `token` (unique, indexed), `user` (ManyToOne to User), `expiresAt`, `used` (boolean), `createdAt`
  - Token: 32-char cryptographic alphanumeric string
  - Expiry: 15 minutes

- **`security/repository/PasswordResetTokenRepository.java`**
  - `findByTokenAndUsedFalse(String token)` — find valid unused token
  - `deleteByExpiresAtBefore(LocalDateTime now)` — cleanup expired tokens

### New DTOs

- **`security/dto/ChangePasswordRequest.java`**
  ```
  record { currentPassword, newPassword, confirmPassword }
  ```
  Validation: all `@NotBlank`, `newPassword` `@Size(min=8)`, confirm match check

- **`security/dto/ForgotPasswordRequest.java`**
  ```
  record { email }
  ```

- **`security/dto/ResetPasswordRequest.java`**
  ```
  record { token, newPassword, confirmPassword }
  ```

### Notification Abstraction

- **`common/notification/NotificationChannel.java`** — enum: `EMAIL`, `WHATSAPP`
- **`common/notification/NotificationService.java`** — interface
  ```java
  void sendPasswordResetToken(String recipient, String token, NotificationChannel channel);
  ```
- **`common/notification/EmailNotificationService.java`** — implementation using `JavaMailSender`
- **`common/notification/WhatsAppNotificationService.java`** — stub implementation (logs warning, ready for Twilio/MSG91/Gupshup plug-in)

### Flyway Migration

- **`db/migration/V11__Add_Password_Reset_Tokens.sql`**
  ```sql
  CREATE TABLE password_reset_tokens (
    id INT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(64) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    expires_at DATETIME NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
  );
  CREATE INDEX idx_prt_token ON password_reset_tokens(token);
  CREATE INDEX idx_prt_expires ON password_reset_tokens(expires_at);
  ```

### New Service

- **`security/service/PasswordService.java`**
  - `changePassword(User currentUser, ChangePasswordRequest request)` — verifies current password, updates credential
  - `forgotPassword(ForgotPasswordRequest request)` — generates token, persists, sends via email + WhatsApp
  - `resetPassword(ResetPasswordRequest request)` — validates token, resets password, marks token used
  - Token generation: `SecureRandom` producing 32-char alphanumeric string

### Change Password Flow

1. Extract authenticated `User` from SecurityContext
2. Verify `currentPassword` matches stored hash via `BCryptPasswordEncoder.matches()`
3. Validate `newPassword == confirmPassword`
4. Validate `newPassword != currentPassword` (prevent reuse)
5. Encode new password with BCrypt, update `UserCredential.passwordHash`
6. Return success response

### Forgot Password Flow

1. Look up user by email
2. If user not found: return same success message (prevent email enumeration)
3. Invalidate any existing unused tokens for this user
4. Generate 32-char alphanumeric token via `SecureRandom`
5. Store `PasswordResetToken` with 15-min expiry
6. Send token via Email (using `EmailNotificationService`)
7. Send token via WhatsApp (using `WhatsAppNotificationService` — stub logs for now)
8. Return `ApiResponse.success("If the email exists, a reset token has been sent")`

### Reset Password Flow

1. Look up token in DB (must be unused)
2. If not found or expired: throw 400
3. Validate `newPassword == confirmPassword`
4. Encode new password, update `UserCredential.passwordHash`
5. Mark token as `used = true`
6. Unlock account if locked (reset `failedLoginAttempts` to 0, set `accountLocked = false`)
7. Return success response

---

## Consolidated File Summary

### All New Files (17 total)

| # | File | Part | Purpose |
|---|---|---|---|
| 1 | `config/RedisConfig.java` | 1 | RedisTemplate bean with StringRedisSerializer |
| 2 | `security/service/RedisSessionService.java` | 1 | Redis session CRUD: create, validate, rotate, delete, evict oldest |
| 3 | `security/service/TenantTokenConfigService.java` | 1 | Read tenant config from Redis, fallback to application.yml defaults |
| 4 | `security/dto/LogoutRequest.java` | 1 | Logout DTO (empty — refresh token comes from Authorization header) |
| 5 | `common/util/TokenGenerator.java` | 1+2 | SecureRandom alphanumeric token generation + SHA-256 hashing (shared) |
| 6 | `security/entity/PasswordResetToken.java` | 2 | JPA entity for password reset tokens |
| 7 | `security/repository/PasswordResetTokenRepository.java` | 2 | Repository for password reset tokens |
| 8 | `security/dto/ChangePasswordRequest.java` | 2 | Change password DTO |
| 9 | `security/dto/ForgotPasswordRequest.java` | 2 | Forgot password DTO |
| 10 | `security/dto/ResetPasswordRequest.java` | 2 | Reset password DTO |
| 11 | `security/service/PasswordService.java` | 2 | Password change/reset business logic |
| 12 | `common/notification/NotificationChannel.java` | 2 | Enum: EMAIL, WHATSAPP |
| 13 | `common/notification/NotificationService.java` | 2 | Notification interface |
| 14 | `common/notification/EmailNotificationService.java` | 2 | Email implementation (JavaMailSender) |
| 15 | `common/notification/WhatsAppNotificationService.java` | 2 | WhatsApp stub implementation |
| 16 | `db/migration/V11__Add_Password_Reset_Tokens.sql` | 2 | Flyway migration for password_reset_tokens table |

### All Modified Files (6 total)

| # | File | Changes |
|---|---|---|
| 1 | `pom.xml` | Add `spring-boot-starter-data-redis` + `spring-boot-starter-mail` |
| 2 | `application.yml` | Redis connection, mail SMTP config, default token config, WhatsApp placeholder, password-reset config |
| 3 | `docker-compose.yml` | Add Redis service |
| 4 | `security/service/JwtService.java` | Remove `generateRefreshToken()`, accept dynamic expiry in `generateToken()`, remove hardcoded `refreshExpiration` |
| 5 | `security/service/AuthenticationService.java` | Rewrite login/refresh to use Redis sessions, add logout method |
| 6 | `security/controller/AuthController.java` | Add `POST /logout`, `POST /change-password`, `POST /forgot-password`, `POST /reset-password`. Change refresh to use Redis flow |

### Unchanged Files

- `JwtAuthenticationFilter.java` — JWT still self-validates, no Redis per-request
- `SecurityConfiguration.java` — `/api/auth/**` already covers all new endpoints
- All entities, tenant files, all business modules

---

## Configuration Additions (application.yml)

```yaml
# Redis
spring:
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      timeout: 5000

# Mail
spring:
  mail:
    host: ${MAIL_HOST:smtp.gmail.com}
    port: ${MAIL_PORT:587}
    username: ${MAIL_USERNAME:}
    password: ${MAIL_PASSWORD:}
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true

# App config
app:
  security:
    token:
      default-access-expiry-minutes: 1440        # 24h fallback if Redis config missing
      default-refresh-expiry-minutes: 10080       # 7d fallback
      default-max-concurrent-sessions: 10         # fallback
    password-reset:
      token-expiry-minutes: 15
      token-length: 32
  notification:
    whatsapp:
      enabled: false
      api-url: ${WHATSAPP_API_URL:}
      api-key: ${WHATSAPP_API_KEY:}
```

---

## Out of Scope (Future Enhancements)

- Scheduled cleanup of expired password reset tokens
- Rate limiting on forgot-password endpoint
- Actual WhatsApp provider integration (interface + stub provided, ready to plug in)
- "Logout all sessions" endpoint (trivial to add since session index SET exists)
