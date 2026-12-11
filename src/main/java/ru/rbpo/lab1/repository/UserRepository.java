package ru.rbpo.lab1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Проверка, занят ли email (пригодится для валидации при регистрации)
    boolean existsByEmail(String email);

    // Поиск пользователя по email для аутентификации в Spring Security
    Optional<User> findByEmail(String email);
}
