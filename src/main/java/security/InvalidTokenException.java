package ru.rbpo.lab1.security;

/**
 * Исключение, выбрасываемое при невалидном, просроченном, использованном или отозванном JWT-токене.
 * В GlobalExceptionHandler обрабатывается как HTTP 401 Unauthorized.
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
