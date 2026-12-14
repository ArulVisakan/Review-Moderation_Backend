package com.reviewmoderation.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/** Generates and validates signed ACCESS and REFRESH JWTs. */
@Service
public class JwtService {

    public static final String TYPE_ACCESS = "ACCESS";
    public static final String TYPE_REFRESH = "REFRESH";

    private final SecretKey secretKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String base64Secret,
            @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        byte[] raw = Decoders.BASE64.decode(base64Secret);
        if (raw.length < 32) {
            throw new IllegalArgumentException("JWT secret must decode to at least 32 bytes");
        }
        this.secretKey = Keys.hmacShaKeyFor(raw);
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(UserPrincipal principal) {
        return generateToken(principal, TYPE_ACCESS, accessExpirationMs);
    }

    public String generateRefreshToken(UserPrincipal principal) {
        return generateToken(principal, TYPE_REFRESH, refreshExpirationMs);
    }

    private String generateToken(UserPrincipal principal, String type, long lifetimeMs) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(Map.of(
                        "type", type,
                        "userId", principal.getId(),
                        "role", principal.getUser().getRole().name()))
                .subject(principal.getUsername())
                .issuedAt(new Date(now))
                .expiration(new Date(now + lifetimeMs))
                .signWith(secretKey)
                .compact();
    }

    public String extractEmail(String token) {
        return parse(token).getSubject();
    }

    public String extractRole(String token) {
        return parse(token).get("role", String.class);
    }

    public boolean isTokenValid(String token, UserDetails user, String expectedType) {
        Claims claims = parse(token);
        return user.getUsername().equalsIgnoreCase(claims.getSubject())
                && expectedType.equals(claims.get("type", String.class))
                && claims.getExpiration() != null
                && claims.getExpiration().after(new Date());
    }

    public long getAccessExpirationSeconds() {
        return accessExpirationMs / 1000;
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
