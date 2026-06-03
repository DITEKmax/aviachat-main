package ru.rutmiit.aviachat.dto.session;

import jakarta.validation.constraints.Size;
import lombok.Data;
import ru.rutmiit.aviachat.model.enums.LlmProvider;

@Data
public class CreateSessionDto {

    @Size(max = 255)
    private String title;

    private LlmProvider providerPreference;
}
