package com.econstruction.service.impl;

import com.econstruction.constants.AppProperties;
import com.econstruction.constants.Messages;
import com.econstruction.constants.MessageKeys;
import com.econstruction.constants.ReportConstants;
import com.econstruction.dto.report.BilingualReportResponse;
import com.econstruction.dto.report.ReportResponse;
import com.econstruction.entity.ApplicationHistory;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.entity.Notification;
import com.econstruction.entity.Report;
import com.econstruction.enums.ApplicationStatus;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.exception.BadRequestException;
import com.econstruction.exception.ResourceNotFoundException;
import com.econstruction.mapper.ReportMapper;
import com.econstruction.repository.ApplicationHistoryRepository;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.NotificationRepository;
import com.econstruction.repository.ReportRepository;
import com.econstruction.service.EmailService;
import com.econstruction.service.ReportGenerationService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.DefaultJasperReportsContext;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPropertiesUtil;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportGenerationServiceImpl implements ReportGenerationService {

    private static final List<PreferredLanguage> REPORT_LANGUAGES = List.of(
            PreferredLanguage.FRENCH,
            PreferredLanguage.ARABIC
    );

    private final BuildingPermitApplicationRepository applicationRepository;
    private final ReportRepository reportRepository;
    private final ReportMapper reportMapper;
    private final ApplicationHistoryRepository historyRepository;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    @Value(AppProperties.STORAGE_REPORTS_DIR)
    private Path reportsDir;

    @PostConstruct
    void logJasperReportsRuntime() {
        log.info(ReportConstants.LOG_JASPER_RUNTIME_VERSION, JasperReport.class.getPackage().getImplementationVersion());
        String compiler = JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance())
                .getProperty(ReportConstants.JAVA_COMPILER_PROPERTY);
        log.info(ReportConstants.LOG_JASPER_JAVA_COMPILER, compiler);
    }

    @Override
    @Transactional
    public BilingualReportResponse generateBuildingPermitReport(Long applicationId) {
        BuildingPermitApplication application = applicationRepository.findWithReportByIdForUpdate(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND));
        Map<PreferredLanguage, Report> existingReports = existingReports(application);
        boolean firstGeneration = existingReports.isEmpty();

        if (hasReadableBilingualReports(existingReports)) {
            log.info(ReportConstants.LOG_REPORT_ALREADY_EXISTS, applicationId);
            completeApplicationIfNeeded(application);
            return response(applicationId, false, existingReports.values());
        }
        if (application.getStatus() != ApplicationStatus.APPROVED
                && application.getStatus() != ApplicationStatus.COMPLETED) {
            throw new BadRequestException(MessageKeys.APPLICATION_REPORT_ONLY_FOR_APPROVED);
        }

        log.info(ReportConstants.LOG_GENERATING_BILINGUAL_REPORTS, applicationId);
        LocalDateTime generatedAt = LocalDateTime.now();
        Path applicationReportsDir = reportsDir.resolve(String.valueOf(applicationId)).normalize();
        ensureValidReportPath(applicationReportsDir);

        List<GeneratedReportFile> generatedFiles = new ArrayList<>();
        try {
            Files.createDirectories(applicationReportsDir);
            for (PreferredLanguage language : REPORT_LANGUAGES) {
                generatedFiles.add(generateReportForLanguage(
                        application,
                        generatedAt,
                        language,
                        applicationReportsDir
                ));
            }

            List<Report> reports = prepareReportEntities(application, existingReports, generatedFiles, generatedAt);
            List<Report> savedReports = reportRepository.saveAllAndFlush(reports);
            publishGeneratedFiles(generatedFiles);
            savedReports.forEach(report -> application.getReports().add(report));
            completeApplicationAfterGeneration(application, generatedAt);

            if (firstGeneration) {
                sendLocalizedEmail(application, generatedFiles);
            }

            log.info(ReportConstants.LOG_REPORT_GENERATED, applicationId);
            return response(applicationId, true, savedReports);
        } catch (IOException | JRException | RuntimeException ex) {
            cleanupTemporaryFiles(generatedFiles);
            log.error(ReportConstants.LOG_REPORT_GENERATION_FAILED, applicationId, ex);
            if (ex instanceof BadRequestException badRequestException) {
                throw badRequestException;
            }
            throw new BadRequestException(MessageKeys.REPORT_GENERATION_FAILED, ex.getMessage());
        }
    }

    private GeneratedReportFile generateReportForLanguage(
            BuildingPermitApplication application,
            LocalDateTime generatedAt,
            PreferredLanguage language,
            Path applicationReportsDir
    ) throws IOException, JRException {
        String templatePath = resolveReportTemplate(language);
        ClassPathResource template = new ClassPathResource(templatePath);
        boolean templateExists = template.exists();
        String fileName = reportFileName(application, language);
        Path target = applicationReportsDir.resolve(fileName).normalize();
        ensureValidReportPath(target);

        log.info(ReportConstants.LOG_REPORT_GENERATION_CONTEXT, application.getId(), language, templatePath);
        log.info(ReportConstants.LOG_REPORT_TEMPLATE_EXISTS, templatePath, templateExists);
        if (!templateExists) {
            throw new IllegalStateException("Report template not found: " + templatePath);
        }

        Path temporary = Files.createTempFile(applicationReportsDir, language.getCode() + "-", ".pdf.tmp");
        try (InputStream inputStream = template.getInputStream()) {
            JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    jasperReport,
                    parameters(application, generatedAt, language),
                    new JREmptyDataSource()
            );
            JasperExportManager.exportReportToPdfFile(jasperPrint, temporary.toString());
        } catch (IOException | JRException | RuntimeException ex) {
            Files.deleteIfExists(temporary);
            throw ex;
        }

        log.info(ReportConstants.LOG_GENERATED_LOCALIZED_REPORT, application.getId(), language, target.toAbsolutePath());
        return new GeneratedReportFile(language, temporary, target, fileName);
    }

    private List<Report> prepareReportEntities(
            BuildingPermitApplication application,
            Map<PreferredLanguage, Report> existingReports,
            List<GeneratedReportFile> generatedFiles,
            LocalDateTime generatedAt
    ) {
        return generatedFiles.stream().map(file -> {
            Report report = existingReports.getOrDefault(file.language(), new Report());
            report.setReference(reportReference(application, file.language()));
            report.setFileName(file.fileName());
            report.setFilePath(file.target().toString());
            report.setPdfPath(file.target().toString());
            report.setGeneratedAt(generatedAt);
            report.setLanguage(file.language());
            report.setApplication(application);
            return report;
        }).toList();
    }

    private void publishGeneratedFiles(List<GeneratedReportFile> generatedFiles) throws IOException {
        for (GeneratedReportFile file : generatedFiles) {
            try {
                Files.move(
                        file.temporary(),
                        file.target(),
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(file.temporary(), file.target(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private void sendLocalizedEmail(
            BuildingPermitApplication application,
            List<GeneratedReportFile> generatedFiles
    ) {
        PreferredLanguage recipientLanguage = resolvePreferredLanguage(application.getCitizen());
        GeneratedReportFile attachment = generatedFiles.stream()
                .filter(file -> file.language() == recipientLanguage)
                .findFirst()
                .orElseThrow();
        try {
            log.info(ReportConstants.LOG_EMAIL_SERVICE_CALL, application.getId(), application.getCitizen().getEmail());
            emailService.sendApprovedApplicationEmail(application, attachment.target().toFile());
            log.info(ReportConstants.LOG_EMAIL_SENT, application.getId());
        } catch (RuntimeException ex) {
            log.warn(ReportConstants.LOG_EMAIL_FAILED, application.getId(), ex);
        }
    }

    private Map<PreferredLanguage, Report> existingReports(BuildingPermitApplication application) {
        Map<PreferredLanguage, Report> reports = new EnumMap<>(PreferredLanguage.class);
        reportRepository.findAllByApplication_IdOrderByLanguageAsc(application.getId()).stream()
                .filter(report -> report.getLanguage() != null)
                .forEach(report -> reports.put(report.getLanguage(), report));
        return reports;
    }

    private boolean hasReadableBilingualReports(Map<PreferredLanguage, Report> reports) {
        return REPORT_LANGUAGES.stream().allMatch(language -> {
            Report report = reports.get(language);
            if (report == null) {
                return false;
            }
            Path path = reportPath(report);
            return path != null && Files.exists(path) && Files.isReadable(path);
        });
    }

    private void completeApplicationAfterGeneration(
            BuildingPermitApplication application,
            LocalDateTime generatedAt
    ) {
        if (application.getStatus() == ApplicationStatus.COMPLETED) {
            return;
        }
        ApplicationStatus previousStatus = application.getStatus();
        application.setStatus(ApplicationStatus.COMPLETED);
        application.setUpdatedAt(generatedAt);
        saveHistory(
                application,
                previousStatus,
                ApplicationStatus.COMPLETED,
                ReportConstants.ACTION_REPORT_GENERATED,
                Messages.REPORT_GENERATED_COMMENT
        );
        notifyCitizen(
                application,
                Messages.PERMIT_GENERATED_TITLE,
                Messages.CITIZEN_PERMIT_AVAILABLE_PREFIX
                        + application.getReference()
                        + Messages.CITIZEN_PERMIT_AVAILABLE_SUFFIX
        );
        applicationRepository.save(application);
    }

    private void completeApplicationIfNeeded(BuildingPermitApplication application) {
        if (application.getStatus() == ApplicationStatus.APPROVED) {
            completeApplicationAfterGeneration(application, LocalDateTime.now());
        }
    }

    private BilingualReportResponse response(Long applicationId, boolean generated, Iterable<Report> reports) {
        List<ReportResponse> items = new ArrayList<>();
        reports.forEach(report -> items.add(reportMapper.toResponse(report)));
        return new BilingualReportResponse(applicationId, generated, items);
    }

    private String reportFileName(BuildingPermitApplication application, PreferredLanguage language) {
        return application.getReference()
                + ReportConstants.REPORT_FILE_INFIX
                + reportFileSuffix(language);
    }

    private String reportReference(BuildingPermitApplication application, PreferredLanguage language) {
        return application.getReference()
                + ReportConstants.REPORT_FILE_INFIX
                + reportReferenceSuffix(language);
    }

    private String reportFileSuffix(PreferredLanguage language) {
        return language == PreferredLanguage.ARABIC
                ? ReportConstants.ARABIC_REPORT_SUFFIX
                : ReportConstants.FRENCH_REPORT_SUFFIX;
    }

    private String reportReferenceSuffix(PreferredLanguage language) {
        return language == PreferredLanguage.ARABIC
                ? ReportConstants.ARABIC_REPORT_REFERENCE_SUFFIX
                : ReportConstants.FRENCH_REPORT_REFERENCE_SUFFIX;
    }

    private void ensureValidReportPath(Path path) {
        Path root = reportsDir.toAbsolutePath().normalize();
        Path absolutePath = path.toAbsolutePath().normalize();
        if (!absolutePath.startsWith(root)) {
            throw new BadRequestException(MessageKeys.REPORT_INVALID_PATH);
        }
    }

    private Path reportPath(Report report) {
        String path = report.getFilePath();
        if (path == null || path.isBlank()) {
            path = report.getPdfPath();
        }
        return path == null || path.isBlank() ? null : Path.of(path);
    }

    private void cleanupTemporaryFiles(List<GeneratedReportFile> generatedFiles) {
        generatedFiles.forEach(file -> {
            try {
                Files.deleteIfExists(file.temporary());
            } catch (IOException ex) {
                log.warn("Unable to delete temporary report file {}", file.temporary(), ex);
            }
        });
    }

    String resolveReportTemplate(PreferredLanguage language) {
        return language == PreferredLanguage.ARABIC
                ? ReportConstants.ARABIC_TEMPLATE_PATH
                : ReportConstants.FRENCH_TEMPLATE_PATH;
    }

    private PreferredLanguage resolvePreferredLanguage(Citizen citizen) {
        return citizen != null && citizen.getPreferredLanguage() != null
                ? citizen.getPreferredLanguage()
                : PreferredLanguage.FRENCH;
    }

    Map<String, Object> parameters(
            BuildingPermitApplication application,
            LocalDateTime generatedAt,
            PreferredLanguage language
    ) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ReportConstants.PARAM_APPLICATION_REFERENCE, value(application.getReference()));
        parameters.put(ReportConstants.PARAM_CITIZEN_NAME, value(application.getCitizen().getFirstName()) + " " + value(application.getCitizen().getLastName()));
        parameters.put(ReportConstants.PARAM_CITIZEN_EMAIL, value(application.getCitizen().getEmail()));
        parameters.put(ReportConstants.PARAM_MUNICIPALITY, value(application.getCitizen().getMunicipality()));
        parameters.put(ReportConstants.PARAM_LAND_ADDRESS, value(application.getLandAddress()));
        parameters.put(ReportConstants.PARAM_LAND_AREA, formatArea(application.getLandArea(), language));
        parameters.put(ReportConstants.PARAM_WORK_TYPE, value(application.getWorkType()));
        parameters.put(ReportConstants.PARAM_PROJECT_DESCRIPTION, value(application.getProjectDescription()));
        parameters.put(ReportConstants.PARAM_SUBMISSION_DATE, formatDate(application.getCreatedAt()));
        parameters.put(ReportConstants.PARAM_APPROVAL_DATE, formatDate(application.getUpdatedAt()));
        parameters.put(ReportConstants.PARAM_STATUS, formatStatus(application.getStatus(), language));
        parameters.put(ReportConstants.PARAM_GENERATED_AT, formatDate(generatedAt));
        parameters.put(ReportConstants.PARAM_LAND_AREA_DISPLAY, formatArea(application.getLandArea(), language));
        parameters.put(ReportConstants.PARAM_CREATED_AT_DISPLAY, formatDate(application.getCreatedAt()));
        parameters.put(ReportConstants.PARAM_APPROVED_AT_DISPLAY, formatDate(application.getUpdatedAt()));
        parameters.put(ReportConstants.PARAM_GENERATED_AT_DISPLAY, formatDate(generatedAt));
        parameters.put(ReportConstants.PARAM_DECISION_DISPLAY, formatStatus(application.getStatus(), language));
        return parameters;
    }

    private void saveHistory(
            BuildingPermitApplication application,
            ApplicationStatus previousStatus,
            ApplicationStatus newStatus,
            String action,
            String comment
    ) {
        ApplicationHistory history = new ApplicationHistory();
        history.setApplication(application);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setAction(action);
        history.setComment(comment);
        history.setCreatedAt(LocalDateTime.now());
        historyRepository.save(history);
    }

    private void notifyCitizen(BuildingPermitApplication application, String title, String message) {
        Notification notification = new Notification();
        notification.setRecipient(application.getCitizen());
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    private String formatDate(LocalDateTime value) {
        if (value == null) {
            return ReportConstants.EMPTY_VALUE;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                ReportConstants.DATE_TIME_PATTERN,
                Locale.FRENCH
        );
        return value.format(formatter);
    }

    private String formatArea(BigDecimal area, PreferredLanguage language) {
        if (area == null) {
            return ReportConstants.EMPTY_VALUE;
        }
        if (language == PreferredLanguage.ARABIC) {
            DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.FRENCH);
            DecimalFormat formatter = new DecimalFormat("0.##", symbols);
            return formatter.format(area) + ReportConstants.AREA_UNIT;
        }
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRENCH);
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(area) + ReportConstants.AREA_UNIT;
    }

    private String formatStatus(ApplicationStatus status, PreferredLanguage language) {
        if (status == null) {
            return ReportConstants.EMPTY_VALUE;
        }
        if (language == PreferredLanguage.ARABIC
                && (status == ApplicationStatus.APPROVED || status == ApplicationStatus.COMPLETED)) {
            return ReportConstants.ARABIC_APPROVED_STATUS;
        }
        if (status == ApplicationStatus.APPROVED || status == ApplicationStatus.COMPLETED) {
            return ReportConstants.FRENCH_APPROVED_STATUS;
        }
        return value(status);
    }

    private String value(Object value) {
        return value == null ? ReportConstants.EMPTY_VALUE : String.valueOf(value);
    }

    private record GeneratedReportFile(
            PreferredLanguage language,
            Path temporary,
            Path target,
            String fileName
    ) {
    }
}
