package ru.rbpo.lab1.repository;

import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.User;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository // Сообщаем Spring, что это класс-хранилище данных
public class UserRepository {
    // Словарь в памяти: ключ — ID пользователя, значение — сам объект User
    private final Map<Long, User> storage = new ConcurrentHashMap<>();
    // Счётчик для автоматической выдачи новых ID (1, 2, 3...)
    private final AtomicLong idGenerator = new AtomicLong(1);

    // Вернуть список всех пользователей
    public List<User> findAll() {
        return new ArrayList<>(storage.values());
    }

    // Найти одного пользователя по его ID
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    // Сохранить нового пользователя или обновить существующего
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(idGenerator.getAndIncrement()); // Выдаём новый ID, если его ещё нет
        }
        storage.put(user.getId(), user);
        return user;
    }

    // Удалить пользователя по ID
    public void deleteById(Long id) {
        storage.remove(id);
    }

    // Проверить, существует ли пользователь с таким ID
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }
}
