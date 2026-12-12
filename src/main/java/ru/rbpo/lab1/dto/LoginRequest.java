package ru.rbpo.lab1.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Тело запроса для входа в систему (POST /auth/login).
 */
public class LoginRequest {

    @NotBlank(message = "Email (логин) обязателен для заполнения")
    private String email;

    @NotBlank(message = "Пароль обязателен для заполнения")
    private String password;

    // Необязательная метка устройства/клиента
    private String deviceId;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
}
