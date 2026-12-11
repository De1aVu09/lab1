package ru.rbpo.lab1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.service.VolunteerCampaignService;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer-campaigns") // Адрес для волонтёрских акций
public class VolunteerCampaignController {
    private final VolunteerCampaignService service;

    public VolunteerCampaignController(VolunteerCampaignService service) {
        this.service = service;
    }

    // Получить все акции (200 OK)
    @GetMapping
    public List<VolunteerCampaign> getAll() {
        return service.getAll();
    }

    // Получить акцию по ID (200 OK или 404 Not Found)
    @GetMapping("/{id}")
    public VolunteerCampaign getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // Создать новую акцию (201 Created)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VolunteerCampaign create(@RequestBody VolunteerCampaign campaign) {
        return service.create(campaign);
    }

    // Обновить акцию (200 OK)
    @PatchMapping("/{id}")
    public VolunteerCampaign update(@PathVariable Long id, @RequestBody VolunteerCampaign patch) {
        return service.update(id, patch);
    }

    // Удалить акцию вместе с её задачами, откликами и отчётами (204 No Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    // Бизнес-операция 1: Запуск новой волонтёрской акции координатором
    @PostMapping("/launch")
    @ResponseStatus(HttpStatus.CREATED)
    public VolunteerCampaign launch(@RequestBody VolunteerCampaign campaign) {
        return service.launchCampaign(campaign);
    }
}
