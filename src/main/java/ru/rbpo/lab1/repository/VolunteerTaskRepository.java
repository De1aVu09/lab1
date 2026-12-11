package ru.rbpo.lab1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.VolunteerTask;
import java.util.List;

@Repository
public interface VolunteerTaskRepository extends JpaRepository<VolunteerTask, Long> {
    List<VolunteerTask> findByCampaign_Id(Long campaignId);
}
