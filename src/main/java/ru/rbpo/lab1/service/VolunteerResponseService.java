package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.VolunteerResponse;
import ru.rbpo.lab1.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Service // Бизнес-логика для откликов волонтёров
public class VolunteerResponseService {
    private final VolunteerResponseRepository responseRepo;
    private final VolunteerTaskRepository taskRepo;
    private final UserRepository userRepo;
    private final ParticipationReportRepository reportRepo;

    public VolunteerResponseService(VolunteerResponseRepository responseRepo,
                                    VolunteerTaskRepository taskRepo,
                                    UserRepository userRepo,
                                    ParticipationReportRepository reportRepo) {
        this.responseRepo = responseRepo;
        this.taskRepo = taskRepo;
        this.userRepo = userRepo;
        this.reportRepo = reportRepo;
    }

    public List<VolunteerResponse> getAll() {
        return responseRepo.findAll();
    }

    public VolunteerResponse getById(Long id) {
        return responseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отклик не найден"));
    }

    public VolunteerResponse create(VolunteerResponse response) {
        // Проверяем, что существуют и задача, и сам волонтёр
        if (response.getTaskId() == null || !taskRepo.existsById(response.getTaskId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Задача не найдена");
        }
        if (response.getVolunteerId() == null || !userRepo.existsById(response.getVolunteerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Волонтёр не найден");
        }
        response.setId(null);
        // Время создания всегда проставляет сам сервер (требование задания)
        response.setCreatedAt(LocalDateTime.now());
        return responseRepo.save(response);
    }

    public VolunteerResponse update(Long id, VolunteerResponse patch) {
        VolunteerResponse existing = getById(id);
        if (patch.getAdmissionStatus() != null) existing.setAdmissionStatus(patch.getAdmissionStatus());
        if (patch.getTaskId() != null) {
            if (!taskRepo.existsById(patch.getTaskId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Задача не найдена");
            }
            existing.setTaskId(patch.getTaskId());
        }
        if (patch.getVolunteerId() != null) {
            if (!userRepo.existsById(patch.getVolunteerId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Волонтёр не найден");
            }
            existing.setVolunteerId(patch.getVolunteerId());
        }
        return responseRepo.save(existing);
    }

    public void delete(Long id) {
        if (!responseRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Отклик не найден");
        }
        // Каскадно удаляем отчёты, привязанные к этому отклику
        reportRepo.findAll().stream()
                .filter(rep -> id.equals(rep.getResponseId()))
                .forEach(rep -> reportRepo.deleteById(rep.getId()));
        responseRepo.deleteById(id);
    }
}
