package ru.rbpo.lab1.model;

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

    @Column(nullable = false, unique = true) // Уникальный email (нельзя зарегистрировать два одинаковых)
    private String email;

    @Column(nullable = false) // Роль: VOLUNTEER (волонтёр) или COORDINATOR (координатор)
    private String role;

    // Пустой конструктор обязателен для работы JPA / Hibernate
    public User() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
