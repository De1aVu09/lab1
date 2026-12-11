package ru.rbpo.lab1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "volunteer_responses",
        // Защита на уровне БД: один волонтёр не может дважды откликнуться на одну и ту же задачу
        uniqueConstraints = @UniqueConstraint(columnNames = {"task_id", "volunteer_id"})
)
public class VolunteerResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Задача, на которую откликнулся волонтёр
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "task_id", nullable = false)
    @JsonIgnore
    private VolunteerTask task;

    // Сам волонтёр (пользователь)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "volunteer_id", nullable = false)
    @JsonIgnore
    private User volunteer;

    @Column(nullable = false) // Статус: PENDING, APPROVED или REJECTED
    private String admissionStatus;

    private LocalDateTime createdAt;

    // Связь "Один к одному": по одному отклику сдаётся один отчёт об участии
    @OneToOne(mappedBy = "response", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private ParticipationReport report;

    public VolunteerResponse() {
    }

    // Совместимость с JSON из ЛР2 (taskId и volunteerId)
    public Long getTaskId() {
        return task != null ? task.getId() : null;
    }

    public void setTaskId(Long taskId) {
        if (taskId != null) {
            VolunteerTask t = new VolunteerTask();
            t.setId(taskId);
            this.task = t;
        }
    }

    public Long getVolunteerId() {
        return volunteer != null ? volunteer.getId() : null;
    }

    public void setVolunteerId(Long volunteerId) {
        if (volunteerId != null) {
            User u = new User();
            u.setId(volunteerId);
            this.volunteer = u;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VolunteerTask getTask() { return task; }
    public void setTask(VolunteerTask task) { this.task = task; }

    public User getVolunteer() { return volunteer; }
    public void setVolunteer(User volunteer) { this.volunteer = volunteer; }

    public String getAdmissionStatus() { return admissionStatus; }
    public void setAdmissionStatus(String admissionStatus) { this.admissionStatus = admissionStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public ParticipationReport getReport() { return report; }
    public void setReport(ParticipationReport report) { this.report = report; }
}
