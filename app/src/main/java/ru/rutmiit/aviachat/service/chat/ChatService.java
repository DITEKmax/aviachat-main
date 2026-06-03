package ru.rutmiit.aviachat.service.chat;

import ru.rutmiit.aviachat.dto.chat.ChatMessageRequestDto;
import ru.rutmiit.aviachat.dto.chat.ChatMessageResponseDto;

public interface ChatService {

    ChatMessageResponseDto processMessage(ChatMessageRequestDto request);
}
