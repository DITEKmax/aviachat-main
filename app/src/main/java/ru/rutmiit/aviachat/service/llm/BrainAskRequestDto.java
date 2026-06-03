package ru.rutmiit.aviachat.service.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BrainAskRequestDto {

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("user_message")
    private String userMessage;

    private List<BrainMessageDto> history;

    private String provider;

    @JsonProperty("user_files")
    private List<Object> userFiles;
}
