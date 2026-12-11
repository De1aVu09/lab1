package ru.rbpo.lab1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rbpo.lab1.model.ParticipationReport;
import java.util.Optional;

@Repository
public interface ParticipationReportRepository extends JpaRepository<ParticipationReport, Long> {
    boolean existsByResponse_Id(Long responseId);
    Optional<ParticipationReport> findByResponse_Id(Long responseId);
}
