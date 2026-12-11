package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.ParticipationReport;
import ru.rbpo.lab1.service.ParticipationReportService;

import java.util.List;

@RestController
@RequestMapping("/api/participation-reports") // Адрес для отчётов об участии
public class ParticipationReportController {
    private final ParticipationReportService service;

    public ParticipationReportController(ParticipationReportService service) {
        this.service = service;
    }

    // Получить все отчёты (200 OK)
    @GetMapping
    public List<ParticipationReport> getAll() {
        return service.getAll();
    }

    // Получить отчёт по ID (200 OK или 404 Not Found)
    @GetMapping("/{id}")
    public ParticipationReport getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // Отправить новый отчёт об участии (201 Created)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipationReport create(@RequestBody ParticipationReport report) {
        return service.create(report);
    }

    // Обновить отчёт или подтвердить часы (200 OK)
    @PatchMapping("/{id}")
    public ParticipationReport update(@PathVariable Long id, @RequestBody ParticipationReport patch) {
        return service.update(id, patch);
    }

    // Удалить отчёт (204 No Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    // Бизнес-операция 4: Отправка отчёта об участии
    @PostMapping("/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipationReport submit(@RequestBody ParticipationReport report) {
        return service.submitReport(report);
    }

    // Бизнес-операция 5: Подтверждение отчёта координатором и автозавершение акции
    @PatchMapping("/{id}/confirm")
    public ParticipationReport confirm(@PathVariable Long id) {
        return service.confirmReport(id);
    }
}
