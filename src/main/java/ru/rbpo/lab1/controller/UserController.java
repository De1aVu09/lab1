package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.service.UserService;

import java.util.List;

@RestController // Сообщаем Spring, что этот класс принимает веб-запросы и возвращает JSON
@RequestMapping("/api/users") // Базовый адрес для всех запросов к пользователям
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // GET /api/users — получить список всех пользователей (статус 200 OK)
    @GetMapping
    public List<User> getAll() {
        return service.getAll();
    }

    // GET /api/users/{id} — получить одного пользователя по ID (статус 200 или 404)
    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // POST /api/users — создать нового пользователя (статус 201 Created)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@RequestBody User user) {
        return service.create(user);
    }

    // PATCH /api/users/{id} — частично обновить пользователя (статус 200 OK)
    @PatchMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User patch) {
        return service.update(id, patch);
    }

    // DELETE /api/users/{id} — удалить пользователя и все его связи (статус 204 No Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
