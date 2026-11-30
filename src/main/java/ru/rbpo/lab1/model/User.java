package ru.rbpo.lab1.model;

// Модель пользователя (может быть волонтёром или координатором акции)
public class User {
    private Long id;          // Уникальный номер пользователя
    private String fullName;  // ФИО пользователя
    private String email;     // Электронная почта
    private String role;      // Роль: VOLUNTEER (волонтёр) или COORDINATOR (координатор)

    // Геттеры и сеттеры нужны Spring, чтобы превращать объект в JSON и обратно
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
