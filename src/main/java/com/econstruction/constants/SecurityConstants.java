package com.econstruction.constants;

public final class SecurityConstants {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final int BEARER_TOKEN_START_INDEX = 7;
    public static final String ROLE_PREFIX = "ROLE_";

    public static final String ROLE_SECRETARY = "SECRETARY";
    public static final String ROLE_TECHNICAL_AGENT = "TECHNICAL_AGENT";
    public static final String ROLE_CITIZEN = "CITIZEN";

    public static final String ALL_SUB_PATHS = "/**";
    public static final String SWAGGER_API_DOCS = "/v3/api-docs/**";
    public static final String SWAGGER_UI = "/swagger-ui/**";
    public static final String SWAGGER_UI_HTML = "/swagger-ui.html";

    public static final String OPENAPI_SECURITY_SCHEME = "bearerAuth";
    public static final String OPENAPI_TITLE = "E-Construction Building Permit API";
    public static final String OPENAPI_VERSION = "v1";
    public static final String OPENAPI_BEARER_SCHEME = "bearer";
    public static final String OPENAPI_BEARER_FORMAT = "JWT";

    private SecurityConstants() {
    }
}
