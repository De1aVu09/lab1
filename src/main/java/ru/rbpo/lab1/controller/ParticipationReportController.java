package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.ParticipationReport;
import ru.rbpo.lab1.service.ParticipationReportService;

import java.util.List;

@RestController
@RequestMapping("/api/participation-reports")
public class ParticipationReportController {

    private final ParticipationReportService service;

    public ParticipationReportController(ParticipationReportService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<ParticipationReport> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ParticipationReport getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ParticipationReport create(@RequestBody ParticipationReport report) {
        return service.create(report);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ParticipationReport update(@PathVariable Long id, @RequestBody ParticipationReport patch) {
        return service.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // Бизнес-операция 4: Отправка отчёта об участии
    @PostMapping("/submit")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ParticipationReport submit(@RequestBody ParticipationReport report) {
        return service.submitReport(report);
    }

    // Бизнес-операция 5: Подтверждение отчёта координатором и автозавершение акции
    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ParticipationReport confirm(@PathVariable Long id) {
        return service.confirmReport(id);
    }
}
