package ru.rutmiit.aviachat.service.llm;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

@Data
public class BrainAskResponseDto {

    private String answer;
    private JsonNode meta;
}
