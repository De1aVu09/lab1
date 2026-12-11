package ru.rbpo.lab1.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.repository.UserRepository;

// Создаёт стартовые учётные записи (ADMIN и два COORDINATOR), если их ещё нет в базе данных
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDefaultUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@volunteer.ru")) {
                User admin = new User();
                admin.setFullName("Системный Администратор");
                admin.setEmail("admin@volunteer.ru");
                admin.setPassword(passwordEncoder.encode("Admin123!"));
                admin.setRole("ADMIN");
                admin.setEnabled(true);
                admin.setAccountNonLocked(true);
                userRepository.save(admin);
            }

            if (!userRepository.existsByEmail("coord@volunteer.ru")) {
                User coordinator = new User();
                coordinator.setFullName("Иванов Иван (Координатор)");
                coordinator.setEmail("coord@volunteer.ru");
                coordinator.setPassword(passwordEncoder.encode("Coord123!"));
                coordinator.setRole("COORDINATOR");
                coordinator.setEnabled(true);
                coordinator.setAccountNonLocked(true);
                userRepository.save(coordinator);
            }

            if (!userRepository.existsByEmail("coord2@volunteer.ru")) {
                User coordinator2 = new User();
                coordinator2.setFullName("Смирнов Алексей (Координатор 2)");
                coordinator2.setEmail("coord2@volunteer.ru");
                coordinator2.setPassword(passwordEncoder.encode("Coord123!"));
                coordinator2.setRole("COORDINATOR");
                coordinator2.setEnabled(true);
                coordinator2.setAccountNonLocked(true);
                userRepository.save(coordinator2);
            }
        };
    }
}
