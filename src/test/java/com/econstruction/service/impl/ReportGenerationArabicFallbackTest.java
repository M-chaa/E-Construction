package com.econstruction.service.impl;

import com.econstruction.dto.report.ReportResponse;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.entity.Report;
import com.econstruction.enums.ApplicationStatus;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.mapper.ReportMapper;
import com.econstruction.repository.ApplicationHistoryRepository;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.NotificationRepository;
import com.econstruction.repository.ReportRepository;
import com.econstruction.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportGenerationArabicFallbackTest {

    @Mock
    private BuildingPermitApplicationRepository applicationRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ReportMapper reportMapper;

    @Mock
    private ApplicationHistoryRepository historyRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private EmailService emailService;

    @TempDir
    private Path reportsDir;

    @Test
    void generatesBothPdfsAndDelegatesArabicAttachmentForArabicCitizen() {
        BuildingPermitApplication application = approvedApplicationForArabicCitizen();
        ReportGenerationServiceImpl service = new ReportGenerationServiceImpl(
                applicationRepository,
                reportRepository,
                reportMapper,
                historyRepository,
                notificationRepository,
                emailService
        );
        ReflectionTestUtils.setField(service, "reportsDir", reportsDir);

        when(applicationRepository.findWithReportByIdForUpdate(42L))
                .thenReturn(Optional.of(application));
        when(reportRepository.findAllByApplication_IdOrderByLanguageAsc(42L)).thenReturn(List.of());
        when(reportRepository.saveAllAndFlush(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(reportMapper.toResponse(any(Report.class)))
                .thenAnswer(invocation -> {
                    Report report = invocation.getArgument(0);
                    return new ReportResponse(
                            report.getId(),
                            report.getReference(),
                            report.getFileName(),
                            report.getFilePath(),
                            report.getGeneratedAt(),
                            report.getPdfPath(),
                            report.getLanguage(),
                            report.getLanguage().getCode()
                    );
                });

        var response = service.generateBuildingPermitReport(42L);

        ArgumentCaptor<File> attachmentCaptor = ArgumentCaptor.forClass(File.class);
        verify(emailService).sendApprovedApplicationEmail(
                same(application),
                attachmentCaptor.capture()
        );
        assertTrue(attachmentCaptor.getValue().exists());
        assertTrue(attachmentCaptor.getValue().isFile());
        assertTrue(attachmentCaptor.getValue().length() > 0);
        assertTrue(attachmentCaptor.getValue().getName().endsWith("-AR.pdf"));
        assertEquals(2, response.reports().size());
        assertTrue(response.reports().stream().anyMatch(report -> report.language() == PreferredLanguage.FRENCH));
        assertTrue(response.reports().stream().anyMatch(report -> report.language() == PreferredLanguage.ARABIC));
        assertTrue(Files.exists(reportsDir.resolve("42").resolve("APP-2026-042-REPORT-FR.pdf")));
        assertTrue(Files.exists(reportsDir.resolve("42").resolve("APP-2026-042-REPORT-AR.pdf")));
        assertTrue(Files.exists(reportsDir.resolve("42")));
    }

    @Test
    void returnsExistingBilingualReportsWithoutRegenerationOrEmail() throws Exception {
        BuildingPermitApplication application = approvedApplicationForArabicCitizen();
        application.setStatus(ApplicationStatus.COMPLETED);
        Report french = existingReport(application, PreferredLanguage.FRENCH, "existing-FR.pdf");
        Report arabic = existingReport(application, PreferredLanguage.ARABIC, "existing-AR.pdf");
        Files.writeString(Path.of(french.getFilePath()), "fr");
        Files.writeString(Path.of(arabic.getFilePath()), "ar");

        ReportGenerationServiceImpl service = new ReportGenerationServiceImpl(
                applicationRepository,
                reportRepository,
                reportMapper,
                historyRepository,
                notificationRepository,
                emailService
        );
        ReflectionTestUtils.setField(service, "reportsDir", reportsDir);
        when(applicationRepository.findWithReportByIdForUpdate(42L)).thenReturn(Optional.of(application));
        when(reportRepository.findAllByApplication_IdOrderByLanguageAsc(42L)).thenReturn(List.of(french, arabic));
        when(reportMapper.toResponse(any(Report.class))).thenAnswer(invocation -> {
            Report report = invocation.getArgument(0);
            return new ReportResponse(
                    report.getId(), report.getReference(), report.getFileName(), report.getFilePath(),
                    report.getGeneratedAt(), report.getPdfPath(), report.getLanguage(), report.getLanguage().getCode()
            );
        });

        var response = service.generateBuildingPermitReport(42L);

        assertEquals(false, response.generated());
        assertEquals(2, response.reports().size());
        verify(reportRepository, never()).saveAllAndFlush(anyList());
        verify(emailService, never()).sendApprovedApplicationEmail(any(), any());
    }

    private Report existingReport(
            BuildingPermitApplication application,
            PreferredLanguage language,
            String fileName
    ) {
        Path path = reportsDir.resolve(fileName);
        Report report = new Report();
        report.setReference(application.getReference() + "-REPORT-" + language.getCode().toUpperCase());
        report.setFileName(fileName);
        report.setFilePath(path.toString());
        report.setPdfPath(path.toString());
        report.setGeneratedAt(LocalDateTime.now());
        report.setLanguage(language);
        report.setApplication(application);
        return report;
    }

    private BuildingPermitApplication approvedApplicationForArabicCitizen() {
        Citizen citizen = Citizen.builder()
                .firstName("Amine")
                .lastName("Ben Salah")
                .email("citizen@example.com")
                .preferredLanguage(PreferredLanguage.ARABIC)
                .build();

        BuildingPermitApplication application = new BuildingPermitApplication();
        application.setId(42L);
        application.setReference("APP-2026-042");
        application.setStatus(ApplicationStatus.APPROVED);
        application.setProjectDescription("Projet de construction");
        application.setLandAddress("Tunis");
        application.setLandArea(new BigDecimal("120.00"));
        application.setWorkType("Construction nouvelle");
        application.setCreatedAt(LocalDateTime.now().minusDays(2));
        application.setUpdatedAt(LocalDateTime.now().minusDays(1));
        application.setCitizen(citizen);
        return application;
    }
}
