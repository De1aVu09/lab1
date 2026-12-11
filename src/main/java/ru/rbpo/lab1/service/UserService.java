package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.dto.RegisterRequest;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.repository.UserRepository;
import ru.rbpo.lab1.repository.VolunteerCampaignRepository;

import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private static final Set<String> ALLOWED_ROLES = Set.of("VOLUNTEER", "COORDINATOR", "ADMIN");

    private final UserRepository userRepo;
    private final VolunteerCampaignRepository campaignRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepo,
                       VolunteerCampaignRepository campaignRepo,
                       PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.campaignRepo = campaignRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAll() {
        return userRepo.findAll();
    }

    public User getById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    public User getByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    // Публичная регистрация нового пользователя (всегда с базовой ролью VOLUNTEER)
    @Transactional
    public User register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepo.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Пользователь с таким email уже зарегистрирован");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        // Сохраняем в базу ТОЛЬКО BCrypt-хеш пароля
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // Принудительно назначаем минимальную роль без повышенных привилегий
        user.setRole("VOLUNTEER");
        user.setEnabled(true);
        user.setAccountNonLocked(true);

        return userRepo.save(user);
    }

    // Создание пользователя администратором (например, для создания COORDINATOR)
    @Transactional
    public User create(User user) {
        if (user.getEmail() == null || userRepo.existsByEmail(user.getEmail().trim().toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email не указан или уже занят");
        }
        if (user.getRole() == null || !ALLOWED_ROLES.contains(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Роль должна быть VOLUNTEER, COORDINATOR или ADMIN");
        }
        validateRawPassword(user.getPassword());

        user.setId(null);
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepo.save(user);
    }

    @Transactional
    public User update(Long id, User patch) {
        User existing = getById(id);
        if (patch.getFullName() != null && !patch.getFullName().isBlank()) {
            existing.setFullName(patch.getFullName().trim());
        }
        if (patch.getEmail() != null && !patch.getEmail().isBlank()) {
            String newEmail = patch.getEmail().trim().toLowerCase();
            if (!newEmail.equals(existing.getEmail()) && userRepo.existsByEmail(newEmail)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Этот email уже занят");
            }
            existing.setEmail(newEmail);
        }
        if (patch.getPassword() != null && !patch.getPassword().isBlank()) {
            validateRawPassword(patch.getPassword());
            existing.setPassword(passwordEncoder.encode(patch.getPassword()));
        }
        return userRepo.save(existing);
    }

    // Смена роли пользователя (доступно только ADMIN)
    @Transactional
    public User changeRole(Long id, String role) {
        if (role == null || !ALLOWED_ROLES.contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недопустимая роль. Разрешены: VOLUNTEER, COORDINATOR, ADMIN");
        }
        User existing = getById(id);
        existing.setRole(role);
        return userRepo.save(existing);
    }

    // Управление состоянием учётной записи: блокировка и активность (доступно только ADMIN)
    @Transactional
    public User updateAccountStatus(Long id, Boolean enabled, Boolean accountNonLocked) {
        User existing = getById(id);
        if (enabled != null) {
            existing.setEnabled(enabled);
        }
        if (accountNonLocked != null) {
            existing.setAccountNonLocked(accountNonLocked);
        }
        return userRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
        }
        // Удаляем акции координатора (каскад БД удалит задачи, отклики и отчёты)
        campaignRepo.deleteAll(campaignRepo.findByCoordinator_Id(id));
        userRepo.deleteById(id);
    }

    // Проверка сложности пароля при создании/изменении через административные методы
    private void validateRawPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 8 || rawPassword.length() > 64) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пароль должен содержать от 8 до 64 символов");
        }
        if (!rawPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&._\\-#]).+$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Пароль должен содержать минимум 1 заглавную букву, 1 строчную букву, 1 цифру и 1 спецсимвол (@$!%*?&._-#)"
            );
        }
    }
}
