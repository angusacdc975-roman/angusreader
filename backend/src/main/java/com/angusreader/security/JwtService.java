package com.angusreader.security;

import com.angusreader.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/**
 * Формат токена збігається з Node-версією (HS256, claim "id", термін 7 днів),
 * тому токени, видані старим бекендом, продовжують працювати з тим самим JWT_SECRET.
 */
@Service
public class JwtService {

    private static final String CLAIM_ID = "id";

    private final SecretKey key;
    private final Duration ttl;

    public JwtService(AppProperties props) {
        // WeakKeyException при старті, якщо секрет коротший за 32 байти
        this.key = Keys.hmacShaKeyFor(props.jwt().secret().getBytes(StandardCharsets.UTF_8));
        this.ttl = Duration.ofDays(props.jwt().expirationDays());
    }

    public String generateToken(String userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .claim(CLAIM_ID, userId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** @return id користувача або empty, якщо токен недійсний/протермінований */
    public Optional<String> extractUserId(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            return Optional.ofNullable(claims.get(CLAIM_ID, String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
