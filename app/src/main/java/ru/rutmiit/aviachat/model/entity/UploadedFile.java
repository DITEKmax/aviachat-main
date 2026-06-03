package ru.rutmiit.aviachat.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ru.rutmiit.aviachat.model.enums.FilePurpose;

import java.util.UUID;

@Entity
@Table(name = "uploaded_file", indexes = {
        @Index(name = "idx_file_uuid", columnList = "file_uuid", unique = true),
        @Index(name = "idx_uploaded_session", columnList = "session_db_id")
})
@Getter
@Setter
public class UploadedFile extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_db_id", nullable = false)
    private DialogSession session;

    @Column(name = "file_uuid", nullable = false, unique = true, columnDefinition = "uuid")
    private UUID fileUuid;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private FilePurpose purpose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_message_id")
    private Message linkedMessage;
}
