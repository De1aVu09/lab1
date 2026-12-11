package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // Просмотр списка пользователей доступен координаторам и администраторам
    @GetMapping
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public List<User> getAll() {
        return service.getAll();
    }

    // Просмотр профиля: либо сам пользователь (по своему email), либо ADMIN/COORDINATOR
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN') or @userService.getById(#id).email == authentication.name")
    public User getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // Создание пользователя с произвольной ролью (например, COORDINATOR) доступно только ADMIN
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public User create(@RequestBody User user) {
        return service.create(user);
    }

    // Обновление профиля: только сам пользователь или ADMIN
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userService.getById(#id).email == authentication.name")
    public User update(@PathVariable Long id, @RequestBody User patch) {
        return service.update(id, patch);
    }

    // Назначение роли пользователю — только ADMIN
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public User changeRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.changeRole(id, body.get("role"));
    }

    // Блокировка / разблокировка / отключение учётной записи — только ADMIN
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public User updateStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return service.updateAccountStatus(id, body.get("enabled"), body.get("accountNonLocked"));
    }

    // Удаление пользователя — только ADMIN
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
