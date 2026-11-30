package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.ParticipationReport;
import ru.rbpo.lab1.repository.ParticipationReportRepository;
import ru.rbpo.lab1.repository.VolunteerResponseRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service // Бизнес-логика для отчётов об участии
public class ParticipationReportService {
    private final ParticipationReportRepository reportRepo;
    private final VolunteerResponseRepository responseRepo;

    public ParticipationReportService(ParticipationReportRepository reportRepo,
                                      VolunteerResponseRepository responseRepo) {
        this.reportRepo = reportRepo;
        this.responseRepo = responseRepo;
    }

    public List<ParticipationReport> getAll() {
        return reportRepo.findAll();
    }

    public ParticipationReport getById(Long id) {
        return reportRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отчёт не найден"));
    }

    public ParticipationReport create(ParticipationReport report) {
        // Нельзя создать отчёт без существующего отклика
        if (report.getResponseId() == null || !responseRepo.existsById(report.getResponseId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отклик не найден");
        }
        report.setId(null);
        // Время отправки отчёта задаётся сервером
        report.setSubmittedAt(LocalDateTime.now());
        return reportRepo.save(report);
    }

    public ParticipationReport update(Long id, ParticipationReport patch) {
        ParticipationReport existing = getById(id);
        if (patch.getActualHours() != null) existing.setActualHours(patch.getActualHours());
        if (patch.getConfirmationStatus() != null) existing.setConfirmationStatus(patch.getConfirmationStatus());
        if (patch.getResponseId() != null) {
            if (!responseRepo.existsById(patch.getResponseId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отклик не найден");
            }
            existing.setResponseId(patch.getResponseId());
        }
        return reportRepo.save(existing);
    }

    public void delete(Long id) {
        if (!reportRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Отчёт не найден");
        }
        reportRepo.deleteById(id);
    }
}
