package com.econstruction.constants;

public final class ApiPaths {

    public static final String API_APPLICATIONS = "/api/applications";
    public static final String API_DOCUMENTS = "/api/documents";
    public static final String API_TECHNICAL_AGENT = "/api/technical-agent";
    public static final String API_SECRETARY = "/api/secretary";
    public static final String API_APPLICATIONS_WITH_DOCUMENTS = API_APPLICATIONS + "/with-documents";
    public static final String API_APPLICATIONS_MY_APPLICATIONS = API_APPLICATIONS + "/my-applications";
    public static final String API_APPLICATION_BY_ID = API_APPLICATIONS + "/{id}";
    public static final String API_APPLICATION_REPORT = API_APPLICATION_BY_ID + "/report";
    public static final String API_APPLICATION_REPORT_DOWNLOAD = API_APPLICATION_BY_ID + "/report/download";
    public static final String API_APPLICATIONS_TECHNICAL_AGENTS = API_APPLICATIONS + "/technical-agents";
    public static final String API_APPLICATIONS_TECHNICAL_AGENT_VALIDATE = API_APPLICATIONS_TECHNICAL_AGENTS + "/{id}/validate";
    public static final String API_APPLICATIONS_SECRETARIES = API_APPLICATIONS + "/secretaries";
    public static final String API_APPLICATIONS_SECRETARY_APPROVE = API_APPLICATIONS_SECRETARIES + "/{id}/approve";
    public static final String API_APPLICATIONS_SECRETARY_GENERATE_REPORT = API_APPLICATIONS_SECRETARIES + "/{id}/generate-report";

    public static final String API_TECHNICAL_AGENT_APPLICATIONS = "/api/technical-agent/applications";
    public static final String API_TECHNICAL_AGENT_APPLICATION_BY_ID = API_TECHNICAL_AGENT_APPLICATIONS + "/{id}";
    public static final String API_TECHNICAL_AGENT_DOCUMENT_DOWNLOAD = "/api/technical-agent/documents/{id}/download";
    public static final String API_TECHNICAL_AGENT_APPLICATION_COMMENTS = API_TECHNICAL_AGENT_APPLICATION_BY_ID + "/comments";
    public static final String API_TECHNICAL_AGENT_REQUEST_ADDITIONAL_DOCUMENTS = API_TECHNICAL_AGENT_APPLICATION_BY_ID + "/request-additional-documents";
    public static final String API_TECHNICAL_AGENT_VALIDATE_DOCUMENTS = API_TECHNICAL_AGENT_APPLICATION_BY_ID + "/validate-documents";
    public static final String API_TECHNICAL_AGENT_APPLICATION_HISTORY = API_TECHNICAL_AGENT_APPLICATION_BY_ID + "/history";

    public static final String API_SECRETARY_APPLICATIONS = "/api/secretary/applications";
    public static final String API_SECRETARY_APPLICATION_BY_ID = API_SECRETARY_APPLICATIONS + "/{id}";
    public static final String API_SECRETARY_APPROVE = API_SECRETARY_APPLICATION_BY_ID + "/approve";
    public static final String API_SECRETARY_REJECT = API_SECRETARY_APPLICATION_BY_ID + "/reject";
    public static final String API_SECRETARY_GENERATE_REPORT = API_SECRETARY_APPLICATION_BY_ID + "/generate-report";
    public static final String API_SECRETARY_REPORT_DOWNLOAD = API_SECRETARY_APPLICATION_BY_ID + "/report/download";
    public static final String API_SECRETARY_APPLICATION_HISTORY = API_SECRETARY_APPLICATION_BY_ID + "/history";

    public static final String API_APPLICATION_DOCUMENTS = API_APPLICATION_BY_ID + "/documents";
    public static final String API_APPLICATION_DOCUMENT_DOWNLOAD = API_APPLICATIONS + "/{applicationId}/documents/{documentId}/download";
    public static final String API_APPLICATION_DOCUMENT_BY_ID = API_APPLICATIONS + "/{applicationId}/documents/{documentId}";
    public static final String API_DOCUMENT_BY_ID = API_DOCUMENTS + "/{id}";

    public static final String API_AUTH = "/api/auth";
    public static final String AUTH_REGISTER = "/register";
    public static final String AUTH_LOGIN = "/login";

    public static final String API_USERS = "/api/users";
    public static final String USERS_ME_PREFERRED_LANGUAGE = "/me/preferred-language";

    public static final String API_DEBUG_MAIL = "/api/debug/mail";
    public static final String DEBUG_MAIL_TEST = "/test";
    public static final String DEBUG_MAIL_TEST_ATTACHMENT = "/test-attachment";

    public static final String PART_APPLICATION = "application";
    public static final String PART_FILES = "files";
    public static final String PARAM_DOCUMENT_TYPES = "documentTypes";
    public static final String PARAM_LANGUAGE = "lang";
    public static final String PART_METADATA = "metadata";
    public static final String PART_FILE = "file";

    private ApiPaths() {
    }
}
