package ru.rutmiit.aviachat.service.file;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.aviachat.config.StorageProperties;
import ru.rutmiit.aviachat.model.entity.DialogSession;
import ru.rutmiit.aviachat.model.entity.Message;
import ru.rutmiit.aviachat.model.entity.UploadedFile;
import ru.rutmiit.aviachat.model.enums.FilePurpose;
import ru.rutmiit.aviachat.model.exception.FileProcessingException;
import ru.rutmiit.aviachat.repository.MessageRepository;
import ru.rutmiit.aviachat.repository.UploadedFileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FileStorageServiceImpl implements FileStorageService {

    private final UploadedFileRepository fileRepository;
    private final MessageRepository messageRepository;
    private final StorageProperties storageProps;

    @Override
    public UploadedFile save(byte[] content, String originalFilename, String contentType,
                             DialogSession session, FilePurpose purpose) {
        validateSize(content.length);
        validateMimeType(contentType);

        UUID fileUuid = UUID.randomUUID();
        String slugified = slugify(originalFilename != null ? originalFilename : "file");
        String filename = fileUuid + "-" + slugified;
        String monthFolder = YearMonth.now().toString();

        try {
            Path targetDir = Paths.get(storageProps.getUploadsDir(), monthFolder);
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(filename);
            Files.write(targetPath, content);

            UploadedFile entity = new UploadedFile();
            entity.setFileUuid(fileUuid);
            entity.setOriginalFilename(originalFilename);
            entity.setContentType(contentType);
            entity.setSizeBytes(content.length);
            entity.setStoragePath(monthFolder + "/" + filename);
            entity.setPurpose(purpose);
            entity.setSession(session);

            UploadedFile saved = fileRepository.save(entity);
            log.info("Файл сохранён: {} ({} bytes, purpose={})", filename, content.length, purpose);
            return saved;
        } catch (IOException ex) {
            throw new FileProcessingException("Не удалось сохранить файл", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Resource loadAsResource(UUID fileUuid) {
        UploadedFile meta = findByUuid(fileUuid);
        Path filePath = Paths.get(storageProps.getUploadsDir(), meta.getStoragePath());
        if (!Files.exists(filePath)) {
            throw new FileProcessingException("Файл не найден на диске: " + filePath);
        }
        return new FileSystemResource(filePath);
    }

    @Override
    @Transactional(readOnly = true)
    public UploadedFile findByUuid(UUID fileUuid) {
        return fileRepository.findByFileUuid(fileUuid)
                .orElseThrow(() -> new FileProcessingException("Файл не найден: " + fileUuid));
    }

    @Override
    public void linkToMessage(UUID fileUuid, Long messageId) {
        UploadedFile file = findByUuid(fileUuid);
        Message msg = messageRepository.findById(messageId)
                .orElseThrow(() -> new FileProcessingException("Сообщение не найдено: " + messageId));
        file.setLinkedMessage(msg);
        fileRepository.save(file);
    }

    @Override
    @Scheduled(cron = "0 0 3 * * *")
    public int cleanupExpiredSynthesizedAudio() {
        Instant threshold = Instant.now().minus(
                storageProps.getAudioSynthesizedTtlHours(), ChronoUnit.HOURS);
        List<UploadedFile> expired = fileRepository
                .findByPurposeAndCreatedAtBefore(FilePurpose.AUDIO_SYNTHESIZED, threshold);

        int deleted = 0;
        for (UploadedFile f : expired) {
            try {
                Path p = Paths.get(storageProps.getUploadsDir(), f.getStoragePath());
                Files.deleteIfExists(p);
                fileRepository.delete(f);
                deleted++;
            } catch (IOException ex) {
                log.warn("Не удалось удалить файл {}: {}", f.getFileUuid(), ex.getMessage());
            }
        }
        log.info("Очистка TTS-файлов: удалено {}/{}", deleted, expired.size());
        return deleted;
    }

    private void validateSize(int sizeBytes) {
        if (sizeBytes > storageProps.getMaxFileSizeBytes()) {
            throw new FileProcessingException("Файл слишком большой: " + sizeBytes + " байт");
        }
    }

    private void validateMimeType(String contentType) {
        if (!storageProps.getAllowedMimeTypes().contains(contentType)) {
            throw new FileProcessingException("Недопустимый тип файла: " + contentType);
        }
    }

    private String slugify(String name) {
        String result = name.toLowerCase().replaceAll("[^a-z0-9.\\-]", "-");
        return result.length() > 100 ? result.substring(0, 100) : result;
    }
}
