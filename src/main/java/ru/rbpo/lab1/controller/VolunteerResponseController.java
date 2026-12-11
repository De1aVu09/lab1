package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.VolunteerResponse;
import ru.rbpo.lab1.service.VolunteerResponseService;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer-responses")
public class VolunteerResponseController {

    private final VolunteerResponseService service;

    public VolunteerResponseController(VolunteerResponseService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<VolunteerResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public VolunteerResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('VOLUNTEER')")
    public VolunteerResponse create(@RequestBody VolunteerResponse response) {
        return service.create(response);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public VolunteerResponse update(@PathVariable Long id, @RequestBody VolunteerResponse patch) {
        return service.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('VOLUNTEER', 'ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // Бизнес-операция 2: Подача заявки волонтёра на задачу
    @PostMapping("/apply")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('VOLUNTEER')")
    public VolunteerResponse apply(@RequestBody VolunteerResponse response) {
        return service.applyForTask(response);
    }

    // Бизнес-операция 3: Одобрение отклика координатором (списывает 1 место из задачи)
    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public VolunteerResponse approve(@PathVariable Long id) {
        return service.approveResponse(id);
    }
}
