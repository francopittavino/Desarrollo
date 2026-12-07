package com.deso.capitalhumano.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación Swagger (/swagger-ui.html). Declara el token de sesión del CU001 como esquema
 * "Bearer", así la interfaz muestra el botón "Authorize": se hace login con POST /api/auth/login,
 * se copia el token de la respuesta y se pega ahí para probar los demás endpoints.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Capit@l Humano - API", version = "1.0",
                description = "API REST del TP de Desarrollo de Software 2026. "
                        + "Primero ingresar con POST /api/auth/login y usar el token en \"Authorize\"."),
        security = @SecurityRequirement(name = OpenApiConfig.ESQUEMA))
@SecurityScheme(name = OpenApiConfig.ESQUEMA, type = SecuritySchemeType.HTTP, scheme = "bearer",
        description = "Token devuelto por POST /api/auth/login")
public class OpenApiConfig {

    public static final String ESQUEMA = "token-sesion";
}
