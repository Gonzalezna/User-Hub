package com.dev.userhub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        final String sessionScheme = "cookieAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("UserHub API")
                        .description("API REST para gestión de usuarios con roles USER y ADMIN. " +
                                "Autenticación por sesión HTTP — iniciá sesión en /login antes de usar los endpoints.")
                        .version("1.0.0")
                        .contact(new Contact().name("UserHub")))
                .addSecurityItem(new SecurityRequirement().addList(sessionScheme))
                .components(new Components()
                        .addSecuritySchemes(sessionScheme, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JSESSIONID")
                                .description("Cookie de sesión HTTP. Iniciá sesión en /login para obtenerla.")));
    }
}
