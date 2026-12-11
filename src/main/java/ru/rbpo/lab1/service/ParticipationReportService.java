package ru.rbpo.lab1.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.rbpo.lab1.model.ParticipationReport;
import ru.rbpo.lab1.model.User;
import ru.rbpo.lab1.model.VolunteerCampaign;
import ru.rbpo.lab1.model.VolunteerResponse;
import ru.rbpo.lab1.model.VolunteerTask;
import ru.rbpo.lab1.repository.ParticipationReportRepository;
import ru.rbpo.lab1.repository.UserRepository;
import ru.rbpo.lab1.repository.VolunteerCampaignRepository;
import ru.rbpo.lab1.repository.VolunteerResponseRepository;

import java.util.List;

@Service
public class ParticipationReportService {

    private final ParticipationReportRepository reportRepo;
    private final VolunteerResponseRepository responseRepo;
    private final VolunteerCampaignRepository campaignRepo;
    private final UserRepository userRepo;

    public ParticipationReportService(ParticipationReportRepository reportRepo,
                                      VolunteerResponseRepository responseRepo,
                                      VolunteerCampaignRepository campaignRepo,
                                      UserRepository userRepo) {
        this.reportRepo = reportRepo;
        this.responseRepo = responseRepo;
        this.campaignRepo = campaignRepo;
        this.userRepo = userRepo;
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

    // БИЗНЕС-ОПЕРАЦИЯ 4: Отправка отчёта об участии волонтёром
    @Transactional
    public ParticipationReport submitReport(ParticipationReport request) {
        if (request.getResponseId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Необходимо указать responseId");
        }
        if (request.getActualHours() == null || request.getActualHours() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество отработанных часов должно быть больше 0");
        }

        VolunteerResponse response = responseRepo.findById(request.getResponseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отклик не найден"));

        // Контекст: отчёт по отклику может отправить только сам волонтёр, подавший этот отклик
        User currentUser = getCurrentUser();
        if (response.getVolunteer() == null || !response.getVolunteer().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Отправить отчёт может только волонтёр, которому принадлежит эта заявка");
        }

        if (!"APPROVED".equals(response.getAdmissionStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Отчёт можно сдать только по одобренному отклику (APPROVED)");
        }

        if (reportRepo.findByResponse_Id(response.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Отчёт по этому отклику уже отправлен");
        }

        ParticipationReport report = new ParticipationReport();
        report.setResponse(response);
        report.setActualHours(request.getActualHours());
        report.setConfirmationStatus("SUBMITTED");
        return reportRepo.save(report);
    }

    // БИЗНЕС-ОПЕРАЦИЯ 5: Подтверждение отчёта координатором и автозавершение акции
    @Transactional
    public ParticipationReport confirmReport(Long reportId) {
        ParticipationReport report = getById(reportId);
        VolunteerCampaign campaign = report.getResponse().getTask().getCampaign();

        // Контекст: подтвердить отчёт может только координатор, создавший эту акцию (или ADMIN)
        checkCampaignOwnerOrAdmin(campaign);

        if (!"SUBMITTED".equals(report.getConfirmationStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Подтверждать можно только отчёт в статусе SUBMITTED");
        }

        // 1. Подтверждаем отчёт
        report.setConfirmationStatus("CONFIRMED");
        ParticipationReport savedReport = reportRepo.save(report);

        // 2. Проверяем, все ли одобренные участники этой акции сдали и подтвердили отчёты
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
        checkCampaignOwnerOrAdmin(existing.getResponse().getTask().getCampaign());

        if (patch.getActualHours() != null) existing.setActualHours(patch.getActualHours());
        if (patch.getConfirmationStatus() != null) existing.setConfirmationStatus(patch.getConfirmationStatus());
        return reportRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        ParticipationReport existing = getById(id);
        checkCampaignOwnerOrAdmin(existing.getResponse().getTask().getCampaign());
        reportRepo.delete(existing);
    }

    private void checkCampaignOwnerOrAdmin(VolunteerCampaign campaign) {
        User currentUser = getCurrentUser();
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = campaign != null && campaign.getCoordinator() != null
                && campaign.getCoordinator().getId().equals(currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Подтверждать или изменять отчёты может только координатор этой акции");
        }
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
    }
}
