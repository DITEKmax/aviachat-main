package ru.rutmiit.aviachat.service.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BrainTranscribeResponseDto {

    private String text;
    private String language;

    @JsonProperty("duration_ms")
    private Long durationMs;
}
