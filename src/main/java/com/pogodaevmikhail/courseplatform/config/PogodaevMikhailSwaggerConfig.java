package com.pogodaevmikhail.courseplatform.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Online Course Platform API",
                version = "1.0",
                description = "REST API for Online Course Platform - Pogodaev Mikhail Final Project"
        )
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT auth — enter: Bearer <token>",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class PogodaevMikhailSwaggerConfig {
}
