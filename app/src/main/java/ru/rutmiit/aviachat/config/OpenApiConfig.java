package ru.rutmiit.aviachat.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI().info(new Info()
            .title("AviaChat API")
            .version("1.0.0")
            .description("REST API виртуального авиа-ассистента: чат, аудио (распознавание/синтез речи) и управление сессиями"));
    }
}
