package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.repository.UserRepository;
import ru.rbpo.lab1.repository.VolunteerCampaignRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class VolunteerCampaignService {
    private final VolunteerCampaignRepository campaignRepo;
    private final UserRepository userRepo;

    public VolunteerCampaignService(VolunteerCampaignRepository campaignRepo, UserRepository userRepo) {
        this.campaignRepo = campaignRepo;
        this.userRepo = userRepo;
    }

    public List<VolunteerCampaign> getAll() {
        return campaignRepo.findAll();
    }

    public VolunteerCampaign getById(Long id) {
        return campaignRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акция не найдена"));
    }

    @Transactional
    public VolunteerCampaign create(VolunteerCampaign campaign) {
        if (campaign.getCoordinatorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не указан ID координатора");
        }
        User coordinator = userRepo.findById(campaign.getCoordinatorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Координатор не найден"));

        campaign.setId(null);
        campaign.setCoordinator(coordinator);
        if (campaign.getStatus() == null) {
            campaign.setStatus("PLANNED");
        }
        return campaignRepo.save(campaign);
    }

    // БИЗНЕС-ОПЕРАЦИЯ 1: Запуск волонтёрской акции координатором
    @Transactional
    public VolunteerCampaign launchCampaign(VolunteerCampaign campaign) {
        if (campaign.getCoordinatorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не указан ID координатора");
        }
        User coordinator = userRepo.findById(campaign.getCoordinatorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Координатор не найден"));

        // Бизнес-правило: запускать акции может только пользователь с ролью COORDINATOR
        if (!"COORDINATOR".equals(coordinator.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Только координатор может запускать волонтёрские акции");
        }
        if (campaign.getTitle() == null || campaign.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название акции не может быть пустым");
        }

        campaign.setId(null);
        campaign.setCoordinator(coordinator);
        campaign.setStatus("ACTIVE");
        if (campaign.getStartDate() == null) {
            campaign.setStartDate(LocalDate.now());
        }
        return campaignRepo.save(campaign);
    }

    @Transactional
    public VolunteerCampaign update(Long id, VolunteerCampaign patch) {
        VolunteerCampaign existing = getById(id);
        if (patch.getTitle() != null) existing.setTitle(patch.getTitle());
        if (patch.getStartDate() != null) existing.setStartDate(patch.getStartDate());
        if (patch.getEndDate() != null) existing.setEndDate(patch.getEndDate());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
        if (patch.getCoordinatorId() != null) {
            User newCoord = userRepo.findById(patch.getCoordinatorId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Новый координатор не найден"));
            existing.setCoordinator(newCoord);
        }
        return campaignRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        VolunteerCampaign existing = getById(id);
        // Благодаря CascadeType.ALL в модели, PostgreSQL и Hibernate каскадно удалят задачи, отклики и отчёты
        campaignRepo.delete(existing);
    }
}
