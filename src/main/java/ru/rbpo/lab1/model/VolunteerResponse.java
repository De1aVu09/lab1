package ru.rbpo.lab1.model;

import java.time.LocalDateTime;

// Модель заявки (отклика) волонтёра на участие в задаче
public class VolunteerResponse {
    private Long id;                // Уникальный номер отклика
    private Long taskId;            // ID задачи, на которую откликнулись (связь с VolunteerTask)
    private Long volunteerId;       // ID волонтёра (связь с User)
    private String admissionStatus; // Статус допуска: PENDING (на рассмотрении), APPROVED (одобрен), REJECTED (отклонён)
    private LocalDateTime createdAt;// Время подачи отклика (проставляется автоматически сервером)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public Long getVolunteerId() { return volunteerId; }
    public void setVolunteerId(Long volunteerId) { this.volunteerId = volunteerId; }

    public String getAdmissionStatus() { return admissionStatus; }
    public void setAdmissionStatus(String admissionStatus) { this.admissionStatus = admissionStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
