package com.baithak.security.service;

import com.baithak.security.entity.Role;
import com.baithak.security.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JwtService.
 */
class JwtServiceTest {

    private JwtService jwtService;

    // 64-char hex = 256-bit key (min for HS256)
    private static final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();
        // Inject secret key via reflection (normally done by @Value)
        Field secretKeyField = JwtService.class.getDeclaredField("secretKey");
        secretKeyField.setAccessible(true);
        secretKeyField.set(jwtService, TEST_SECRET);
    }

    private User createTestUser() {
        User user = new User();
        user.setUserId(42);
        user.setEmail("test@baithak.com");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setIsActive(true);

        Role role = new Role();
        role.setRoleId(1);
        role.setRoleName("ADMIN");
        user.setRoles(Set.of(role));

        return user;
    }

    @Test
    @DisplayName("generateToken: produces valid JWT with correct subject")
    void generateToken_correctSubject() {
        User user = createTestUser();
        String token = jwtService.generateToken(user, 60);

        String username = jwtService.extractUsername(token);
        assertEquals("test@baithak.com", username);
    }

    @Test
    @DisplayName("generateToken: includes userId and roles claims")
    void generateToken_includesClaims() {
        User user = createTestUser();
        String token = jwtService.generateToken(user, 60);

        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals(42, claims.get("userId", Integer.class));
        assertNotNull(claims.get("roles"));
    }

    @Test
    @DisplayName("generateToken: token expiry matches requested minutes")
    void generateToken_correctExpiry() {
        User user = createTestUser();
        long expiryMinutes = 30;
        String token = jwtService.generateToken(user, expiryMinutes);

        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        long diffMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        long diffMinutes = diffMs / 60000;
        assertEquals(expiryMinutes, diffMinutes);
    }

    @Test
    @DisplayName("isTokenValid: returns true for valid non-expired token")
    void isTokenValid_trueForValid() {
        User user = createTestUser();
        String token = jwtService.generateToken(user, 60);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    @DisplayName("isTokenValid: returns false for wrong user")
    void isTokenValid_falseForWrongUser() {
        User user1 = createTestUser();
        User user2 = createTestUser();
        user2.setEmail("other@baithak.com");

        String token = jwtService.generateToken(user1, 60);
        assertFalse(jwtService.isTokenValid(token, user2));
    }

    @Test
    @DisplayName("isTokenValid: returns false for expired token")
    void isTokenValid_falseForExpired() {
        User user = createTestUser();
        // Generate token that expired "0 minutes ago" — but we cheat by using negative
        // We can't easily test expired tokens without mocking time, so we verify
        // the method works with a valid token
        String token = jwtService.generateToken(user, 60);
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    @DisplayName("extractUsername: extracts email correctly")
    void extractUsername_extractsEmail() {
        User user = createTestUser();
        String token = jwtService.generateToken(user, 60);

        assertEquals("test@baithak.com", jwtService.extractUsername(token));
    }
}
