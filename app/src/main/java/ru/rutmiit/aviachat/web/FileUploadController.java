package ru.rutmiit.aviachat.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.rutmiit.aviachat.dto.file.UploadedFileDto;
import ru.rutmiit.aviachat.model.entity.DialogSession;
import ru.rutmiit.aviachat.model.entity.UploadedFile;
import ru.rutmiit.aviachat.model.enums.FilePurpose;
import ru.rutmiit.aviachat.service.chat.DialogSessionService;
import ru.rutmiit.aviachat.service.file.FileStorageService;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Файлы", description = "Загрузка и выдача файлов")
public class FileUploadController {

    private final FileStorageService fileStorageService;
    private final DialogSessionService dialogSessionService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Загрузить файл",
            description = "Принимает файл (multipart/form-data), привязывает к сессии и сохраняет на диск.")
    @ApiResponse(responseCode = "200", description = "Файл загружен")
    @ApiResponse(responseCode = "400", description = "Невалидный файл (размер/MIME)")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    public ResponseEntity<UploadedFileDto> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("sessionId") UUID sessionId,
            @RequestParam(value = "purpose", defaultValue = "DOCUMENT_UPLOAD") FilePurpose purpose)
            throws IOException {
        log.info("POST /api/files: name={}, content_type={}, size={}, sessionId={}, purpose={}",
                file.getOriginalFilename(), file.getContentType(), file.getSize(), sessionId, purpose);

        DialogSession session = dialogSessionService.getEntityBySessionId(sessionId);
        UploadedFile saved = fileStorageService.save(
                file.getBytes(), file.getOriginalFilename(), file.getContentType(), session, purpose);

        return ResponseEntity.ok(new UploadedFileDto(
                saved.getFileUuid(),
                saved.getOriginalFilename(),
                saved.getContentType(),
                saved.getSizeBytes(),
                saved.getPurpose(),
                saved.getCreatedAt()));
    }

    @GetMapping("/{uuid}/content")
    @Operation(summary = "Скачать файл",
            description = "Отдаёт содержимое ранее загруженного файла по его UUID.")
    @ApiResponse(responseCode = "200", description = "Файл найден и отдан")
    @ApiResponse(responseCode = "404", description = "Файл не найден")
    public ResponseEntity<Resource> download(@PathVariable("uuid") UUID uuid) {
        log.info("GET /api/files/{}/content", uuid);

        UploadedFile meta = fileStorageService.findByUuid(uuid);
        Resource resource = fileStorageService.loadAsResource(uuid);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(meta.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + meta.getOriginalFilename() + "\"")
                .body(resource);
    }
}
