package com.btg.pactual.fondos.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "BTG Pactual - Fondos de Inversión API",
        version = "1.0.0",
        description = "API REST para la gestión de fondos de inversión",
        contact = @Contact(
            name = "BTG Pactual",
            email = "soporte@btgpactual.com"
        )
    ),
    servers = {
        @Server(url = "/api", description = "Default Server")
    }
)
@SecurityScheme(
    name = "bearer-jwt",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig {
}
