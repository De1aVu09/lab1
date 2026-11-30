package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.repository.*;

import java.util.List;

@Service // Сообщаем Spring, что это класс бизнес-логики
public class UserService {
    private final UserRepository userRepo;
    private final VolunteerCampaignRepository campaignRepo;
    private final VolunteerTaskRepository taskRepo;
    private final VolunteerResponseRepository responseRepo;
    private final ParticipationReportRepository reportRepo;

    // Spring сам передаст сюда все нужные хранилища (Dependency Injection)
    public UserService(UserRepository userRepo,
                       VolunteerCampaignRepository campaignRepo,
                       VolunteerTaskRepository taskRepo,
                       VolunteerResponseRepository responseRepo,
                       ParticipationReportRepository reportRepo) {
        this.userRepo = userRepo;
        this.campaignRepo = campaignRepo;
        this.taskRepo = taskRepo;
        this.responseRepo = responseRepo;
        this.reportRepo = reportRepo;
    }

    // Получить всех пользователей
    public List<User> getAll() {
        return userRepo.findAll();
    }

    // Найти пользователя по ID или вернуть ошибку 404 Not Found
    public User getById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    // Создать нового пользователя
    public User create(User user) {
        user.setId(null); // Сбрасываем ID, чтобы хранилище само выдало новый номер
        return userRepo.save(user);
    }

    // Частично обновить данные пользователя (для PATCH-запроса)
    public User update(Long id, User patch) {
        User existing = getById(id); // Проверяем, что пользователь существует
        if (patch.getFullName() != null) existing.setFullName(patch.getFullName());
        if (patch.getEmail() != null) existing.setEmail(patch.getEmail());
        if (patch.getRole() != null) existing.setRole(patch.getRole());
        return userRepo.save(existing);
    }

    // Удалить пользователя и каскадно очистить все связанные с ним данные
    public void delete(Long id) {
        if (!userRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
        }
        // 1. Удаляем все отклики этого пользователя (как волонтёра) и отчёты по ним
        responseRepo.findAll().stream()
                .filter(r -> id.equals(r.getVolunteerId()))
                .forEach(r -> {
                    reportRepo.findAll().stream()
                            .filter(rep -> r.getId().equals(rep.getResponseId()))
                            .forEach(rep -> reportRepo.deleteById(rep.getId()));
                    responseRepo.deleteById(r.getId());
                });

        // 2. Удаляем все акции этого пользователя (как координатора), их задачи, отклики и отчёты
        campaignRepo.findAll().stream()
                .filter(c -> id.equals(c.getCoordinatorId()))
                .forEach(c -> {
                    taskRepo.findAll().stream()
                            .filter(t -> c.getId().equals(t.getCampaignId()))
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
                    campaignRepo.deleteById(c.getId());
                });

        userRepo.deleteById(id);
    }
}
