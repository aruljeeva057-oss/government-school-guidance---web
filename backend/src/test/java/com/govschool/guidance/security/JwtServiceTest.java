package com.govschool.guidance.security;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private static final String SECRET = "this-is-a-test-secret-with-more-than-32-chars";

    @Test
    void generatedTokenCanBeParsed() {
        JwtService jwt = new JwtService(SECRET, 5);
        String token = jwt.generate("admin", "ADMIN");
        var claims = jwt.parse(token);
        assertEquals("admin", claims.getSubject());
        assertEquals("ADMIN", claims.get("role", String.class));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String token = new JwtService("another-secret-another-secret-123456", 5).generate("admin", "ADMIN");
        JwtService jwt = new JwtService(SECRET, 5);
        assertThrows(JwtException.class, () -> jwt.parse(token));
    }

    @Test
    void shortSecretIsRejected() {
        assertThrows(IllegalStateException.class, () -> new JwtService("short", 5));
    }
}
