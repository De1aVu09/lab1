package ru.rbpo.lab1.repository;

import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.VolunteerTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository // Хранилище для задач внутри акций
public class VolunteerTaskRepository {
    private final Map<Long, VolunteerTask> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    // Получить список всех задач
    public List<VolunteerTask> findAll() {
        return new ArrayList<>(storage.values());
    }

    // Найти задачу по ID
    public Optional<VolunteerTask> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    // Сохранить или обновить задачу
    public VolunteerTask save(VolunteerTask task) {
        if (task.getId() == null) {
            task.setId(idGenerator.getAndIncrement());
        }
        storage.put(task.getId(), task);
        return task;
    }

    // Удалить задачу по ID
    public void deleteById(Long id) {
        storage.remove(id);
    }

    // Проверить существование задачи
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }
}
