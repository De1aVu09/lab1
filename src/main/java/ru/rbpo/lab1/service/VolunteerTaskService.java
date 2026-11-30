package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.VolunteerTask;
import ru.rbpo.lab1.repository.*;

import java.util.List;

@Service // Бизнес-логика для задач акций
public class VolunteerTaskService {
    private final VolunteerTaskRepository taskRepo;
    private final VolunteerCampaignRepository campaignRepo;
    private final VolunteerResponseRepository responseRepo;
    private final ParticipationReportRepository reportRepo;

    public VolunteerTaskService(VolunteerTaskRepository taskRepo,
                                VolunteerCampaignRepository campaignRepo,
                                VolunteerResponseRepository responseRepo,
                                ParticipationReportRepository reportRepo) {
        this.taskRepo = taskRepo;
        this.campaignRepo = campaignRepo;
        this.responseRepo = responseRepo;
        this.reportRepo = reportRepo;
    }

    public List<VolunteerTask> getAll() {
        return taskRepo.findAll();
    }

    public VolunteerTask getById(Long id) {
        return taskRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
    }

    public VolunteerTask create(VolunteerTask task) {
        // Нельзя создать задачу для несуществующей акции
        if (task.getCampaignId() == null || !campaignRepo.existsById(task.getCampaignId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Указанная акция не существует");
        }
        task.setId(null);
        return taskRepo.save(task);
    }

    public VolunteerTask update(Long id, VolunteerTask patch) {
        VolunteerTask existing = getById(id);
        if (patch.getRequiredParticipants() != null) existing.setRequiredParticipants(patch.getRequiredParticipants());
        if (patch.getStartTime() != null) existing.setStartTime(patch.getStartTime());
        if (patch.getDurationHours() != null) existing.setDurationHours(patch.getDurationHours());
        if (patch.getCampaignId() != null) {
            if (!campaignRepo.existsById(patch.getCampaignId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Указанная акция не существует");
            }
            existing.setCampaignId(patch.getCampaignId());
        }
        return taskRepo.save(existing);
    }

    public void delete(Long id) {
        if (!taskRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена");
        }
        // Каскадно удаляем отклики на эту задачу и отчёты по ним
        responseRepo.findAll().stream()
                .filter(r -> id.equals(r.getTaskId()))
                .forEach(r -> {
                    reportRepo.findAll().stream()
                            .filter(rep -> r.getId().equals(rep.getResponseId()))
                            .forEach(rep -> reportRepo.deleteById(rep.getId()));
                    responseRepo.deleteById(r.getId());
                });
        taskRepo.deleteById(id);
    }
}
