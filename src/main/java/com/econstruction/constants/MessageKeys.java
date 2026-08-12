package com.econstruction.constants;

public final class MessageKeys {

    public static final String APPLICATION_NOT_FOUND = "application.not-found";
    public static final String APPLICATION_NOT_FOUND_BY_ID = "application.not-found-by-id";
    public static final String DOCUMENT_NOT_FOUND = "document.not-found";
    public static final String DOCUMENT_NOT_FOUND_BY_ID = "document.not-found-by-id";
    public static final String DOCUMENT_FILE_NOT_FOUND = "document.file-not-found";
    public static final String USER_NOT_FOUND = "user.not-found";
    public static final String USER_NOT_FOUND_BY_ID = "user.not-found-by-id";
    public static final String USER_NOT_CITIZEN = "user.not-citizen";
    public static final String AUTHENTICATED_USER_NOT_FOUND = "user.authenticated-not-found";
    public static final String REPORT_NOT_FOUND = "report.not-found";
    public static final String REPORT_FILE_NOT_FOUND = "report.file-not-found";

    public static final String SECURITY_ACCESS_DENIED = "security.access-denied";
    public static final String SECURITY_UNAUTHORIZED = "security.unauthorized";
    public static final String SECURITY_INVALID_LOGIN = "security.invalid-login";
    public static final String SECURITY_INVALID_CREDENTIALS = "security.invalid-credentials";

    public static final String ERROR_UNEXPECTED = "error.unexpected";
    public static final String ERROR_VALIDATION = "error.validation";
    public static final String ERROR_BAD_REQUEST = "error.bad-request";
    public static final String ERROR_CONFLICT = "error.conflict";
    public static final String ERROR_TOTAL_FILE_SIZE_TOO_LARGE = "error.total-file-size-too-large";

    public static final String APPLICATION_ALREADY_PROCESSED = "application.already-processed";
    public static final String APPLICATION_CANNOT_BE_APPROVED = "application.cannot-be-approved";
    public static final String APPLICATION_CANNOT_BE_REJECTED = "application.cannot-be-rejected";
    public static final String APPLICATION_REJECTION_REASON_REQUIRED = "application.rejection-reason-required";
    public static final String APPLICATION_REQUIRED = "application.required";
    public static final String APPLICATION_INVALID_JSON = "application.invalid-json";
    public static final String APPLICATION_ONLY_DRAFT_OR_SUBMITTED_CAN_BE_UPDATED = "application.only-draft-or-submitted-can-be-updated";
    public static final String APPLICATION_ONLY_DRAFT_CAN_BE_DELETED = "application.only-draft-can-be-deleted";
    public static final String APPLICATION_ONLY_SUBMITTED_CAN_BE_TECHNICALLY_VALIDATED = "application.only-submitted-can-be-technically-validated";
    public static final String APPLICATION_DOCUMENTS_REQUIRED_BEFORE_VALIDATION = "application.documents-required-before-validation";
    public static final String APPLICATION_ADDITIONAL_DOCUMENTS_ONLY_FOR_ACTIVE = "application.additional-documents-only-for-active";
    public static final String APPLICATION_REQUESTED_DOCUMENTS_REQUIRED = "application.requested-documents-required";
    public static final String APPLICATION_CANNOT_VALIDATE_WITHOUT_DOCUMENTS = "application.cannot-validate-without-documents";
    public static final String APPLICATION_REPORT_ONLY_FOR_APPROVED = "application.report-only-for-approved";

    public static final String DOCUMENT_REQUIRED = "document.required";
    public static final String DOCUMENT_FILE_DOCUMENT_TYPE_REQUIRED = "document.file-document-type-required";
    public static final String DOCUMENT_TYPE_REQUIRED = "document.type-required";
    public static final String DOCUMENT_FILE_REQUIRED_FOR_EACH = "document.file-required-for-each";
    public static final String DOCUMENT_UPLOAD_ONLY_BEFORE_TECHNICAL_VALIDATION = "document.upload-only-before-technical-validation";
    public static final String DOCUMENT_DELETE_ONLY_BEFORE_TECHNICAL_VALIDATION = "document.delete-only-before-technical-validation";
    public static final String DOCUMENT_INVALID_FILE_NAME = "document.invalid-file-name";
    public static final String DOCUMENT_STORAGE_FAILED = "document.storage-failed";
    public static final String DOCUMENT_FILE_REQUIRED = "document.file-required";
    public static final String DOCUMENT_FILE_TOO_LARGE = "document.file-too-large";
    public static final String DOCUMENT_INVALID_FILE_FORMAT = "document.invalid-file-format";

    public static final String AUTH_EMAIL_ALREADY_USED = "auth.email-already-used";
    public static final String AUTH_NATIONAL_ID_ALREADY_USED = "auth.national-id-already-used";

    public static final String PREFERRED_LANGUAGE_UPDATED = "preferred-language.updated";
    public static final String PREFERRED_LANGUAGE_INVALID = "preferred-language.invalid";

    public static final String REPORT_INVALID_PATH = "report.invalid-path";
    public static final String REPORT_GENERATION_FAILED = "report.generation-failed";
    public static final String REPORT_REGENERATION_FAILED = "report.regeneration-failed";

    public static final String EMAIL_COMMON_GREETING = "email.common.greeting";
    public static final String EMAIL_COMMON_SIGNATURE = "email.common.signature";
    public static final String EMAIL_APPROVED_SUBJECT = "email.approved.subject";
    public static final String EMAIL_APPROVED_BODY = "email.approved.body";
    public static final String EMAIL_APPROVED_REFERENCE = "email.approved.reference";
    public static final String EMAIL_APPROVED_ATTACHMENT = "email.approved.attachment";
    public static final String EMAIL_APPROVED_NO_ATTACHMENT = "email.approved.no-attachment";
    public static final String EMAIL_REJECTED_SUBJECT = "email.rejected.subject";
    public static final String EMAIL_REJECTED_BODY = "email.rejected.body";
    public static final String EMAIL_REJECTED_REFERENCE = "email.rejected.reference";
    public static final String EMAIL_REJECTED_REASON = "email.rejected.reason";
    public static final String EMAIL_REJECTED_NO_REASON = "email.rejected.no-reason";
    public static final String EMAIL_MISSING_RECIPIENT = "email.error.missing-recipient";
    public static final String EMAIL_MISSING_REFERENCE = "email.error.missing-reference";
    public static final String EMAIL_ATTACHMENT_NOT_FOUND = "email.error.attachment-not-found";

    public static final String VALIDATION_PROJECT_DESCRIPTION_REQUIRED = "validation.project-description.required";
    public static final String VALIDATION_PROJECT_DESCRIPTION_MAX_SIZE = "validation.project-description.max-size";
    public static final String VALIDATION_LAND_ADDRESS_REQUIRED = "validation.land-address.required";
    public static final String VALIDATION_LAND_AREA_REQUIRED = "validation.land-area.required";
    public static final String VALIDATION_LAND_AREA_MINIMUM = "validation.land-area.minimum";
    public static final String VALIDATION_WORK_TYPE_REQUIRED = "validation.work-type.required";
    public static final String VALIDATION_EMAIL_REQUIRED = "validation.email.required";
    public static final String VALIDATION_EMAIL_INVALID = "validation.email.invalid";
    public static final String VALIDATION_PASSWORD_REQUIRED = "validation.password.required";
    public static final String VALIDATION_REJECTION_REASON_REQUIRED = "validation.rejection-reason.required";

    private MessageKeys() {
    }
}
