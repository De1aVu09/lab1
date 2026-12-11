package ru.rbpo.lab1.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.dto.RegisterRequest;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.service.UserService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Публичный эндпоинт для самостоятельной регистрации (выдаёт только роль VOLUNTEER)
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public User register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    // Эндпоинт для явного получения CSRF-токена и установки cookie XSRF-TOKEN
    @GetMapping("/csrf")
    public Map<String, String> getCsrfToken(CsrfToken csrfToken) {
        return Map.of(
                "headerName", csrfToken.getHeaderName(),
                "parameterName", csrfToken.getParameterName(),
                "token", csrfToken.getToken()
        );
    }

    // Проверка текущего авторизованного пользователя и его прав
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(Authentication authentication) {
        User currentUser = userService.getByEmail(authentication.getName());
        return Map.of(
                "id", currentUser.getId(),
                "fullName", currentUser.getFullName(),
                "email", currentUser.getEmail(),
                "role", currentUser.getRole(),
                "enabled", currentUser.isEnabled(),
                "accountNonLocked", currentUser.isAccountNonLocked()
        );
    }
}
