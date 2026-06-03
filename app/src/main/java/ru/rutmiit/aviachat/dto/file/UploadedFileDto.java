package ru.rutmiit.aviachat.dto.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.rutmiit.aviachat.model.enums.FilePurpose;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadedFileDto {

    private UUID fileUuid;
    private String originalFilename;
    private String contentType;
    private long sizeBytes;
    private FilePurpose purpose;
    private Instant createdAt;
}
