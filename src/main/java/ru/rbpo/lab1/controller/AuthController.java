package ru.rbpo.lab1.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.dto.LoginRequest;
import ru.rbpo.lab1.dto.RefreshRequest;
import ru.rbpo.lab1.dto.RegisterRequest;
import ru.rbpo.lab1.dto.TokenPairResponse;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.service.TokenSessionService;
import ru.rbpo.lab1.service.UserService;

import java.util.Map;

@RestController
@RequestMapping({"/auth", "/api/auth"})
public class AuthController {

    private final UserService userService;
    private final TokenSessionService tokenSessionService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserService userService,
                          TokenSessionService tokenSessionService,
                          AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.tokenSessionService = tokenSessionService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Вход пользователя по email и паролю.
     * Возвращает 200 OK и пару { "accessToken": "...", "refreshToken": "..." }.
     */
    @PostMapping("/login")
    public TokenPairResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userService.getByEmail(authentication.getName());
        return tokenSessionService.issueTokenPair(user, request.getDeviceId());
    }

    /**
     * Самостоятельная регистрация пользователя с выдачей пары токенов.
     * Возвращает 201 Created и пару { "accessToken": "...", "refreshToken": "..." }.
     * Аннотация @Transactional гарантирует, что при ошибке сохранения сессии в БД
     * создание пользователя также откатится.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public TokenPairResponse register(@Valid @RequestBody RegisterRequest request) {
        User createdUser = userService.register(request);
        return tokenSessionService.issueTokenPair(createdUser, null);
    }

    /**
     * Обновление пары токенов по действующему refresh-токену.
     * Возвращает 200 OK и новую пару { "accessToken": "...", "refreshToken": "..." }.
     */
    @PostMapping("/refresh")
    public TokenPairResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return tokenSessionService.refreshTokenPair(request.getRefreshToken());
    }

    /**
     * Проверка текущего авторизованного пользователя по Bearer Access-токену.
     */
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
