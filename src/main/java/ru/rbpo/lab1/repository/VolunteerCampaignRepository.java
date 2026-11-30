package ru.rbpo.lab1.repository;

import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.VolunteerCampaign;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository // Хранилище для волонтёрских акций
public class VolunteerCampaignRepository {
    private final Map<Long, VolunteerCampaign> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    // Получить все акции
    public List<VolunteerCampaign> findAll() {
        return new ArrayList<>(storage.values());
    }

    // Найти акцию по ID
    public Optional<VolunteerCampaign> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    // Сохранить или обновить акцию
    public VolunteerCampaign save(VolunteerCampaign campaign) {
        if (campaign.getId() == null) {
            campaign.setId(idGenerator.getAndIncrement());
        }
        storage.put(campaign.getId(), campaign);
        return campaign;
    }

    // Удалить акцию по ID
    public void deleteById(Long id) {
        storage.remove(id);
    }

    // Проверить существование акции
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }
}
