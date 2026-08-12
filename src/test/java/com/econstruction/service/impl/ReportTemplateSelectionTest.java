package com.econstruction.service.impl;

import com.econstruction.constants.ReportConstants;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.mapper.ReportMapper;
import com.econstruction.repository.ApplicationHistoryRepository;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.NotificationRepository;
import com.econstruction.repository.ReportRepository;
import com.econstruction.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class ReportTemplateSelectionTest {

    private final ReportGenerationServiceImpl reportService = new ReportGenerationServiceImpl(
            mock(BuildingPermitApplicationRepository.class),
            mock(ReportRepository.class),
            mock(ReportMapper.class),
            mock(ApplicationHistoryRepository.class),
            mock(NotificationRepository.class),
            mock(EmailService.class)
    );

    @Test
    void usesFrenchTemplateForFrenchRecipient() {
        String template = reportService.resolveReportTemplate(PreferredLanguage.FRENCH);

        assertEquals(ReportConstants.FRENCH_TEMPLATE_PATH, template);
        assertTrue(new ClassPathResource(template).exists());
    }

    @Test
    void usesArabicTemplateForArabicRecipient() {
        String template = reportService.resolveReportTemplate(PreferredLanguage.ARABIC);

        assertEquals(ReportConstants.ARABIC_TEMPLATE_PATH, template);
        assertTrue(new ClassPathResource(template).exists());
    }

    @Test
    void fallsBackToFrenchTemplateForNullLanguage() {
        assertEquals(
                ReportConstants.FRENCH_TEMPLATE_PATH,
                reportService.resolveReportTemplate(null)
        );
    }
}
