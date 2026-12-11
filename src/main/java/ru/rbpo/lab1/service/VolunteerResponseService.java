package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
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
        if (request.getTaskId() == null || request.getVolunteerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Необходимо указать taskId и volunteerId");
        }
        VolunteerTask task = taskRepo.findById(request.getTaskId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        User volunteer = userRepo.findById(request.getVolunteerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Волонтёр не найден"));

        // Подтягиваем акцию напрямую по ID, чтобы избежать проблем с прокси Hibernate
        VolunteerCampaign campaign = campaignRepo.findById(task.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акция не найдена"));

        // 1. Проверяем, что откликается именно волонтёр
        if (!"VOLUNTEER".equals(volunteer.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Откликаться на задачи могут только пользователи с ролью VOLUNTEER");
        }
        // 2. Проверяем, что акция активна
        if (!"ACTIVE".equals(campaign.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Нельзя откликнуться: акция не активна (статус: " + campaign.getStatus() + ")");
        }
        // 3. Проверяем, что волонтёр ещё не откликался на эту задачу
        if (responseRepo.existsByTask_IdAndVolunteer_Id(task.getId(), volunteer.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Вы уже подали заявку на эту задачу");
        }
        // 4. Проверяем наличие свободных мест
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

        if (!"PENDING".equals(response.getAdmissionStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Одобрить можно только заявку в статусе PENDING");
        }

        VolunteerTask task = taskRepo.findById(response.getTaskId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));

        if (task.getRequiredParticipants() == null || task.getRequiredParticipants() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Невозможно одобрить: все места на задачу уже заняты");
        }

        // Меняем статус отклика
        response.setAdmissionStatus("APPROVED");
        // Уменьшаем количество оставшихся мест в задаче на 1
        task.setRequiredParticipants(task.getRequiredParticipants() - 1);

        taskRepo.save(task);
        return responseRepo.save(response);
    }

    @Transactional
    public VolunteerResponse update(Long id, VolunteerResponse patch) {
        VolunteerResponse existing = getById(id);
        if (patch.getAdmissionStatus() != null) existing.setAdmissionStatus(patch.getAdmissionStatus());
        return responseRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        VolunteerResponse existing = getById(id);
        responseRepo.delete(existing);
    }
}
