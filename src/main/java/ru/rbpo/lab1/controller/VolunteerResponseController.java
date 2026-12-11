package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.VolunteerResponse;
import ru.rbpo.lab1.service.VolunteerResponseService;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer-responses") // Адрес для откликов волонтёров
public class VolunteerResponseController {
    private final VolunteerResponseService service;

    public VolunteerResponseController(VolunteerResponseService service) {
        this.service = service;
    }

    // Получить все отклики (200 OK)
    @GetMapping
    public List<VolunteerResponse> getAll() {
        return service.getAll();
    }

    // Получить отклик по ID (200 OK или 404 Not Found)
    @GetMapping("/{id}")
    public VolunteerResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // Подать отклик на задачу (201 Created)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VolunteerResponse create(@RequestBody VolunteerResponse response) {
        return service.create(response);
    }

    // Изменить статус отклика или поля (200 OK)
    @PatchMapping("/{id}")
    public VolunteerResponse update(@PathVariable Long id, @RequestBody VolunteerResponse patch) {
        return service.update(id, patch);
    }

    // Удалить отклик и привязанный отчёт (204 No Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    // Бизнес-операция 2: Подача заявки волонтёра на задачу
    @PostMapping("/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public VolunteerResponse apply(@RequestBody VolunteerResponse response) {
        return service.applyForTask(response);
    }

    // Бизнес-операция 3: Одобрение отклика координатором (списывает 1 место из задачи)
    @PatchMapping("/{id}/approve")
    public VolunteerResponse approve(@PathVariable Long id) {
        return service.approveResponse(id);
    }
}
