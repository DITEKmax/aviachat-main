package ru.rutmiit.aviachat.dto.session;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class DialogSessionDto {

    private UUID sessionId;
    private String title;
    private String providerPreference;
    private Instant createdAt;
    private Instant updatedAt;
    private Integer messagesCount;
}
