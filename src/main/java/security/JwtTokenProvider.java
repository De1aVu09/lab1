package ru.rbpo.lab1.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Компонент для генерации и валидации JWT (Access и Refresh) с подписью HS256.
 */
@Component
public class JwtTokenProvider {

    public static final String CLAIM_TYPE = "type";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final SecretKey secretKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    /**
     * Вспомогательная структура, возвращающая сам токен и его точное время истечения (exp).
     */
    public record GeneratedToken(String token, Instant expiresAt) {
    }

    /**
     * Генерация нового Access-токена с уникальным jti и type = "access".
     */
    public GeneratedToken generateAccessToken(String username) {
        return generateToken(username, TYPE_ACCESS, accessExpirationMs);
    }

    /**
     * Генерация нового Refresh-токена с уникальным jti и type = "refresh".
     */
    public GeneratedToken generateRefreshToken(String username) {
        return generateToken(username, TYPE_REFRESH, refreshExpirationMs);
    }

    private GeneratedToken generateToken(String username, String tokenType, long expirationMs) {
        // Усекаем до секунд, чтобы время в БД точно совпадало с claim "exp" в JWT
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expiry = now.plusMillis(expirationMs).truncatedTo(ChronoUnit.SECONDS);

        String token = Jwts.builder()
                .id(UUID.randomUUID().toString()) // уникальный jti при каждой выдаче
                .subject(username)                  // sub (email пользователя)
                .claim(CLAIM_TYPE, tokenType)       // type: "access" или "refresh"
                .issuedAt(Date.from(now))           // iat
                .expiration(Date.from(expiry))      // exp
                .signWith(secretKey, Jwts.SIG.HS256) // подпись HS256
                .compact();

        return new GeneratedToken(token, expiry);
    }

    /**
     * Проверка Access-токена: подпись HS256, срок действия, наличие обязательных claims и type == "access".
     */
    public Claims parseAndValidateAccessToken(String token) {
        return parseAndValidateToken(token, TYPE_ACCESS);
    }

    /**
     * Проверка Refresh-токена: подпись HS256, срок действия, наличие обязательных claims и type == "refresh".
     */
    public Claims parseAndValidateRefreshToken(String token) {
        return parseAndValidateToken(token, TYPE_REFRESH);
    }

    private Claims parseAndValidateToken(String token, String expectedType) {
        if (token == null || token.isBlank()) {
            throw new JwtException("Токен отсутствует");
        }

        // Jwts.parser() автоматически проверяет подпись HS256 и срок действия (exp)
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        // Проверяем наличие всех обязательных claims: sub, jti, iat, exp, type
        String subject = claims.getSubject();
        String jti = claims.getId();
        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();
        String actualType = claims.get(CLAIM_TYPE, String.class);

        if (subject == null || subject.isBlank()
                || jti == null || jti.isBlank()
                || issuedAt == null
                || expiration == null
                || actualType == null || actualType.isBlank()) {
            throw new JwtException("В токене отсутствуют обязательные claims");
        }

        // Проверяем соответствие типа токена (access не пройдёт как refresh, а refresh как access)
        if (!expectedType.equals(actualType)) {
            throw new JwtException("Неверный тип токена: ожидался " + expectedType + ", получен " + actualType);
        }

        return claims;
    }
}
