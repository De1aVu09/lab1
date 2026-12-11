package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.service.VolunteerCampaignService;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer-campaigns")
public class VolunteerCampaignController {

    private final VolunteerCampaignService service;

    public VolunteerCampaignController(VolunteerCampaignService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<VolunteerCampaign> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public VolunteerCampaign getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public VolunteerCampaign create(@RequestBody VolunteerCampaign campaign) {
        return service.create(campaign);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public VolunteerCampaign update(@PathVariable Long id, @RequestBody VolunteerCampaign patch) {
        return service.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // Бизнес-операция 1: Запуск новой волонтёрской акции координатором
    @PostMapping("/launch")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('COORDINATOR')")
    public VolunteerCampaign launch(@RequestBody VolunteerCampaign campaign) {
        return service.launchCampaign(campaign);
    }
}
