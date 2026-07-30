package cz.qplay.api.security;

import cz.qplay.api.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Vytváří a ověřuje krátkodobé access-token JWT (identita = UUID hráče).
 * Token se posílá klientovi jako httpOnly cookie (viz {@code AuthController}),
 * ne v response body - snižuje riziko XSS krádeže tokenu na frontend straně.
 */
@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        byte[] bytes = properties.secret().getBytes(StandardCharsets.UTF_8);
        this.key = Keys.hmacShaKeyFor(padTo256Bits(bytes));
    }

    public String generateAccessToken(String playerUuid, String nick, String sessionId, List<String> authorities) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(properties.accessTokenTtlMinutes() * 60);
        return Jwts.builder()
                .subject(playerUuid)
                .claim("nick", nick)
                .claim("sid", sessionId)
                .claim("roles", authorities)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                // jjwt 0.12+: algoritmus (HS256) se odvodí automaticky z délky klíče
                .signWith(key)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long accessTokenTtlSeconds() {
        return properties.accessTokenTtlMinutes() * 60;
    }

    /** HMAC-SHA256 vyžaduje klíč o délce alespoň 256 bitů (32 bajtů). */
    private byte[] padTo256Bits(byte[] input) {
        if (input.length >= 32) {
            return input;
        }
        byte[] padded = new byte[32];
        System.arraycopy(input, 0, padded, 0, input.length);
        return padded;
    }
}
