# Лабораторная работа №5: JWT Access/Refresh и управление сессиями

* **Студент:** Лаврентьев Тимофей, группа БАС2402
* **Вариант 17:** «Волонтёрская помощь» (Волонтёрские акции)
* **Стек:** Java 17, Spring Boot 4.2.0, Spring Security, Spring Data JPA, PostgreSQL, JJWT (HS256)

---

## 1. Реализованные механизмы JWT и управления сессиями

1. **Серверная таблица сессий (`user_sessions`) и модель данных:**
   * Перечисление статусов сессии `SessionStatus`: `ACTIVE`, `USED`, `REVOKED`.
   * JPA-сущность `UserSession` (поля: `id` UUID, `username`, `device_id`, `access_token`, `refresh_token`, `access_token_expiry`, `refresh_token_expiry`, `status`).
   * Репозиторий `UserSessionRepository` с пессимистичной блокировкой (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) для защиты от гонки при одновременных запросах обновления токенов.
   * Сервисной роли PostgreSQL `volunteer_user` выданы минимально необходимые права (`SELECT, INSERT, UPDATE`) на таблицу `user_sessions`.
2. **Генерация и валидация JWT (`JwtTokenProvider`):**
   * Подпись токенов по алгоритму **HS256**.
   * Раздельная генерация и проверка `access`- и `refresh`-токенов с уникальным идентификатором `jti` при каждой выдаче.
   * Обязательная проверка подписи, срока действия (`exp` с точностью до секунды), наличия всех обязательных claims (`sub`, `jti`, `iat`, `exp`, `type`) и строгого соответствия значения `type`.
3. **Stateless-аутентификация (`JwtAuthenticationFilter`, `SecurityConfig`):**
   * Сессии переведены в режим `SessionCreationPolicy.STATELESS`.
   * Доступ к защищённым эндпоинтам выполняется по заголовку `Authorization: Bearer <accessToken>`. Попытка передать `refreshToken` на защищённые маршруты отклоняется со статусом `401 Unauthorized`.
4. **Выдача, ротация и отзыв токенов (`TokenSessionService`, `AuthController`):**
   * `POST /auth/login` (`200 OK`) — вход по email и паролю с выдачей пары `{ "accessToken", "refreshToken" }` и сохранением сессии со статусом `ACTIVE`.
   * `POST /auth/register` (`201 Created`) — регистрация нового волонтёра и выдача пары токенов в единой транзакции (`@Transactional`).
   * `POST /auth/refresh` (`200 OK`) — обмен действующего `refreshToken` на новую пару токенов с переводом прежней сессии в `USED` и созданием новой сессии `ACTIVE`.
   * **Защита от повторного использования:** при попытке повторно отправить ещё не истёкший `refreshToken` со статусом `USED` сервер переводит запись в статус `REVOKED` и возвращает `401 Unauthorized`.

---

## 2. Стартовые учётные записи (создаются автоматически в `DataInitializer`)

| Роль | Email (логин) | Пароль |
| :--- | :--- | :--- |
| `ADMIN` | `admin@volunteer.ru` | `Admin123!` |
| `COORDINATOR` | `coord@volunteer.ru` | `Coord123!` |
| `COORDINATOR` | `coord2@volunteer.ru` | `Coord123!` |

---

## 3. Переменные окружения и тестирование

* **Переменные окружения:** `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (ключ HS256 длиной не менее 32 байт).
* **Коллекция запросов:** примеры HTTP-запросов для проверки входа, регистрации, доступа по Bearer-токену, обновления пары и отзыва при повторном использовании `refreshToken` находятся в файле `test-requests.http`.
