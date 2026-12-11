package ru.rbpo.lab1.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Включаем поддержку аннотаций @PreAuthorize на контроллерах
public class SecurityConfig {

    // Бин шифрования паролей алгоритмом BCrypt (с солью)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Обработчик CSRF-токенов для корректной работы с REST API и HTTP-клиентами
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName(null);

        http
                // 1. Включаем CSRF-защиту с хранением токена в cookie XSRF-TOKEN (для заголовка X-XSRF-TOKEN)
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(requestHandler)
                        // Разрешаем публичную регистрацию без предварительного получения CSRF-токена
                        .ignoringRequestMatchers("/api/auth/register")
                )
                // 2. Разграничение доступа к URL-маршрутам
                .authorizeHttpRequests(auth -> auth
                        // Регистрация и получение CSRF-токена открыты для всех
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        // Все остальные запросы требуют аутентификации
                        .anyRequest().authenticated()
                )
                // 3. Включаем HTTP Basic аутентификацию
                .httpBasic(Customizer.withDefaults())
                // 4. Безопасные и понятные JSON-ответы при ошибках 401 и 403 без утечки стека вызовов
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Требуется аутентификация или учётная запись недоступна\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Доступ запрещён: недостаточно прав или отсутствует корректный CSRF-токен\"}");
                        })
                );

        return http.build();
    }
}
