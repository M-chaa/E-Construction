package com.econstruction.config;

import com.econstruction.constants.SecurityConstants;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        String schemeName = SecurityConstants.OPENAPI_SECURITY_SCHEME;
        return new OpenAPI()
                .info(new Info().title(SecurityConstants.OPENAPI_TITLE).version(SecurityConstants.OPENAPI_VERSION))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components().addSecuritySchemes(schemeName, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme(SecurityConstants.OPENAPI_BEARER_SCHEME)
                        .bearerFormat(SecurityConstants.OPENAPI_BEARER_FORMAT)));
    }
}
