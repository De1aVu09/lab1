package ru.rbpo.lab1.model;

import java.time.LocalDateTime;

// Модель конкретной задачи в рамках волонтёрской акции
public class VolunteerTask {
    private Long id;                      // Уникальный номер задачи
    private Long campaignId;              // ID акции, к которой относится задача (связь с VolunteerCampaign)
    private Integer requiredParticipants; // Сколько волонтёров нужно на эту задачу
    private LocalDateTime startTime;      // Дата и время начала задачи
    private Integer durationHours;        // Длительность задачи в целых часах

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCampaignId() { return campaignId; }
    public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }

    public Integer getRequiredParticipants() { return requiredParticipants; }
    public void setRequiredParticipants(Integer requiredParticipants) { this.requiredParticipants = requiredParticipants; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }
}
