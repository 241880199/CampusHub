package com.campushub.campusbackend.infrustructure.user.security;

import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.service.TokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 基于 JWT 的令牌服务实现。
 */
@Component
public class JwtTokenService implements TokenService {
    private static final int MIN_SECRET_LENGTH = 32;

    private final Key signingKey;
    private final long expirationSeconds;
    private final Set<String> revokedTokens = ConcurrentHashMap.newKeySet();

    public JwtTokenService(
        @Value("${app.security.jwt.secret}") String secret,
        @Value("${app.security.jwt.expiration-seconds:7200}") long expirationSeconds
    ) {
        String safeSecret = Objects.requireNonNull(secret, "jwt secret cannot be null").trim();
        if (safeSecret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalArgumentException("jwt secret length must be at least 32 characters");
        }
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException("jwt expiration-seconds must be greater than 0");
        }

        this.signingKey = Keys.hmacShaKeyFor(safeSecret.getBytes(StandardCharsets.UTF_8));
        this.expirationSeconds = expirationSeconds;
    }

    @Override
    public String issueToken(User user) {
        Objects.requireNonNull(user, "user cannot be null");
        if (user.getStudentId() == null || user.getStudentId().isBlank()) {
            throw new IllegalArgumentException("studentId cannot be blank");
        }

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(expirationSeconds);

        return Jwts.builder()
            .subject(user.getStudentId())
            .claim("userId", user.getUserId())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiry))
            .signWith(signingKey)
            .compact();
    }

    @Override
    public boolean validateToken(String token) {
        String safeToken = requireNonBlank(token);
        if (revokedTokens.contains(safeToken)) {
            return false;
        }

        try {
            Claims claims = Jwts.parser().verifyWith((javax.crypto.SecretKey) signingKey).build()
                .parseSignedClaims(safeToken).getPayload();
            return claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public Long resolveUserId(String token) {
        Claims claims = parseClaims(requireNonBlank(token));
        Object userId = claims.get("userId");
        if (userId instanceof Number number) {
            return number.longValue();
        }
        if (userId instanceof String value && !value.isBlank()) {
            return Long.valueOf(value);
        }
        return null;
    }

    @Override
    public String resolveStudentId(String token) {
        Claims claims = parseClaims(requireNonBlank(token));
        return claims.getSubject();
    }

    @Override
    public void invalidateToken(String token) {
        revokedTokens.add(requireNonBlank(token));
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith((javax.crypto.SecretKey) signingKey).build()
            .parseSignedClaims(token).getPayload();
    }

    private String requireNonBlank(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("token cannot be blank");
        }
        return value.trim();
    }
}