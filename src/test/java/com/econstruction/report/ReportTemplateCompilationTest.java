package com.econstruction.report;

import com.econstruction.constants.FileConstants;
import com.econstruction.constants.ReportConstants;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportTemplateCompilationTest {

    @Test
    void frenchBuildingPermitReportTemplateCompilesAndExportsPdf() throws Exception {
        compileAndExport(ReportConstants.FRENCH_TEMPLATE_PATH);
    }

    @Test
    void arabicBuildingPermitReportTemplateCompilesAndExportsPdf() throws Exception {
        compileAndExport(ReportConstants.ARABIC_TEMPLATE_PATH);
    }

    private void compileAndExport(String templatePath) throws Exception {
        try (InputStream inputStream = getClass().getResourceAsStream("/" + templatePath)) {
            assertNotNull(inputStream);
            JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    jasperReport,
                    parameters(templatePath),
                    new JREmptyDataSource()
            );

            Path proofsDirectory = Path.of("target", "report-proofs");
            Files.createDirectories(proofsDirectory);
            String outputName = templatePath.equals(ReportConstants.ARABIC_TEMPLATE_PATH)
                    ? "building-permit-report-ar.pdf"
                    : "building-permit-report-fr.pdf";
            Path output = proofsDirectory.resolve(outputName);
            JasperExportManager.exportReportToPdfFile(jasperPrint, output.toString());

            assertTrue(Files.size(output) > 0);
        }
    }

    private Map<String, Object> parameters(String templatePath) {
        boolean arabic = templatePath.equals(ReportConstants.ARABIC_TEMPLATE_PATH);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ReportConstants.PARAM_APPLICATION_REFERENCE, "DEM-20260730172126-78AB2CE7");
        parameters.put(ReportConstants.PARAM_CITIZEN_NAME, arabic ? "أمين بن صالح" : "Amine Ben Salah");
        parameters.put(ReportConstants.PARAM_CITIZEN_EMAIL, "chaabouni.mohamed24@gmail.com");
        parameters.put(ReportConstants.PARAM_MUNICIPALITY, "TUNIS");
        parameters.put(ReportConstants.PARAM_LAND_ADDRESS, arabic ? "شارع الحبيب بورقيبة، تونس" : "Avenue Habib-Bourguiba, Tunis");
        parameters.put(ReportConstants.PARAM_LAND_AREA, arabic ? "1200 m²" : "1 400 m²");
        parameters.put(ReportConstants.PARAM_WORK_TYPE, arabic ? "بناء جديد" : "Construction nouvelle");
        parameters.put(ReportConstants.PARAM_PROJECT_DESCRIPTION, arabic ? "مشروع بناء منزل سكني جديد" : "Projet de construction d'une maison individuelle");
        parameters.put(ReportConstants.PARAM_SUBMISSION_DATE, arabic ? "30 juillet 2026 à 17:21" : "28/07/2026 10:00");
        parameters.put(ReportConstants.PARAM_APPROVAL_DATE, arabic ? "30 juillet 2026 à 17:21" : "29/07/2026 11:00");
        parameters.put(ReportConstants.PARAM_STATUS, arabic ? "تمت الموافقة على الطلب" : "APPROVED");
        parameters.put(ReportConstants.PARAM_GENERATED_AT, arabic ? "30 juillet 2026 à 17:21" : "30/07/2026 16:20");
        parameters.put(ReportConstants.PARAM_LAND_AREA_DISPLAY, arabic ? "1200 m²" : "1 400 m²");
        parameters.put(ReportConstants.PARAM_CREATED_AT_DISPLAY, arabic ? "30 juillet 2026 à 17:21" : "28 juillet 2026 à 10:00");
        parameters.put(ReportConstants.PARAM_APPROVED_AT_DISPLAY, arabic ? "30 juillet 2026 à 17:21" : "29 juillet 2026 à 11:00");
        parameters.put(ReportConstants.PARAM_GENERATED_AT_DISPLAY, arabic ? "30 juillet 2026 à 17:21" : "30 juillet 2026 à 16:20");
        parameters.put(ReportConstants.PARAM_DECISION_DISPLAY, arabic ? "تمت الموافقة على الطلب" : "Demande approuvée");
        return parameters;
    }
}
