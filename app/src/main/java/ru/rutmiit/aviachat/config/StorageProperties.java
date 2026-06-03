package ru.rutmiit.aviachat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {
    private String uploadsDir;
    private long maxFileSizeBytes;
    private List<String> allowedMimeTypes;
    private long audioSynthesizedTtlHours;
}
