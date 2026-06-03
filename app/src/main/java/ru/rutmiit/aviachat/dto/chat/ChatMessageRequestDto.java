package ru.rutmiit.aviachat.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import ru.rutmiit.aviachat.model.enums.InputModality;

import java.util.UUID;

@Data
public class ChatMessageRequestDto {

    @NotNull
    private UUID sessionId;

    @NotBlank
    @Size(max = 2000)
    private String userMessage;

    private String provider;

    private InputModality inputModality = InputModality.TEXT;
}
