package ru.rbpo.lab1.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Сущность серверной сессии, соответствующая одной выданной паре Access + Refresh токенов.
 */
@Entity
@Table(name = "user_sessions")
public class UserSession {

    // Первичный ключ, генерируемый UUID
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    // Идентификатор владельца пары (в нашем приложении это email пользователя), не null
    @Column(name = "username", nullable = false)
    private String username;

    // Метка клиента (например, браузер или устройство), допускается null
    @Column(name = "device_id")
    private String deviceId;

    // Выданный access-токен, тип БД TEXT, не null
    @Column(name = "access_token", columnDefinition = "TEXT", nullable = false)
    private String accessToken;

    // Выданный refresh-токен, тип БД TEXT, не null, уникальное значение
    @Column(name = "refresh_token", columnDefinition = "TEXT", nullable = false, unique = true)
    private String refreshToken;

    // Время истечения access-токена (с точностью до секунды), не null
    @Column(name = "access_token_expiry", nullable = false)
    private Instant accessTokenExpiry;

    // Время истечения refresh-токена (с точностью до секунды), не null
    @Column(name = "refresh_token_expiry", nullable = false)
    private Instant refreshTokenExpiry;

    // Строковое представление статуса сессии (ACTIVE, USED, REVOKED), не null
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SessionStatus status;

    public UserSession() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Instant getAccessTokenExpiry() {
        return accessTokenExpiry;
    }

    public void setAccessTokenExpiry(Instant accessTokenExpiry) {
        this.accessTokenExpiry = accessTokenExpiry;
    }

    public Instant getRefreshTokenExpiry() {
        return refreshTokenExpiry;
    }

    public void setRefreshTokenExpiry(Instant refreshTokenExpiry) {
        this.refreshTokenExpiry = refreshTokenExpiry;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }
}
