package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.VolunteerTask;
import ru.rbpo.lab1.service.VolunteerTaskService;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer-tasks") // Адрес для задач внутри акций
public class VolunteerTaskController {
    private final VolunteerTaskService service;

    public VolunteerTaskController(VolunteerTaskService service) {
        this.service = service;
    }

    // Получить все задачи (200 OK)
    @GetMapping
    public List<VolunteerTask> getAll() {
        return service.getAll();
    }

    // Получить задачу по ID (200 OK или 404 Not Found)
    @GetMapping("/{id}")
    public VolunteerTask getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // Создать задачу в рамках акции (201 Created)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VolunteerTask create(@RequestBody VolunteerTask task) {
        return service.create(task);
    }

    // Обновить задачу (200 OK)
    @PatchMapping("/{id}")
    public VolunteerTask update(@PathVariable Long id, @RequestBody VolunteerTask patch) {
        return service.update(id, patch);
    }

    // Удалить задачу вместе с откликами и отчётами (204 No Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
