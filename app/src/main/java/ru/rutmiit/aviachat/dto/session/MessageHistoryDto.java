package ru.rutmiit.aviachat.dto.session;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Data;

import java.time.Instant;

@Data
public class MessageHistoryDto {

    private Long id;
    private String role;
    private String content;

    @JsonRawValue
    private String meta;

    private String inputModality;
    private Instant createdAt;
}
