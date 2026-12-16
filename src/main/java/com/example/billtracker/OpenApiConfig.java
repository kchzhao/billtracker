package com.example.billtracker;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Settings for the generated API documentation (Swagger UI).
 * The "bearerAuth" scheme adds an Authorize button where you paste your login token.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Bill Tracker API",
        version = "1.0",
        description = "Track recurring bills, payments and due dates. "
                + "Register and log in under Auth, then click Authorize and paste the token to try the Bills endpoints."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}