package com.econstruction.constants;

public final class ReportConstants {

    public static final String DATE_TIME_PATTERN = "dd MMMM yyyy 'à' HH:mm";
    public static final String FRENCH_TEMPLATE_PATH = "reports/building_permit_report.jrxml";
    public static final String ARABIC_TEMPLATE_PATH = "reports/building-permit-report-ar.jrxml";
    public static final String REPORT_FILE_INFIX = "-REPORT-";
    public static final String FRENCH_REPORT_SUFFIX = "FR.pdf";
    public static final String ARABIC_REPORT_SUFFIX = "AR.pdf";
    public static final String FRENCH_REPORT_REFERENCE_SUFFIX = "FR";
    public static final String ARABIC_REPORT_REFERENCE_SUFFIX = "AR";
    public static final String JAVA_COMPILER_PROPERTY = "net.sf.jasperreports.compiler.java";
    public static final String JDT_COMPILER_CLASS = "net.sf.jasperreports.jdt.JRJdtCompiler";
    public static final String EMPTY_VALUE = "-";
    public static final String AREA_UNIT = " m²";
    public static final String FRENCH_APPROVED_STATUS = "Demande approuvée";
    public static final String ARABIC_APPROVED_STATUS = "تمت الموافقة على الطلب";

    public static final String PARAM_APPLICATION_REFERENCE = "APPLICATION_REFERENCE";
    public static final String PARAM_CITIZEN_NAME = "CITIZEN_NAME";
    public static final String PARAM_CITIZEN_EMAIL = "CITIZEN_EMAIL";
    public static final String PARAM_MUNICIPALITY = "MUNICIPALITY";
    public static final String PARAM_LAND_ADDRESS = "LAND_ADDRESS";
    public static final String PARAM_LAND_AREA = "LAND_AREA";
    public static final String PARAM_WORK_TYPE = "WORK_TYPE";
    public static final String PARAM_PROJECT_DESCRIPTION = "PROJECT_DESCRIPTION";
    public static final String PARAM_SUBMISSION_DATE = "SUBMISSION_DATE";
    public static final String PARAM_APPROVAL_DATE = "APPROVAL_DATE";
    public static final String PARAM_STATUS = "STATUS";
    public static final String PARAM_GENERATED_AT = "GENERATED_AT";
    public static final String PARAM_LAND_AREA_DISPLAY = "LAND_AREA_DISPLAY";
    public static final String PARAM_CREATED_AT_DISPLAY = "CREATED_AT_DISPLAY";
    public static final String PARAM_APPROVED_AT_DISPLAY = "APPROVED_AT_DISPLAY";
    public static final String PARAM_GENERATED_AT_DISPLAY = "GENERATED_AT_DISPLAY";
    public static final String PARAM_DECISION_DISPLAY = "DECISION_DISPLAY";

    public static final String ACTION_REPORT_GENERATED = "REPORT_GENERATED";
    public static final String ACTION_APPLICATION_APPROVED = "APPLICATION_APPROVED";
    public static final String ACTION_APPLICATION_REJECTED = "APPLICATION_REJECTED";
    public static final String ACTION_COMMENT_ADDED = "COMMENT_ADDED";
    public static final String ACTION_ADDITIONAL_DOCUMENTS_REQUESTED = "ADDITIONAL_DOCUMENTS_REQUESTED";
    public static final String ACTION_DOCUMENTS_VALIDATED = "DOCUMENTS_VALIDATED";

    public static final String LOG_REPORT_ALREADY_EXISTS = "Report already exists for application id {}";
    public static final String LOG_GENERATING_BILINGUAL_REPORTS = "Generating bilingual reports for applicationId={}";
    public static final String LOG_GENERATED_LOCALIZED_REPORT = "Generated report applicationId={}, language={}, path={}";
    public static final String LOG_SERVING_REPORT = "Serving report applicationId={}, language={}";
    public static final String LOG_RETURNING_EXISTING_REPORT = "Returning existing report for application id {}";
    public static final String LOG_EXISTING_REPORT_FILE_MISSING = "Existing report file is missing or unreadable for application id {}. Regenerating same report row.";
    public static final String LOG_GENERATING_NEW_REPORT = "Generating new report for application id {}";
    public static final String LOG_REPORT_GENERATION_FAILED = "Report generation failed for application {}";
    public static final String LOG_REPORT_GENERATED = "Report generated successfully for application id {}";
    public static final String LOG_EMAIL_SERVICE_CALL = "Calling EmailService for generated report. applicationId={}, citizenEmail={}";
    public static final String LOG_EMAIL_SENT = "Email sent successfully for generated report. applicationId={}";
    public static final String LOG_EMAIL_FAILED = "Report generated but email sending failed for application {}";
    public static final String LOG_REPORT_REGENERATION_FAILED = "Report regeneration failed for application {}";
    public static final String LOG_EXISTING_REPORT_UPDATED = "Existing report row updated successfully for application id {}";
    public static final String LOG_JASPER_RUNTIME_VERSION = "JasperReports runtime version: {}";
    public static final String LOG_JASPER_JAVA_COMPILER = "JasperReports Java compiler: {}";
    public static final String LOG_REPORT_GENERATION_CONTEXT = "Generating report applicationId={}, language={}, template={}";
    public static final String LOG_REPORT_RECIPIENT_LOCALE = "Report recipient locale: applicationId={}, locale={}";
    public static final String LOG_REPORT_TEMPLATE_EXISTS = "Report template existence check: template={}, exists={}";
    public static final String LOG_JASPER_TEMPLATE_LOADED = "Jasper template loaded: {}";
    public static final String LOG_JASPER_TEMPLATE_COMPILED = "Jasper template compiled successfully: {}";
    public static final String LOG_JASPER_REPORT_FILLED = "Jasper report filled successfully for application id {}";
    public static final String LOG_JASPER_PDF_EXPORTED = "PDF exported successfully: {}";

    private ReportConstants() {
    }
}
