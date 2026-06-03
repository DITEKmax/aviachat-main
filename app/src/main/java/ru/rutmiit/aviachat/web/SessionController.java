package ru.rutmiit.aviachat.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rutmiit.aviachat.dto.session.CreateSessionDto;
import ru.rutmiit.aviachat.dto.session.DialogSessionDto;
import ru.rutmiit.aviachat.dto.session.MessageHistoryDto;
import ru.rutmiit.aviachat.service.chat.DialogSessionService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Сессии", description = "Управление сессиями диалогов")
public class SessionController {

    private final DialogSessionService sessionService;

    @PostMapping
    @Operation(summary = "Создать сессию",
            description = "Создаёт новую сессию диалога. Тело запроса опционально.")
    @ApiResponse(responseCode = "201", description = "Сессия создана")
    public ResponseEntity<DialogSessionDto> createSession(
            @Valid @RequestBody(required = false) CreateSessionDto request) {
        DialogSessionDto created = sessionService.createSession(request);
        log.info("POST /api/sessions → {}", created.getSessionId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{sessionId}")
    @Operation(summary = "Получить сессию",
            description = "Возвращает информацию о сессии по её идентификатору.")
    @ApiResponse(responseCode = "200", description = "Сессия найдена")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    public ResponseEntity<DialogSessionDto> getSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(sessionService.getBySessionId(sessionId));
    }

    @GetMapping("/{sessionId}/messages")
    @Operation(summary = "История сообщений",
            description = "Возвращает историю сообщений указанной сессии.")
    @ApiResponse(responseCode = "200", description = "История получена")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    public ResponseEntity<List<MessageHistoryDto>> getMessages(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(sessionService.getMessages(sessionId));
    }

    @DeleteMapping("/{sessionId}")
    @Operation(summary = "Удалить сессию",
            description = "Удаляет сессию по её идентификатору.")
    @ApiResponse(responseCode = "204", description = "Сессия удалена")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    public ResponseEntity<Void> deleteSession(@PathVariable UUID sessionId) {
        sessionService.deleteBySessionId(sessionId);
        return ResponseEntity.noContent().build();
    }
}
