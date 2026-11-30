package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.repository.*;

import java.util.List;

@Service // Бизнес-логика для акций помощи
public class VolunteerCampaignService {
    private final VolunteerCampaignRepository campaignRepo;
    private final UserRepository userRepo;
    private final VolunteerTaskRepository taskRepo;
    private final VolunteerResponseRepository responseRepo;
    private final ParticipationReportRepository reportRepo;

    public VolunteerCampaignService(VolunteerCampaignRepository campaignRepo,
                                    UserRepository userRepo,
                                    VolunteerTaskRepository taskRepo,
                                    VolunteerResponseRepository responseRepo,
                                    ParticipationReportRepository reportRepo) {
        this.campaignRepo = campaignRepo;
        this.userRepo = userRepo;
        this.taskRepo = taskRepo;
        this.responseRepo = responseRepo;
        this.reportRepo = reportRepo;
    }

    public List<VolunteerCampaign> getAll() {
        return campaignRepo.findAll();
    }

    public VolunteerCampaign getById(Long id) {
        return campaignRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акция не найдена"));
    }

    public VolunteerCampaign create(VolunteerCampaign campaign) {
        // Проверяем, что указанный координатор реально существует в системе
        if (campaign.getCoordinatorId() == null || !userRepo.existsById(campaign.getCoordinatorId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Координатор не найден");
        }
        campaign.setId(null);
        return campaignRepo.save(campaign);
    }

    public VolunteerCampaign update(Long id, VolunteerCampaign patch) {
        VolunteerCampaign existing = getById(id);
        if (patch.getTitle() != null) existing.setTitle(patch.getTitle());
        if (patch.getStartDate() != null) existing.setStartDate(patch.getStartDate());
        if (patch.getEndDate() != null) existing.setEndDate(patch.getEndDate());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
        if (patch.getCoordinatorId() != null) {
            if (!userRepo.existsById(patch.getCoordinatorId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Новый координатор не найден");
            }
            existing.setCoordinatorId(patch.getCoordinatorId());
        }
        return campaignRepo.save(existing);
    }

    public void delete(Long id) {
        if (!campaignRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Акция не найдена");
        }
        // Каскадно удаляем все задачи этой акции, а также привязанные к ним отклики и отчёты
        taskRepo.findAll().stream()
                .filter(t -> id.equals(t.getCampaignId()))
                .forEach(t -> {
                    responseRepo.findAll().stream()
                            .filter(r -> t.getId().equals(r.getTaskId()))
                            .forEach(r -> {
                                reportRepo.findAll().stream()
                                        .filter(rep -> r.getId().equals(rep.getResponseId()))
                                        .forEach(rep -> reportRepo.deleteById(rep.getId()));
                                responseRepo.deleteById(r.getId());
                            });
                    taskRepo.deleteById(t.getId());
                });
        campaignRepo.deleteById(id);
    }
}
