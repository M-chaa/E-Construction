package com.econstruction.service.impl;

import com.econstruction.constants.MessageKeys;
import com.econstruction.constants.ReportConstants;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.entity.Report;
import com.econstruction.entity.User;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.exception.BadRequestException;
import com.econstruction.exception.ResourceNotFoundException;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.ReportRepository;
import com.econstruction.service.ReportDownloadService;
import com.econstruction.utils.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportDownloadServiceImpl implements ReportDownloadService {

    private final BuildingPermitApplicationRepository applicationRepository;
    private final ReportRepository reportRepository;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional(readOnly = true)
    public Resource downloadMyReport(Long applicationId, PreferredLanguage language) {
        Citizen citizen = connectedCitizen();
        BuildingPermitApplication application = applicationRepository.findWithDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND));
        if (!Objects.equals(application.getCitizen().getId(), citizen.getId())) {
            throw new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND);
        }
        return reportResource(applicationId, language);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadReport(Long applicationId, PreferredLanguage language) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND);
        }
        return reportResource(applicationId, language);
    }

    private Resource reportResource(Long applicationId, PreferredLanguage language) {
        Report report = reportRepository.findByApplication_IdAndLanguage(applicationId, language)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.REPORT_NOT_FOUND));
        String reportPath = report.getPdfPath();
        if (reportPath == null || reportPath.isBlank()) {
            reportPath = report.getFilePath();
        }
        if (reportPath == null || reportPath.isBlank()) {
            throw new ResourceNotFoundException(MessageKeys.REPORT_FILE_NOT_FOUND);
        }
        Path path = Path.of(reportPath);
        Resource resource = new PathResource(path);
        if (!Files.exists(path) || !Files.isReadable(path)) {
            throw new ResourceNotFoundException(MessageKeys.REPORT_FILE_NOT_FOUND);
        }
        log.info(ReportConstants.LOG_SERVING_REPORT, applicationId, language);
        return resource;
    }

    private Citizen connectedCitizen() {
        User user = currentUserProvider.currentUser();
        if (user instanceof Citizen citizen) {
            return citizen;
        }
        throw new BadRequestException(MessageKeys.USER_NOT_CITIZEN);
    }
}
