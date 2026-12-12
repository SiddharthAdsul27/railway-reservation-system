package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.security.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String VALID_SECRET = "my-super-secret-jwt-key-at-least-32-bytes-long";
    private static final String WRONG_SECRET = "another-totally-different-secret-key-32-bytes";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // Inject @Value fields without starting Spring context (match your field names)
        ReflectionTestUtils.setField(jwtService, "secret", VALID_SECRET);
        ReflectionTestUtils.setField(jwtService, "expiration", 3_600_000L);
    }

    @Test
    void shouldRejectTokenWithWrongSignature() {
        String forgedToken = Jwts.builder()
                .subject("sid@example.com")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(WRONG_SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertFalse(jwtService.isTokenValid(forgedToken));
    }

    @Test
    void shouldRejectExpiredToken() {
        String expiredToken = Jwts.builder()
                .subject("sid@example.com")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(VALID_SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertFalse(jwtService.isTokenValid(expiredToken));
    }
}
