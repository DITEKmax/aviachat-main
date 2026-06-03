package ru.rutmiit.aviachat.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.rutmiit.aviachat.dto.audio.SynthesizeRequestDto;
import ru.rutmiit.aviachat.dto.audio.TranscribeResponseDto;
import ru.rutmiit.aviachat.service.speech.SpeechService;

import java.io.IOException;

@RestController
@RequestMapping("/api/audio")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Аудио", description = "Распознавание и синтез речи")
public class AudioController {

    private final SpeechService speechService;

    @PostMapping(value = "/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Распознать речь",
            description = "Принимает аудиофайл (multipart/form-data, параметр file) и возвращает распознанный текст.")
    @ApiResponse(responseCode = "200", description = "Текст распознан")
    @ApiResponse(responseCode = "503", description = "Сервис распознавания недоступен")
    public ResponseEntity<TranscribeResponseDto> transcribe(
            @RequestParam("file") MultipartFile file) throws IOException {
        log.info("POST /api/audio/transcribe: name={}, content_type={}, size={}",
                file.getOriginalFilename(), file.getContentType(), file.getSize());
        String text = speechService.recognize(
                file.getBytes(), file.getOriginalFilename(), file.getContentType());
        return ResponseEntity.ok(new TranscribeResponseDto(text));
    }

    @PostMapping("/synthesize")
    @Operation(summary = "Синтезировать речь",
            description = "Принимает текст и возвращает озвучку в формате audio/wav.")
    @ApiResponse(responseCode = "200", description = "Аудио сгенерировано (audio/wav)")
    @ApiResponse(responseCode = "503", description = "Сервис синтеза недоступен")
    public ResponseEntity<byte[]> synthesize(@Valid @RequestBody SynthesizeRequestDto request) {
        log.info("POST /api/audio/synthesize: text_len={}",
                request.getText() != null ? request.getText().length() : 0);
        byte[] audio = speechService.synthesize(request.getText());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/wav"))
                .body(audio);
    }
}
