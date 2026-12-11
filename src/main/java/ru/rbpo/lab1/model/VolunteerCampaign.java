package ru.rbpo.lab1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteer_campaigns")
public class VolunteerCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) // Название акции обязательно
    private String title;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(nullable = false) // Статус: PLANNED, ACTIVE или COMPLETED
    private String status;

    // Связь "Многие к одному": много акций может вести один координатор
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "coordinator_id", nullable = false) // Внешний ключ в таблице БД
    @JsonIgnore // Чтобы не дублировать весь объект пользователя в JSON
    private User coordinator;

    // Связь "Один ко многим": у одной акции много задач.
    // cascade = CascadeType.ALL и orphanRemoval = true удалят задачи при удалении акции
    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<VolunteerTask> tasks = new ArrayList<>();

    public VolunteerCampaign() {
    }

    // Удобный геттер и сеттер для coordinatorId, чтобы сохранялся формат JSON из ЛР2
    public Long getCoordinatorId() {
        return coordinator != null ? coordinator.getId() : null;
    }

    public void setCoordinatorId(Long coordinatorId) {
        if (coordinatorId != null) {
            User u = new User();
            u.setId(coordinatorId);
            this.coordinator = u;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public User getCoordinator() { return coordinator; }
    public void setCoordinator(User coordinator) { this.coordinator = coordinator; }

    public List<VolunteerTask> getTasks() { return tasks; }
    public void setTasks(List<VolunteerTask> tasks) { this.tasks = tasks; }
}
