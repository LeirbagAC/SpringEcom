package com.gabriel.SpringEcom.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTests {

    private static final String SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    @Test
    void tokenClaimsReconstructPrincipalAndAuthorities() {
        JwtService jwtService = jwtService(30 * 60 * 1000L, SECRET);
        UserPrincipal principal = new UserPrincipal(42L, "Nome do usuário", "user@example.com", List.of("USER"));

        UserPrincipal extracted = jwtService.extractUserPrincipal(jwtService.generateToken(principal));

        assertEquals(42L, extracted.getUserId());
        assertEquals("Nome do usuário", extracted.getDisplayName());
        assertEquals("user@example.com", extracted.getEmail());
        assertEquals(List.of("USER"), extracted.getRoles());
        assertEquals("ROLE_USER", extracted.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwtService = jwtService(-1000L, SECRET);
        UserPrincipal principal = new UserPrincipal(42L, "Nome", "user@example.com", List.of("USER"));
        String token = jwtService.generateToken(principal);

        assertThrows(JwtException.class, () -> jwtService.extractUserPrincipal(token));
    }

    @Test
    void invalidSignatureIsRejected() {
        JwtService issuer = jwtService(30 * 60 * 1000L, SECRET);
        JwtService verifier = jwtService(
                30 * 60 * 1000L,
                Base64.getEncoder().encodeToString(
                        "abcdef0123456789abcdef0123456789".getBytes(StandardCharsets.UTF_8)));
        UserPrincipal principal = new UserPrincipal(42L, "Nome", "user@example.com", List.of("USER"));
        String token = issuer.generateToken(principal);

        assertThrows(JwtException.class, () -> verifier.extractUserPrincipal(token));
    }

    private JwtService jwtService(long expiration, String secret) {
        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "expiration", expiration);
        ReflectionTestUtils.setField(jwtService, "secret", secret);
        return jwtService;
    }
}
