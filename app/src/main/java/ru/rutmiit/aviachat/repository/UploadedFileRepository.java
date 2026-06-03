package ru.rutmiit.aviachat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.rutmiit.aviachat.model.entity.UploadedFile;
import ru.rutmiit.aviachat.model.enums.FilePurpose;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {
    Optional<UploadedFile> findByFileUuid(UUID fileUuid);

    List<UploadedFile> findByPurposeAndCreatedAtBefore(FilePurpose purpose, Instant threshold);

    List<UploadedFile> findBySession_SessionId(UUID sessionId);
}
