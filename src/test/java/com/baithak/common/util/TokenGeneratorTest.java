package com.baithak.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TokenGenerator utility.
 */
class TokenGeneratorTest {

    @ParameterizedTest
    @ValueSource(ints = {8, 16, 32, 64, 128})
    @DisplayName("generateAlphanumeric: produces token of exact requested length")
    void generateAlphanumeric_correctLength(int length) {
        String token = TokenGenerator.generateAlphanumeric(length);
        assertEquals(length, token.length());
    }

    @Test
    @DisplayName("generateAlphanumeric: contains only alphanumeric characters")
    void generateAlphanumeric_onlyAlphanumeric() {
        String token = TokenGenerator.generateAlphanumeric(1000);
        assertTrue(token.matches("[A-Za-z0-9]+"),
                "Token should only contain alphanumeric characters");
    }

    @Test
    @DisplayName("generateAlphanumeric: produces unique tokens")
    void generateAlphanumeric_unique() {
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            tokens.add(TokenGenerator.generateAlphanumeric(32));
        }
        assertEquals(100, tokens.size(), "All 100 tokens should be unique");
    }

    @Test
    @DisplayName("sha256: produces consistent 64-char hex hash")
    void sha256_consistentHash() {
        String input = "hello world";
        String hash1 = TokenGenerator.sha256(input);
        String hash2 = TokenGenerator.sha256(input);

        assertEquals(hash1, hash2, "Same input should produce same hash");
        assertEquals(64, hash1.length(), "SHA-256 hex should be 64 chars");
        assertTrue(hash1.matches("[0-9a-f]+"), "Hash should be lowercase hex");
    }

    @Test
    @DisplayName("sha256: different inputs produce different hashes")
    void sha256_differentInputs() {
        String hash1 = TokenGenerator.sha256("input1");
        String hash2 = TokenGenerator.sha256("input2");

        assertNotEquals(hash1, hash2, "Different inputs should produce different hashes");
    }

    @Test
    @DisplayName("sha256: known vector")
    void sha256_knownVector() {
        // SHA-256 of empty string is well-known
        String hash = TokenGenerator.sha256("");
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", hash);
    }
}
