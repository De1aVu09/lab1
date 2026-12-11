package ru.rbpo.lab1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteer_tasks")
public class VolunteerTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Связь "Многие к одному": много задач относятся к одной акции
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "campaign_id", nullable = false)
    @JsonIgnore
    private VolunteerCampaign campaign;

    @Column(nullable = false) // Сколько волонтёров требуется
    private Integer requiredParticipants;

    private LocalDateTime startTime;

    @Column(nullable = false) // Длительность задачи в часах
    private Integer durationHours;

    // Связь "Один ко многим": на одну задачу может быть много откликов
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<VolunteerResponse> responses = new ArrayList<>();

    public VolunteerTask() {
    }

    // Совместимость с JSON из ЛР2 (передача campaignId)
    public Long getCampaignId() {
        return campaign != null ? campaign.getId() : null;
    }

    public void setCampaignId(Long campaignId) {
        if (campaignId != null) {
            VolunteerCampaign c = new VolunteerCampaign();
            c.setId(campaignId);
            this.campaign = c;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VolunteerCampaign getCampaign() { return campaign; }
    public void setCampaign(VolunteerCampaign campaign) { this.campaign = campaign; }

    public Integer getRequiredParticipants() { return requiredParticipants; }
    public void setRequiredParticipants(Integer requiredParticipants) { this.requiredParticipants = requiredParticipants; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }

    public List<VolunteerResponse> getResponses() { return responses; }
    public void setResponses(List<VolunteerResponse> responses) { this.responses = responses; }
}
