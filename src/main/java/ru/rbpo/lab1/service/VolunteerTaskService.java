package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.model.VolunteerTask;
import ru.rbpo.lab1.repository.VolunteerCampaignRepository;
import ru.rbpo.lab1.repository.VolunteerTaskRepository;

import java.util.List;

@Service
public class VolunteerTaskService {
    private final VolunteerTaskRepository taskRepo;
    private final VolunteerCampaignRepository campaignRepo;

    public VolunteerTaskService(VolunteerTaskRepository taskRepo, VolunteerCampaignRepository campaignRepo) {
        this.taskRepo = taskRepo;
        this.campaignRepo = campaignRepo;
    }

    public List<VolunteerTask> getAll() {
        return taskRepo.findAll();
    }

    public VolunteerTask getById(Long id) {
        return taskRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
    }

    @Transactional
    public VolunteerTask create(VolunteerTask task) {
        if (task.getCampaignId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не указан ID акции");
        }
        VolunteerCampaign campaign = campaignRepo.findById(task.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Указанная акция не существует"));

        if ("COMPLETED".equals(campaign.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Нельзя добавить задачу в завершённую акцию");
        }

        task.setId(null);
        task.setCampaign(campaign);
        return taskRepo.save(task);
    }

    @Transactional
    public VolunteerTask update(Long id, VolunteerTask patch) {
        VolunteerTask existing = getById(id);
        if (patch.getRequiredParticipants() != null) existing.setRequiredParticipants(patch.getRequiredParticipants());
        if (patch.getStartTime() != null) existing.setStartTime(patch.getStartTime());
        if (patch.getDurationHours() != null) existing.setDurationHours(patch.getDurationHours());
        if (patch.getCampaignId() != null) {
            VolunteerCampaign campaign = campaignRepo.findById(patch.getCampaignId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Указанная акция не существует"));
            existing.setCampaign(campaign);
        }
        return taskRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        VolunteerTask existing = getById(id);
        taskRepo.delete(existing);
    }
}
