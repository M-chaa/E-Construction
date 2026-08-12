package com.econstruction.constants;

public final class AppProperties {

    public static final String JWT_SECRET = "${app.jwt.secret}";
    public static final String JWT_EXPIRATION_MS = "${app.jwt.expiration-ms}";
    public static final String STORAGE_DOCUMENTS_DIR = "${app.storage.documents-dir}";
    public static final String STORAGE_REPORTS_DIR = "${app.storage.reports-dir}";
    public static final String MAIL_ENABLED = "${app.mail.enabled:false}";
    public static final String MAIL_USERNAME = "${spring.mail.username:}";
    public static final String MAIL_HOST = "${spring.mail.host:}";
    public static final String MAIL_PORT = "${spring.mail.port:0}";
    public static final String MAIL_PASSWORD = "${spring.mail.password:}";

    private AppProperties() {
    }
}
