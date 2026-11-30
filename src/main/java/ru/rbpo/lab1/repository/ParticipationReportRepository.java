package ru.rbpo.lab1.repository;

import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.ParticipationReport;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository // Хранилище для отчётов об участии
public class ParticipationReportRepository {
    private final Map<Long, ParticipationReport> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    // Получить все отчёты
    public List<ParticipationReport> findAll() {
        return new ArrayList<>(storage.values());
    }

    // Найти отчёт по ID
    public Optional<ParticipationReport> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    // Сохранить или обновить отчёт
    public ParticipationReport save(ParticipationReport report) {
        if (report.getId() == null) {
            report.setId(idGenerator.getAndIncrement());
        }
        storage.put(report.getId(), report);
        return report;
    }

    // Удалить отчёт по ID
    public void deleteById(Long id) {
        storage.remove(id);
    }

    // Проверить существование отклика
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }
}
