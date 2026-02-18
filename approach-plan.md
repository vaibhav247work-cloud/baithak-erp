# Approach Plan: Change Password & Forgot Password Features

## Scope

Three new endpoints in `AuthController`:

| Endpoint | Auth | Purpose |
|---|---|---|
| `POST /api/auth/change-password` | Authenticated (any role) | Logged-in user changes own password |
| `POST /api/auth/forgot-password` | Public | Request alphanumeric reset token sent via Email + WhatsApp |
| `POST /api/auth/reset-password` | Public | Submit token + new password to reset |

All three paths already match the existing `/api/auth/**` permitAll rule in `SecurityConfiguration`, so no security config changes needed. Authentication enforcement for change-password will use `@AuthenticationPrincipal User currentUser` (established pattern from the `register` endpoint).

---

## New Files (12 files)

### 1. Entity + Repository (2 files)

- **`security/entity/PasswordResetToken.java`** - JPA entity in `password_reset_tokens` table
  - Fields: `id` (PK), `token` (unique, indexed), `user` (ManyToOne to User), `expiresAt`, `used` (boolean), `createdAt`
  - Token: 32-char cryptographic alphanumeric string (e.g., `Xk9mP2qRvT3nL8bW...`)
  - Expiry: 15 minutes

- **`security/repository/PasswordResetTokenRepository.java`**
  - `findByTokenAndUsedFalse(String token)` - find valid unused token
  - `deleteByExpiresAtBefore(LocalDateTime now)` - cleanup expired tokens

### 2. DTOs (3 files)

- **`security/dto/ChangePasswordRequest.java`**
  ```
  record { currentPassword, newPassword, confirmPassword }
  ```
  Validation: all `@NotBlank`, `newPassword` `@Size(min=8)`, custom validation for confirmPassword match

- **`security/dto/ForgotPasswordRequest.java`**
  ```
  record { email }
  ```

- **`security/dto/ResetPasswordRequest.java`**
  ```
  record { token, newPassword, confirmPassword }
  ```

### 3. Notification Abstraction (4 files)

- **`common/notification/NotificationChannel.java`** - enum: `EMAIL`, `WHATSAPP`

- **`common/notification/NotificationService.java`** - interface
  ```java
  void sendPasswordResetToken(String recipient, String token, NotificationChannel channel);
  ```

- **`common/notification/EmailNotificationService.java`** - implementation using `JavaMailSender`
  - Sends formatted email with the reset token
  - Configured via `application.yml` SMTP settings

- **`common/notification/WhatsAppNotificationService.java`** - stub implementation
  - Logs a warning that WhatsApp provider is not configured
  - Provides clear TODO/interface for plugging in Twilio, MSG91, Gupshup, etc.

### 4. Flyway Migration (1 file)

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

### 5. Service (1 new file)

- **`security/service/PasswordService.java`** - keeps AuthenticationService focused
  - `changePassword(User currentUser, ChangePasswordRequest request)` - verifies current password, updates credential
  - `forgotPassword(ForgotPasswordRequest request)` - generates token, persists, sends via email + WhatsApp
  - `resetPassword(ResetPasswordRequest request)` - validates token, resets password, marks token used
  - Token generation: `SecureRandom` producing 32-char alphanumeric string

---

## Modified Files (4 files)

1. **`pom.xml`** - Add `spring-boot-starter-mail` dependency
2. **`application.yml`** - Add mail SMTP config section + WhatsApp placeholder config + `app.security.password-reset.token-expiry-minutes: 15`
3. **`security/controller/AuthController.java`** - Add 3 new endpoint methods delegating to `PasswordService`
4. **`common/exception/GlobalExceptionHandler.java`** - Add handler for `ExpiredTokenException` or similar if needed (or reuse `BusinessException`)

---

## Business Logic Details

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
7. Send token via WhatsApp (using `WhatsAppNotificationService` - stub logs for now)
8. Return `ApiResponse.success("If the email exists, a reset token has been sent")`

### Reset Password Flow

1. Look up token in DB (must be unused)
2. If not found or expired: throw 400
3. Validate `newPassword == confirmPassword`
4. Encode new password, update `UserCredential.passwordHash`
5. Mark token as `used = true`
6. Optionally: unlock account if it was locked (reset `failedLoginAttempts` to 0, set `accountLocked = false`)
7. Return success response

---

## Configuration Additions (application.yml)

```yaml
spring:
  mail:
    host: ${MAIL_HOST:smtp.gmail.com}
    port: ${MAIL_PORT:587}
    username: ${MAIL_USERNAME:}
    password: ${MAIL_PASSWORD:}
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true

app:
  security:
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

- Scheduled cleanup of expired tokens
- Rate limiting on forgot-password endpoint
- Actual WhatsApp provider integration (interface + stub provided, ready to plug in)
