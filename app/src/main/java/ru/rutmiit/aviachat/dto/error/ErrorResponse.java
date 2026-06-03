package ru.rutmiit.aviachat.dto.error;

import java.time.Instant;

public record ErrorResponse(
        int status,
        String code,
        String title,
        String detail,
        String path,
        Instant timestamp
) {
}
