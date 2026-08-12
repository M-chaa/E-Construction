package com.econstruction.service.impl;

import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.entity.Report;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.exception.ResourceNotFoundException;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.ReportRepository;
import com.econstruction.utils.CurrentUserProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportDownloadServiceImplTest {

    @Mock
    private BuildingPermitApplicationRepository applicationRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @TempDir
    private Path directory;

    @Test
    void servesTheRequestedLanguageForTheApplicationOwner() throws Exception {
        Citizen citizen = citizen(10L);
        BuildingPermitApplication application = application(20L, citizen);
        Path arabicPdf = Files.writeString(directory.resolve("report-AR.pdf"), "pdf");
        Report arabicReport = report(application, PreferredLanguage.ARABIC, arabicPdf);
        ReportDownloadServiceImpl service = service();

        when(currentUserProvider.currentUser()).thenReturn(citizen);
        when(applicationRepository.findWithDetailsById(20L)).thenReturn(Optional.of(application));
        when(reportRepository.findByApplication_IdAndLanguage(20L, PreferredLanguage.ARABIC))
                .thenReturn(Optional.of(arabicReport));

        var resource = service.downloadMyReport(20L, PreferredLanguage.ARABIC);

        assertEquals("report-AR.pdf", resource.getFilename());
        verify(reportRepository).findByApplication_IdAndLanguage(20L, PreferredLanguage.ARABIC);
    }

    @Test
    void hidesAnotherCitizensApplicationBeforeLookingUpAReport() {
        Citizen connectedCitizen = citizen(10L);
        BuildingPermitApplication application = application(20L, citizen(11L));
        ReportDownloadServiceImpl service = service();

        when(currentUserProvider.currentUser()).thenReturn(connectedCitizen);
        when(applicationRepository.findWithDetailsById(20L)).thenReturn(Optional.of(application));

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.downloadMyReport(20L, PreferredLanguage.FRENCH)
        );
        verify(reportRepository, never())
                .findByApplication_IdAndLanguage(20L, PreferredLanguage.FRENCH);
    }

    private ReportDownloadServiceImpl service() {
        return new ReportDownloadServiceImpl(applicationRepository, reportRepository, currentUserProvider);
    }

    private Citizen citizen(Long id) {
        Citizen citizen = new Citizen();
        citizen.setId(id);
        return citizen;
    }

    private BuildingPermitApplication application(Long id, Citizen citizen) {
        BuildingPermitApplication application = new BuildingPermitApplication();
        application.setId(id);
        application.setCitizen(citizen);
        return application;
    }

    private Report report(
            BuildingPermitApplication application,
            PreferredLanguage language,
            Path path
    ) {
        Report report = new Report();
        report.setApplication(application);
        report.setLanguage(language);
        report.setFilePath(path.toString());
        report.setPdfPath(path.toString());
        return report;
    }
}
