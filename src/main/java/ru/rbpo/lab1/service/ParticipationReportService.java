package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.ParticipationReport;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.model.VolunteerResponse;
import ru.rbpo.lab1.model.VolunteerTask;
import ru.rbpo.lab1.repository.ParticipationReportRepository;
import ru.rbpo.lab1.repository.VolunteerCampaignRepository;
import ru.rbpo.lab1.repository.VolunteerResponseRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ParticipationReportService {
    private final ParticipationReportRepository reportRepo;
    private final VolunteerResponseRepository responseRepo;
    private final VolunteerCampaignRepository campaignRepo;

    public ParticipationReportService(ParticipationReportRepository reportRepo,
                                      VolunteerResponseRepository responseRepo,
                                      VolunteerCampaignRepository campaignRepo) {
        this.reportRepo = reportRepo;
        this.responseRepo = responseRepo;
        this.campaignRepo = campaignRepo;
    }

    public List<ParticipationReport> getAll() {
        return reportRepo.findAll();
    }

    public ParticipationReport getById(Long id) {
        return reportRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отчёт не найден"));
    }

    @Transactional
    public ParticipationReport create(ParticipationReport report) {
        return submitReport(report);
    }

    // БИЗНЕС-ОПЕРАЦИЯ 4: Отправка отчёта об участии волонтёром (только по одобренному отклику)
    @Transactional
    public ParticipationReport submitReport(ParticipationReport report) {
        if (report.getResponseId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не указан ID отклика (responseId)");
        }
        VolunteerResponse response = responseRepo.findById(report.getResponseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отклик не найден"));

        // Бизнес-правило 1: отчёт можно сдать только по одобренному отклику
        if (!"APPROVED".equals(response.getAdmissionStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Нельзя сдать отчёт: ваш отклик не одобрен (статус: " + response.getAdmissionStatus() + ")");
        }
        // Бизнес-правило 2: нельзя сдать два отчёта по одному отклику
        if (reportRepo.existsByResponse_Id(response.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Отчёт по этому отклику уже отправлен");
        }
        // Бизнес-правило 3: часы должны быть больше 0
        if (report.getActualHours() == null || report.getActualHours() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество отработанных часов должно быть больше 0");
        }

        report.setId(null);
        report.setResponse(response);
        report.setConfirmationStatus("SUBMITTED");
        report.setSubmittedAt(LocalDateTime.now());
        return reportRepo.save(report);
    }

    // БИЗНЕС-ОПЕРАЦИЯ 5: Подтверждение отчёта координатором + автозавершение акции, если все отчёты сданы и проверены
    @Transactional
    public ParticipationReport confirmReport(Long reportId) {
        ParticipationReport report = getById(reportId);

        if (!"SUBMITTED".equals(report.getConfirmationStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Подтвердить можно только отчёт в статусе SUBMITTED");
        }

        // 1. Подтверждаем отчёт
        report.setConfirmationStatus("CONFIRMED");
        ParticipationReport savedReport = reportRepo.save(report);

        // 2. Проверяем, все ли одобренные участники этой акции сдали и подтвердили отчёты
        VolunteerCampaign campaign = report.getResponse().getTask().getCampaign();
        boolean allApprovedConfirmed = true;
        int approvedCount = 0;

        for (VolunteerTask task : campaign.getTasks()) {
            List<VolunteerResponse> responses = responseRepo.findByTask_Id(task.getId());
            for (VolunteerResponse r : responses) {
                if ("APPROVED".equals(r.getAdmissionStatus())) {
                    approvedCount++;
                    ParticipationReport rep = reportRepo.findByResponse_Id(r.getId()).orElse(null);
                    if (rep == null || !"CONFIRMED".equals(rep.getConfirmationStatus())) {
                        allApprovedConfirmed = false;
                        break;
                    }
                }
            }
        }

        // Если есть хотя бы 1 одобренный участник и все отчёты подтверждены — закрываем акцию
        if (approvedCount > 0 && allApprovedConfirmed) {
            campaign.setStatus("COMPLETED");
            campaignRepo.save(campaign);
        }

        return savedReport;
    }

    @Transactional
    public ParticipationReport update(Long id, ParticipationReport patch) {
        ParticipationReport existing = getById(id);
        if (patch.getActualHours() != null) existing.setActualHours(patch.getActualHours());
        if (patch.getConfirmationStatus() != null) existing.setConfirmationStatus(patch.getConfirmationStatus());
        return reportRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        ParticipationReport existing = getById(id);
        reportRepo.delete(existing);
    }
}
