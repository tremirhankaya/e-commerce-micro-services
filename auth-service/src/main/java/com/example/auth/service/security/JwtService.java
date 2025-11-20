// src/main/java/com/example/auth/service/security/JwtService.java
package com.example.auth.service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.security.PrivateKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {
    private final PrivateKey privateKey;
    private final String issuer;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public JwtService() {
        String keyPath = env("JWT_PRIVATE_KEY_PEM_PATH");
        this.privateKey = PemLoader.loadPrivate(Paths.get(keyPath));
        this.issuer = env("JWT_ISSUER");
        this.accessTtl = Duration.ofMinutes(Long.parseLong(env("JWT_ACCESS_MIN")));
        this.refreshTtl = Duration.ofMinutes(Long.parseLong(env("JWT_REFRESH_MIN")));
    }

    public String accessToken(String subject, List<String> roles) {
        return generateAccessToken(subject, roles, Map.of());
    }
    public String refreshToken(String subject) {
        return generateRefreshToken(subject);
    }

    public String generateAccessToken(String subject, List<String> roles, Map<String, Object> extraClaims) {
        Instant now = Instant.now();
        Instant exp = now.plus(accessTtl);
        var builder = Jwts.builder()
                .setSubject(subject)
                .setIssuer(issuer)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(privateKey, SignatureAlgorithm.RS256);
        if (roles != null) builder.claim("roles", roles);
        if (extraClaims != null && !extraClaims.isEmpty()) extraClaims.forEach(builder::claim);
        return builder.compact();
    }

    public String generateAccessToken(String subject, List<String> roles) {
        return generateAccessToken(subject, roles, Map.of());
    }

    public String generateRefreshToken(String subject) {
        Instant now = Instant.now();
        Instant exp = now.plus(refreshTtl);
        return Jwts.builder()
                .setSubject(subject)
                .setIssuer(issuer)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .claim("typ", "refresh")
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    public Claims parseUnsigned(String token) {
        return Jwts.parserBuilder()
                .build()
                .parseClaimsJwt(JwtUtils.toUnsigned(token))
                .getBody();
    }

    public boolean isExpired(String token) {
        try {
            var claims = Jwts.parserBuilder()
                    .build()
                    .parseClaimsJwt(JwtUtils.toUnsigned(token))
                    .getBody();
            return claims.getExpiration() == null || claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    private static String env(String key) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) throw new IllegalStateException(key + " env missing");
        return v;
    }
}