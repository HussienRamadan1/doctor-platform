package com.medcare.doctor_platform.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI enayaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Enaya Doctor Platform API")
                        .version("1.0.0")
                        .description("REST API for the Enaya doctor platform: authentication, user preferences, "
                                + "patient and doctor profiles, and medical specialties."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
