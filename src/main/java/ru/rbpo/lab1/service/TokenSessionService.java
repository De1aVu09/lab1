package ru.rbpo.lab1.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rbpo.lab1.dto.TokenPairResponse;
import ru.rbpo.lab1.model.SessionStatus;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.model.UserSession;
import ru.rbpo.lab1.repository.UserRepository;
import ru.rbpo.lab1.repository.UserSessionRepository;
import ru.rbpo.lab1.security.InvalidTokenException;
import ru.rbpo.lab1.security.JwtTokenProvider;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Сервис работы с парами JWT-токенов (выдача и обновление) и серверного учёта сессий.
 */
@Service
public class TokenSessionService {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public TokenSessionService(JwtTokenProvider jwtTokenProvider,
                               UserSessionRepository sessionRepository,
                               UserRepository userRepository) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    /**
     * Операция 1: Выдача новой пары токенов (после успешного входа или регистрации).
     */
    @Transactional
    public TokenPairResponse issueTokenPair(User user, String deviceId) {
        String username = user.getEmail();

        // 1. Генерируем пару access и refresh с уникальными jti
        JwtTokenProvider.GeneratedToken access = jwtTokenProvider.generateAccessToken(username);
        JwtTokenProvider.GeneratedToken refresh = jwtTokenProvider.generateRefreshToken(username);

        // 2. Создаём запись серверной сессии со статусом ACTIVE
        UserSession session = new UserSession();
        session.setUsername(username);
        session.setDeviceId(deviceId);
        session.setAccessToken(access.token());
        session.setRefreshToken(refresh.token());
        session.setAccessTokenExpiry(access.expiresAt());
        session.setRefreshTokenExpiry(refresh.expiresAt());
        session.setStatus(SessionStatus.ACTIVE);

        // 3. Сохраняем сессию в БД (если произойдёт ошибка БД, исключение откатит транзакцию)
        sessionRepository.saveAndFlush(session);

        // 4. Возвращаем пару только после успешного сохранения
        return new TokenPairResponse(access.token(), refresh.token());
    }

    /**
     * Операция 2: Обновление пары токенов по действующему refresh-токену.
     * noRollbackFor = InvalidTokenException.class гарантирует, что перевод сессии в REVOKED
     * при повторном использовании сохранится в БД, несмотря на выброс ошибки 401.
     */
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public TokenPairResponse refreshTokenPair(String refreshToken) {
        // 1. Проверяем refresh как JWT (подпись HS256, exp, обязательные claims и type == "refresh")
        Claims claims;
        try {
            claims = jwtTokenProvider.parseAndValidateRefreshToken(refreshToken);
        } catch (JwtException ex) {
            throw new InvalidTokenException("Неверный, просроченный или неподходящий по типу refresh-токен");
        }

        String subject = claims.getSubject();
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);

        // 2. Ищем сессию в БД с пессимистичной блокировкой (защита от одновременных запросов)
        UserSession existingSession = sessionRepository.findByRefreshTokenForUpdate(refreshToken)
                .orElseThrow(() -> new InvalidTokenException("Refresh-сессия не найдена в базе данных"));

        // 3. Проверяем повторное использование ещё не истёкшего refresh со статусом USED
        if (existingSession.getStatus() == SessionStatus.USED) {
            if (existingSession.getRefreshTokenExpiry().isAfter(now)) {
                existingSession.setStatus(SessionStatus.REVOKED);
                sessionRepository.saveAndFlush(existingSession);
            }
            throw new InvalidTokenException("Обнаружено повторное использование refresh-токена. Сессия отозвана (REVOKED)");
        }

        // Если сессия уже отозвана (REVOKED) или не ACTIVE
        if (existingSession.getStatus() != SessionStatus.ACTIVE) {
            throw new InvalidTokenException("Refresh-сессия отозвана или неактивна");
        }

        // Проверяем условие refreshTokenExpiry > now
        if (!existingSession.getRefreshTokenExpiry().isAfter(now)) {
            throw new InvalidTokenException("Срок действия refresh-сессии истёк");
        }

        // Проверяем соответствие sub владельцу записи в БД
        if (!existingSession.getUsername().equals(subject)) {
            throw new InvalidTokenException("Владелец токена не соответствует владельцу сессии");
        }

        // Проверяем существование и допустимое состояние пользователя
        User user = userRepository.findByEmail(subject)
                .orElseThrow(() -> new InvalidTokenException("Пользователь не найден"));

        if (!user.isEnabled() || !user.isAccountNonLocked()) {
            throw new InvalidTokenException("Учётная запись пользователя отключена или заблокирована");
        }

        // 4. Переводим прежнюю сессию в статус USED
        existingSession.setStatus(SessionStatus.USED);
        sessionRepository.saveAndFlush(existingSession);

        // 5. Создаём новую пару и новую сессию ACTIVE с тем же пользователем и deviceId
        JwtTokenProvider.GeneratedToken newAccess = jwtTokenProvider.generateAccessToken(user.getEmail());
        JwtTokenProvider.GeneratedToken newRefresh = jwtTokenProvider.generateRefreshToken(user.getEmail());

        UserSession newSession = new UserSession();
        newSession.setUsername(user.getEmail());
        newSession.setDeviceId(existingSession.getDeviceId());
        newSession.setAccessToken(newAccess.token());
        newSession.setRefreshToken(newRefresh.token());
        newSession.setAccessTokenExpiry(newAccess.expiresAt());
        newSession.setRefreshTokenExpiry(newRefresh.expiresAt());
        newSession.setStatus(SessionStatus.ACTIVE);

        sessionRepository.saveAndFlush(newSession);

        // 6. Возвращаем новую пару токенов
        return new TokenPairResponse(newAccess.token(), newRefresh.token());
    }
}
