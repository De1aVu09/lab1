package ru.rbpo.lab1.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.repository.UserRepository;

import java.util.List;

// Сервис связывает нашу таблицу users из БД со встроенной системой аутентификации Spring Security
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Ищем пользователя в базе данных по email (в нашей системе email выступает как логин)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email " + email + " не найден"));

        // Приводим роль из БД к формату Spring Security (добавляем префикс ROLE_, если его ещё нет)
        String roleName = user.getRole().startsWith("ROLE_")
                ? user.getRole()
                : "ROLE_" + user.getRole();

        // Формируем объект UserDetails с учётом пароля, ролей и состояния учётной записи
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority(roleName)))
                .disabled(!user.isEnabled()) // Если enabled == false, вход будет запрещён (DisabledException)
                .accountLocked(!user.isAccountNonLocked()) // Если accountNonLocked == false, вход запрещён (LockedException)
                .build();
    }
}
