package ru.rutmiit.aviachat.service.file;

import org.springframework.core.io.Resource;
import ru.rutmiit.aviachat.model.entity.DialogSession;
import ru.rutmiit.aviachat.model.entity.UploadedFile;
import ru.rutmiit.aviachat.model.enums.FilePurpose;

import java.util.UUID;

public interface FileStorageService {

    UploadedFile save(byte[] content, String originalFilename, String contentType,
                      DialogSession session, FilePurpose purpose);

    Resource loadAsResource(UUID fileUuid);

    UploadedFile findByUuid(UUID fileUuid);

    void linkToMessage(UUID fileUuid, Long messageId);

    int cleanupExpiredSynthesizedAudio();
}
