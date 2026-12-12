package ru.rbpo.lab1.model;

/**
 * Статус серверной сессии для пары JWT-токенов (Access + Refresh).
 */
public enum SessionStatus {
    ACTIVE,  // refresh-токен ещё не использован и не отозван
    USED,    // refresh-токен успешно применён для обновления пары
    REVOKED  // refresh-токен отозван (например, при попытке повторного использования)
}
