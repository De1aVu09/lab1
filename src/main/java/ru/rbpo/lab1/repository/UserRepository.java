package ru.rbpo.lab1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Проверка, занят ли email (пригодится для валидации)
    boolean existsByEmail(String email);
}
