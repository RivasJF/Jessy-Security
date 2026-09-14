package dev.rivasjf.jessysecurity.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI jessySecurityOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Jessy Security API")
                        .version("0.1")
                        .description("API de autenticación y gestión de cuentas para Jessy Security")
                        .contact(new Contact().name("dev.rivasjf")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token de acceso JWT de las respuestas de login/refresh")));
    }
}