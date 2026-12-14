package com.reviewmoderation.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    @Test
    void rejectsShortSecret() {
        String shortSecret = Base64.getEncoder().encodeToString("too-short".getBytes());
        assertThrows(IllegalArgumentException.class, () -> new JwtService(shortSecret, 60_000, 120_000));
    }

    @Test
    void generatesAndValidatesAccessAndRefreshTokensSeparately() {
        JwtService jwtService = new JwtService(SECRET, 60_000, 120_000);
        User user = new User("Asha", "asha@test.com", "hash", UserRole.USER);
        user.setId("user-1");
        UserPrincipal principal = new UserPrincipal(user);

        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);

        assertEquals("asha@test.com", jwtService.extractEmail(accessToken));
        assertEquals("USER", jwtService.extractRole(accessToken));
        assertTrue(jwtService.isTokenValid(accessToken, principal, JwtService.TYPE_ACCESS));
        assertFalse(jwtService.isTokenValid(accessToken, principal, JwtService.TYPE_REFRESH));

        assertTrue(jwtService.isTokenValid(refreshToken, principal, JwtService.TYPE_REFRESH));
        assertFalse(jwtService.isTokenValid(refreshToken, principal, JwtService.TYPE_ACCESS));
    }
}
