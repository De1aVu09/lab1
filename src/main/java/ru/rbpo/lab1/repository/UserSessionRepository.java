package ru.rbpo.lab1.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.rbpo.lab1.model.UserSession;

import java.util.Optional;
import java.util.UUID;

/**
 * Репозиторий для работы с серверными сессиями JWT в таблице user_sessions.
 */
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

    // Поиск сессии по строке refresh-токена
    Optional<UserSession> findByRefreshToken(String refreshToken);

    // Поиск сессии с блокировкой строки в БД (SELECT ... FOR UPDATE),
    // чтобы при двух одновременных запросах с одним refresh-токеном только один мог выполнить обмен
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM UserSession s WHERE s.refreshToken = :refreshToken")
    Optional<UserSession> findByRefreshTokenForUpdate(@Param("refreshToken") String refreshToken);
}
