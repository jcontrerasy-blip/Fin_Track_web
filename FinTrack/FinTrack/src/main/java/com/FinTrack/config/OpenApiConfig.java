package com.FinTrack.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title       = "FinTrack API",
        version     = "1.0.0",
        description = "API REST para gestión de finanzas personales",
        contact     = @Contact(name = "FinTrack", email = "soporte@fintrack.com")
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Servidor local")
    },
    security = {
        @SecurityRequirement(name = "bearerAuth")
    }
)
@SecurityScheme(
    name         = "bearerAuth",
    description  = "Ingresa el token JWT. Ejemplo: Bearer eyJhbGci...",
    scheme       = "bearer",
    type         = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in           = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // Solo anotaciones — no necesita código adicional
}