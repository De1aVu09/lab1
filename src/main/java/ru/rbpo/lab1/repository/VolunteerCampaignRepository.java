package ru.rbpo.lab1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.VolunteerCampaign;
import java.util.List;

@Repository
public interface VolunteerCampaignRepository extends JpaRepository<VolunteerCampaign, Long> {
    List<VolunteerCampaign> findByCoordinator_Id(Long coordinatorId);
}
