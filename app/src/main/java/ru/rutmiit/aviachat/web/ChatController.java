package ru.rutmiit.aviachat.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rutmiit.aviachat.dto.chat.ChatMessageRequestDto;
import ru.rutmiit.aviachat.dto.chat.ChatMessageResponseDto;
import ru.rutmiit.aviachat.service.chat.ChatService;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Чат", description = "Отправка сообщений ассистенту")
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    @Operation(summary = "Отправить сообщение",
            description = "Передаёт сообщение пользователя ассистенту и возвращает ответ с meta-информацией о работе агентов.")
    @ApiResponse(responseCode = "200", description = "Ответ ассистента сгенерирован")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @ApiResponse(responseCode = "503", description = "AI-сервис (Python brain) недоступен")
    public ResponseEntity<ChatMessageResponseDto> chat(@Valid @RequestBody ChatMessageRequestDto dto) {
        log.info("POST /api/chat: session={}", dto.getSessionId());
        return ResponseEntity.ok(chatService.processMessage(dto));
    }
}
