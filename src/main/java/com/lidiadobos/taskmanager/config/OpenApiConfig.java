package com.lidiadobos.taskmanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Task Manager API")
                        .description("A Spring Boot REST API for managing tasks with validation, filtering, H2, and JPA.")
                        .version("v1")
                        .contact(new Contact()
                                .name("Lidia Dobos")
                                .url("https://github.com/lidiadobos03-byte")
                                .email("lidiadobos02@gmail.com")))
                .addTagsItem(new Tag()
                        .name("Tasks")
                        .description("Operations for creating, tracking, filtering, and completing tasks."));
    }
}

