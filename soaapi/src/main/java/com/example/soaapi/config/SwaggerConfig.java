package com.example.soaapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    // Nome do esquema de segurança que aparece no botão "Authorize" do Swagger
    private static final String SECURITY_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI soaapiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SOAAPI")
                        .description("API do Sistema de Oferta e Acompanhamento de estágios")
                        .version("1.0"))
                // Habilita o botão "Authorize" para colar o token JWT
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME, new SecurityScheme()
                                .name(SECURITY_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
