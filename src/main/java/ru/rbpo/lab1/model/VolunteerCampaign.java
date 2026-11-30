package ru.rbpo.lab1.model;

import java.time.LocalDate;

// Модель волонтёрской акции помощи
public class VolunteerCampaign {
    private Long id;             // Уникальный номер акции
    private String title;        // Название акции
    private LocalDate startDate; // Дата начала (формат ГГГГ-ММ-ДД)
    private LocalDate endDate;   // Дата окончания
    private Long coordinatorId;  // ID пользователя, который организует акцию (связь с User)
    private String status;       // Статус акции: PLANNED, ACTIVE или COMPLETED

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Long getCoordinatorId() { return coordinatorId; }
    public void setCoordinatorId(Long coordinatorId) { this.coordinatorId = coordinatorId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
