package com.econstruction.constants;

public final class MailConstants {

    public static final String TEST_EMAIL_SUBJECT = "E-Construction - Test SMTP";
    public static final String TEST_ATTACHMENT_EMAIL_SUBJECT = "E-Construction - Test SMTP avec piece jointe";
    public static final String TEST_EMAIL_BODY_PREFIX = "Email de test envoye depuis E-Construction le ";
    public static final String TEST_ATTACHMENT_EMAIL_BODY_PREFIX = "Email de test avec piece jointe envoye depuis E-Construction le ";
    public static final String RESPONSE_MESSAGE_KEY = "message";
    public static final String TEST_EMAIL_SENT_PREFIX = "Email de test envoye a ";
    public static final String TEST_ATTACHMENT_EMAIL_SENT_PREFIX = "Email de test avec piece jointe envoye a ";

    public static final String UTF_8 = "UTF-8";

    public static final String LOG_MAIL_ENABLED = "Mail enabled: {}";
    public static final String LOG_MAIL_HOST = "Mail host: {}";
    public static final String LOG_MAIL_PORT = "Mail port: {}";
    public static final String LOG_MAIL_USERNAME_CONFIGURED = "Mail username configured: {}";
    public static final String LOG_MAIL_PASSWORD_CONFIGURED = "Mail password configured: {}";
    public static final String LOG_SENDING_SIMPLE_EMAIL = "Sending simple email to {}";
    public static final String LOG_SIMPLE_EMAIL_SENT = "Simple email sent successfully to {}";
    public static final String LOG_SIMPLE_EMAIL_FAILED = "Failed to send simple email to {}";
    public static final String LOG_SENDING_REPORT_EMAIL = "Sending report email to {}";
    public static final String LOG_REPORT_ATTACHMENT_PATH = "Report attachment path: {}";
    public static final String LOG_REPORT_EMAIL_SENT = "Report email sent successfully to {}";
    public static final String LOG_REPORT_EMAIL_FAILED = "Failed to send report email to {}";
    public static final String LOG_REPORT_EMAIL_LOCALE = "Resolved report email locale: recipient={}, locale={}";
    public static final String LOG_REJECTION_EMAIL_FAILED = "Failed to send rejection email for application id {}";
    public static final String LOG_EMAIL_DISABLED = "Email sending skipped because app.mail.enabled=false";
    public static final String LOG_MAIL_USERNAME_EMPTY = "Email sending impossible: spring.mail.username is empty";
    public static final String LOG_MAIL_PASSWORD_EMPTY = "Email sending impossible: spring.mail.password is empty";

    public static final String ERROR_TEST_EMAIL_SEND_FAILED = "Impossible d'envoyer l'email de test: ";
    public static final String ERROR_REPORT_ATTACHMENT_MISSING = "Le rapport PDF est introuvable pour l'envoi email";
    public static final String ERROR_REPORT_ATTACHMENT_UNREADABLE = "Le rapport PDF est introuvable ou illisible pour l'envoi email";
    public static final String ERROR_REPORT_EMAIL_SEND_FAILED = "Impossible d'envoyer le rapport par email: ";
    public static final String ERROR_MAIL_DISABLED = "L'envoi email est desactive: app.mail.enabled=false";
    public static final String ERROR_MAIL_USERNAME_EMPTY = "Configuration email invalide: spring.mail.username est vide";
    public static final String ERROR_MAIL_PASSWORD_EMPTY = "Configuration email invalide: spring.mail.password est vide";
    public static final String ERROR_RECIPIENT_REQUIRED = "L'adresse email destinataire est obligatoire";

    private MailConstants() {
    }
}
