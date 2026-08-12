package com.econstruction.service.impl;

import com.econstruction.constants.ReportConstants;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.enums.ApplicationStatus;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.mapper.ReportMapper;
import com.econstruction.repository.ApplicationHistoryRepository;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.NotificationRepository;
import com.econstruction.repository.ReportRepository;
import com.econstruction.service.EmailService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class ReportLocalizedParametersTest {

    private final ReportGenerationServiceImpl reportService = new ReportGenerationServiceImpl(
            mock(BuildingPermitApplicationRepository.class),
            mock(ReportRepository.class),
            mock(ReportMapper.class),
            mock(ApplicationHistoryRepository.class),
            mock(NotificationRepository.class),
            mock(EmailService.class)
    );

    @Test
    void preparesArabicDatesAreaAndDecisionWithoutChangingTechnicalValues() {
        LocalDateTime generatedAt = LocalDateTime.of(2026, 7, 30, 16, 20);
        Map<String, Object> parameters = reportService.parameters(
                application(),
                generatedAt,
                PreferredLanguage.ARABIC
        );

        assertEquals("DEM-20260730172126-78AB2CE7", parameters.get(ReportConstants.PARAM_APPLICATION_REFERENCE));
        assertEquals("chaabouni.mohamed24@gmail.com", parameters.get(ReportConstants.PARAM_CITIZEN_EMAIL));
        assertEquals(ReportConstants.ARABIC_APPROVED_STATUS, parameters.get(ReportConstants.PARAM_STATUS));
        assertEquals(
                "30 juillet 2026 à 16:20",
                parameters.get(ReportConstants.PARAM_GENERATED_AT_DISPLAY)
        );
        assertEquals("1400 m²", parameters.get(ReportConstants.PARAM_LAND_AREA_DISPLAY));
        assertEquals(
                ReportConstants.ARABIC_APPROVED_STATUS,
                parameters.get(ReportConstants.PARAM_DECISION_DISPLAY)
        );
        assertNoEasternArabicDigits(parameters);
    }

    @Test
    void formatsArabicDecimalAreaWithWesternDigitsAndFrenchDecimalSeparator() {
        BuildingPermitApplication application = application();
        application.setLandArea(new BigDecimal("2499.99"));

        Map<String, Object> parameters = reportService.parameters(
                application,
                LocalDateTime.of(2026, 7, 30, 17, 21),
                PreferredLanguage.ARABIC
        );

        assertEquals("2499,99 m²", parameters.get(ReportConstants.PARAM_LAND_AREA_DISPLAY));
        assertNoEasternArabicDigits(parameters);
    }

    @Test
    void keepsCurrentFrenchDateFormat() {
        LocalDateTime generatedAt = LocalDateTime.of(2026, 7, 30, 16, 20);
        Map<String, Object> parameters = reportService.parameters(
                application(),
                generatedAt,
                PreferredLanguage.FRENCH
        );

        assertEquals(
                "30 juillet 2026 à 16:20",
                parameters.get(ReportConstants.PARAM_GENERATED_AT_DISPLAY)
        );
        assertEquals(
                "1 400 m²",
                parameters.get(ReportConstants.PARAM_LAND_AREA_DISPLAY).toString().replace('\u202F', ' ')
        );
        assertEquals(
                ReportConstants.FRENCH_APPROVED_STATUS,
                parameters.get(ReportConstants.PARAM_DECISION_DISPLAY)
        );
    }

    private BuildingPermitApplication application() {
        Citizen citizen = Citizen.builder()
                .firstName("Amine")
                .lastName("Ben Salah")
                .email("chaabouni.mohamed24@gmail.com")
                .preferredLanguage(PreferredLanguage.ARABIC)
                .build();

        BuildingPermitApplication application = new BuildingPermitApplication();
        application.setReference("DEM-20260730172126-78AB2CE7");
        application.setStatus(ApplicationStatus.APPROVED);
        application.setProjectDescription("مشروع بناء");
        application.setLandAddress("تونس");
        application.setLandArea(new BigDecimal("1400"));
        application.setWorkType("بناء جديد");
        application.setCreatedAt(LocalDateTime.of(2026, 7, 28, 10, 0));
        application.setUpdatedAt(LocalDateTime.of(2026, 7, 29, 11, 0));
        application.setCitizen(citizen);
        return application;
    }

    private void assertNoEasternArabicDigits(Map<String, Object> parameters) {
        String values = String.join(
                " ",
                parameters.values().stream().map(String::valueOf).toList()
        );
        assertTrue(values.chars().noneMatch(character -> character >= '٠' && character <= '٩'));
    }

}
