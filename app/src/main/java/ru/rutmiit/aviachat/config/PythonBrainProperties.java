package ru.rutmiit.aviachat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "python.brain")
public class PythonBrainProperties {

    private String baseUrl;
    private Duration timeout;
    private Duration connectTimeout;
}
