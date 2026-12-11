package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.repository.UserRepository;
import ru.rbpo.lab1.repository.VolunteerCampaignRepository;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepo;
    private final VolunteerCampaignRepository campaignRepo;

    public UserService(UserRepository userRepo, VolunteerCampaignRepository campaignRepo) {
        this.userRepo = userRepo;
        this.campaignRepo = campaignRepo;
    }

    public List<User> getAll() {
        return userRepo.findAll();
    }

    public User getById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    @Transactional
    public User create(User user) {
        if (user.getEmail() == null || userRepo.existsByEmail(user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email не указан или уже занят");
        }
        if (user.getRole() == null || (!user.getRole().equals("VOLUNTEER") && !user.getRole().equals("COORDINATOR"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Роль должна быть VOLUNTEER или COORDINATOR");
        }
        user.setId(null);
        return userRepo.save(user);
    }

    @Transactional
    public User update(Long id, User patch) {
        User existing = getById(id);
        if (patch.getFullName() != null) existing.setFullName(patch.getFullName());
        if (patch.getEmail() != null) existing.setEmail(patch.getEmail());
        if (patch.getRole() != null) existing.setRole(patch.getRole());
        return userRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
        }
        // Удаляем акции координатора (каскад БД удалит задачи, отклики и отчёты)
        campaignRepo.deleteAll(campaignRepo.findByCoordinator_Id(id));
        userRepo.deleteById(id);
    }
}
