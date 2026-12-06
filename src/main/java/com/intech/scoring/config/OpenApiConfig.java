package com.intech.scoring.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI scoringServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("InTech Scoring Service API")
                .description("Configurable customer loan-scoring Web API")
                .version("1.0.0"));
    }
}
