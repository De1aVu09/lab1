package ru.rbpo.lab1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.VolunteerResponse;
import java.util.List;

@Repository
public interface VolunteerResponseRepository extends JpaRepository<VolunteerResponse, Long> {
    long countByTask_IdAndAdmissionStatus(Long taskId, String admissionStatus);
    boolean existsByTask_IdAndVolunteer_Id(Long taskId, Long volunteerId);
    List<VolunteerResponse> findByTask_Id(Long taskId);
}
