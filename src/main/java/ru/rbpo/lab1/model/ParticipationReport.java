package ru.rbpo.lab1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "participation_reports")
public class ParticipationReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Связь "Один к одному": один отчёт соответствует одному одобренному отклику (unique = true)
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "response_id", nullable = false, unique = true)
    @JsonIgnore
    private VolunteerResponse response;

    @Column(nullable = false) // Фактически отработанные часы
    private Integer actualHours;

    @Column(nullable = false) // Статус: SUBMITTED, CONFIRMED или REJECTED
    private String confirmationStatus;

    private LocalDateTime submittedAt;

    public ParticipationReport() {
    }

    // Совместимость с JSON из ЛР2 (responseId)
    public Long getResponseId() {
        return response != null ? response.getId() : null;
    }

    public void setResponseId(Long responseId) {
        if (responseId != null) {
            VolunteerResponse r = new VolunteerResponse();
            r.setId(responseId);
            this.response = r;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VolunteerResponse getResponse() { return response; }
    public void setResponse(VolunteerResponse response) { this.response = response; }

    public Integer getActualHours() { return actualHours; }
    public void setActualHours(Integer actualHours) { this.actualHours = actualHours; }

    public String getConfirmationStatus() { return confirmationStatus; }
    public void setConfirmationStatus(String confirmationStatus) { this.confirmationStatus = confirmationStatus; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}
