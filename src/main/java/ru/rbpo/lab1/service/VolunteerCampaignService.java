package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
        User currentUser = getCurrentUser();
        // Если координатор не передан явно (или вызывает сам координатор), привязываем текущего пользователя
        if (campaign.getCoordinatorId() == null || !"ADMIN".equals(currentUser.getRole())) {
            campaign.setCoordinator(currentUser);
        } else {
            User coordinator = userRepo.findById(campaign.getCoordinatorId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Координатор не найден"));
            campaign.setCoordinator(coordinator);
        }

        campaign.setId(null);
        if (campaign.getStatus() == null) {
            campaign.setStatus("PLANNED");
        }
        return campaignRepo.save(campaign);
    }

    // БИЗНЕС-ОПЕРАЦИЯ 1: Запуск новой волонтёрской акции координатором
    @Transactional
    public VolunteerCampaign launchCampaign(VolunteerCampaign campaign) {
        User currentUser = getCurrentUser();

        if (!"COORDINATOR".equals(currentUser.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Только координатор может запускать волонтёрские акции");
        }
        if (campaign.getTitle() == null || campaign.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название акции не может быть пустым");
        }

        campaign.setId(null);
        // Контекст безопасности: организатором всегда становится текущий авторизованный координатор
        campaign.setCoordinator(currentUser);
        campaign.setStatus("ACTIVE");
        if (campaign.getStartDate() == null) {
            campaign.setStartDate(LocalDate.now());
        }
        return campaignRepo.save(campaign);
    }

    @Transactional
    public VolunteerCampaign update(Long id, VolunteerCampaign patch) {
        VolunteerCampaign existing = getById(id);
        checkCampaignOwnerOrAdmin(existing);

        if (patch.getTitle() != null) existing.setTitle(patch.getTitle());
        if (patch.getStartDate() != null) existing.setStartDate(patch.getStartDate());
        if (patch.getEndDate() != null) existing.setEndDate(patch.getEndDate());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());

        return campaignRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        VolunteerCampaign existing = getById(id);
        checkCampaignOwnerOrAdmin(existing);
        campaignRepo.delete(existing);
    }

    // Проверка контекста: изменять/удалять акцию может только её создатель или ADMIN
    private void checkCampaignOwnerOrAdmin(VolunteerCampaign campaign) {
        User currentUser = getCurrentUser();
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = campaign.getCoordinator() != null
                && campaign.getCoordinator().getId().equals(currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Управлять акцией может только координатор, который её создал");
        }
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Текущий пользователь не найден"));
    }
}
