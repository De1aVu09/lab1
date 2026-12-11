package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.VolunteerTask;
import ru.rbpo.lab1.service.VolunteerTaskService;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer-tasks")
public class VolunteerTaskController {

    private final VolunteerTaskService service;

    public VolunteerTaskController(VolunteerTaskService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<VolunteerTask> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public VolunteerTask getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public VolunteerTask create(@RequestBody VolunteerTask task) {
        return service.create(task);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public VolunteerTask update(@PathVariable Long id, @RequestBody VolunteerTask patch) {
        return service.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}

