package com.ejemplo.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot API Demo - Programacion III")
                        .version("1.0.0")
                        .description("API REST del taller de Spring Boot 3 con validaciones, manejo global de errores y simulacion de prestamo")
                        .contact(new Contact()
                                .name("Estudiante")
                                .email("estudiante@umg.edu.gt")));
    }
}
