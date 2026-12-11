package ru.rbpo.lab1.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

// @Entity говорит Spring и Hibernate, что этот класс соответствует таблице в базе данных
@Entity
// Называем таблицу "users", так как слово "user" зарезервировано в PostgreSQL
@Table(name = "users")
public class User {

    @Id // Первичный ключ таблицы
    @GeneratedValue(strategy = GenerationType.IDENTITY) // База сама генерирует ID (1, 2, 3...)
    private Long id;

    @Column(nullable = false) // Поле не может быть пустым (NOT NULL в БД)
    private String fullName;

    @Column(nullable = false, unique = true) // Уникальный email (используется как логин при входе)
    private String email;

    // WRITE_ONLY означает, что пароль можно принять в JSON, но он НИКОГДА не вернётся в ответе API
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false) // В базе хранится только BCrypt-хеш пароля
    private String password;

    @Column(nullable = false) // Роль: VOLUNTEER (волонтёр), COORDINATOR (координатор) или ADMIN
    private String role;

    // Состояние учётной записи 1: активен ли аккаунт (если false — вход запрещён)
    @Column(nullable = false)
    private boolean enabled = true;

    // Состояние учётной записи 2: не заблокирован ли аккаунт (если false — вход запрещён)
    @Column(nullable = false)
    private boolean accountNonLocked = true;

    // Пустой конструктор обязателен для работы JPA / Hibernate
    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    public void setAccountNonLocked(boolean accountNonLocked) {
        this.accountNonLocked = accountNonLocked;
    }
}
