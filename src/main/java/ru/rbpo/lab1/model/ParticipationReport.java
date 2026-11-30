package ru.rbpo.lab1.model;

import java.time.LocalDateTime;

// Модель отчёта о реально отработанных часах по одобренному отклику
public class ParticipationReport {
    private Long id;                   // Уникальный номер отчёта
    private Long responseId;           // ID отклика, по которому сдаётся отчёт (связь с VolunteerResponse)
    private Integer actualHours;       // Сколько часов волонтёр отработал по факту
    private String confirmationStatus; // Статус проверки: SUBMITTED (отправлен), CONFIRMED (подтверждён), REJECTED
    private LocalDateTime submittedAt; // Время отправки отчёта (проставляется автоматически сервером)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getResponseId() { return responseId; }
    public void setResponseId(Long responseId) { this.responseId = responseId; }

    public Integer getActualHours() { return actualHours; }
    public void setActualHours(Integer actualHours) { this.actualHours = actualHours; }

    public String getConfirmationStatus() { return confirmationStatus; }
    public void setConfirmationStatus(String confirmationStatus) { this.confirmationStatus = confirmationStatus; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}
