package ru.rutmiit.aviachat.dto.chat;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageResponseDto {

    private String sessionId;
    private Long messageId;
    private String answer;

    @JsonRawValue
    private String meta;
}
