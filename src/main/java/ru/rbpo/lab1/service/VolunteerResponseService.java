package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.model.VolunteerResponse;
import ru.rbpo.lab1.model.VolunteerTask;
import ru.rbpo.lab1.repository.UserRepository;
import ru.rbpo.lab1.repository.VolunteerCampaignRepository;
import ru.rbpo.lab1.repository.VolunteerResponseRepository;
import ru.rbpo.lab1.repository.VolunteerTaskRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VolunteerResponseService {

    private final VolunteerResponseRepository responseRepo;
    private final VolunteerTaskRepository taskRepo;
    private final UserRepository userRepo;
    private final VolunteerCampaignRepository campaignRepo;

    public VolunteerResponseService(VolunteerResponseRepository responseRepo,
                                    VolunteerTaskRepository taskRepo,
                                    UserRepository userRepo,
                                    VolunteerCampaignRepository campaignRepo) {
        this.responseRepo = responseRepo;
        this.taskRepo = taskRepo;
        this.userRepo = userRepo;
        this.campaignRepo = campaignRepo;
    }

    public List<VolunteerResponse> getAll() {
        return responseRepo.findAll();
    }

    public VolunteerResponse getById(Long id) {
        return responseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отклик не найден"));
    }

    @Transactional
    public VolunteerResponse create(VolunteerResponse response) {
        return applyForTask(response);
    }

    // БИЗНЕС-ОПЕРАЦИЯ 2: Подача заявки волонтёра на участие в задаче
    @Transactional
    public VolunteerResponse applyForTask(VolunteerResponse request) {
        if (request.getTaskId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Необходимо указать taskId");
        }

        // Берём текущего авторизованного пользователя из контекста безопасности
        User volunteer = getCurrentUser();

        if (!"VOLUNTEER".equals(volunteer.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Откликаться на задачи могут только пользователи с ролью VOLUNTEER");
        }

        VolunteerTask task = taskRepo.findById(request.getTaskId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));

        VolunteerCampaign campaign = campaignRepo.findById(task.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акция не найдена"));

        if (!"ACTIVE".equals(campaign.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Нельзя откликнуться: акция не активна (статус: " + campaign.getStatus() + ")");
        }

        if (responseRepo.existsByTask_IdAndVolunteer_Id(task.getId(), volunteer.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Вы уже подали заявку на эту задачу");
        }

        if (task.getRequiredParticipants() == null || task.getRequiredParticipants() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Свободных мест на эту задачу больше нет");
        }

        VolunteerResponse response = new VolunteerResponse();
        response.setTask(task);
        response.setVolunteer(volunteer);
        response.setAdmissionStatus("PENDING");
        response.setCreatedAt(LocalDateTime.now());
        return responseRepo.save(response);
    }

    // БИЗНЕС-ОПЕРАЦИЯ 3: Одобрение отклика координатором (меняет 2 сущности)
    @Transactional
    public VolunteerResponse approveResponse(Long responseId) {
        VolunteerResponse response = getById(responseId);

        VolunteerTask task = taskRepo.findById(response.getTaskId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        VolunteerCampaign campaign = campaignRepo.findById(task.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акция не найдена"));

        // Контекст: одобрить заявку может только координатор, создавший эту акцию (или ADMIN)
        checkCampaignOwnerOrAdmin(campaign);

        if (!"PENDING".equals(response.getAdmissionStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Одобрить можно только заявку в статусе PENDING");
        }

        if (task.getRequiredParticipants() == null || task.getRequiredParticipants() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Невозможно одобрить: все места на задачу уже заняты");
        }

        response.setAdmissionStatus("APPROVED");
        task.setRequiredParticipants(task.getRequiredParticipants() - 1);

        taskRepo.save(task);
        return responseRepo.save(response);
    }

    @Transactional
    public VolunteerResponse update(Long id, VolunteerResponse patch) {
        VolunteerResponse existing = getById(id);
        VolunteerTask task = taskRepo.findById(existing.getTaskId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        VolunteerCampaign campaign = campaignRepo.findById(task.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акция не найдена"));
        checkCampaignOwnerOrAdmin(campaign);

        if (patch.getAdmissionStatus() != null) {
            existing.setAdmissionStatus(patch.getAdmissionStatus());
        }
        return responseRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        VolunteerResponse existing = getById(id);
        User currentUser = getCurrentUser();
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isVolunteerOwner = existing.getVolunteer() != null
                && existing.getVolunteer().getId().equals(currentUser.getId());

        if (!isAdmin && !isVolunteerOwner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Отозвать заявку может только сам волонтёр или администратор");
        }
        responseRepo.delete(existing);
    }

    private void checkCampaignOwnerOrAdmin(VolunteerCampaign campaign) {
        User currentUser = getCurrentUser();
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = campaign != null && campaign.getCoordinator() != null
                && campaign.getCoordinator().getId().equals(currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Управлять откликами может только координатор этой акции");
        }
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
    }
}
