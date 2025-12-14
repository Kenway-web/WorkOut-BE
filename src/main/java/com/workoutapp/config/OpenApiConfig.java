package com.workoutapp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI workoutAppOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Workout App Backend API")
                        .description("Production-grade backend API for Workout & Fitness platform")
                        .version("v1")
                        .contact(new Contact()
                                .name("Workout App Team")
                                .email("support@workoutapp.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://workoutapp.com/license")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development"),
                        new Server().url("https://api.workoutapp.com").description("Production")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT Authentication")));
    }
}


