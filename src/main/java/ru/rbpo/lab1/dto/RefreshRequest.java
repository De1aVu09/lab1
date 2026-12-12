package ru.rbpo.lab1.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Тело запроса для обновления пары токенов (POST /auth/refresh).
 */
public class RefreshRequest {

    @NotBlank(message = "Поле refreshToken обязательно для заполнения")
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
