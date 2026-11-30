package ru.rbpo.lab1.repository;

import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.VolunteerResponse;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository // Хранилище для откликов волонтёров
public class VolunteerResponseRepository {
    private final Map<Long, VolunteerResponse> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    // Получить все отклики
    public List<VolunteerResponse> findAll() {
        return new ArrayList<>(storage.values());
    }

    // Найти отклик по ID
    public Optional<VolunteerResponse> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    // Сохранить или обновить отклик
    public VolunteerResponse save(VolunteerResponse response) {
        if (response.getId() == null) {
            response.setId(idGenerator.getAndIncrement());
        }
        storage.put(response.getId(), response);
        return response;
    }

    // Удалить отклик по ID
    public void deleteById(Long id) {
        storage.remove(id);
    }

    // Проверить существование отклика
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }
}
