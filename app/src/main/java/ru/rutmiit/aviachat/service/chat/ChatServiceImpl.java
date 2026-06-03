package ru.rutmiit.aviachat.service.chat;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.aviachat.dto.chat.ChatMessageRequestDto;
import ru.rutmiit.aviachat.dto.chat.ChatMessageResponseDto;
import ru.rutmiit.aviachat.model.entity.DialogSession;
import ru.rutmiit.aviachat.model.entity.Message;
import ru.rutmiit.aviachat.model.enums.InputModality;
import ru.rutmiit.aviachat.model.enums.LlmProvider;
import ru.rutmiit.aviachat.model.enums.MessageRole;
import ru.rutmiit.aviachat.repository.MessageRepository;
import ru.rutmiit.aviachat.service.llm.BrainAskRequestDto;
import ru.rutmiit.aviachat.service.llm.BrainAskResponseDto;
import ru.rutmiit.aviachat.service.llm.BrainMessageDto;
import ru.rutmiit.aviachat.service.llm.LlmBrainClient;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ChatServiceImpl implements ChatService {

    private static final int HISTORY_LIMIT = 20;
    private static final String DEFAULT_PROVIDER = "gigachat";

    private final DialogSessionService sessionService;
    private final MessageRepository messageRepository;
    private final LlmBrainClient brainClient;

    @Override
    public ChatMessageResponseDto processMessage(ChatMessageRequestDto request) {
        UUID sessionId = request.getSessionId();


        DialogSession session = sessionService.getEntityBySessionId(sessionId);



        List<BrainMessageDto> history = messageRepository
                .findRecentBySessionId(sessionId, PageRequest.of(0, HISTORY_LIMIT))
                .stream()
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .map(m -> new BrainMessageDto(toApiRole(m.getRole()), m.getContent()))
                .toList();
        log.info("Chat: session={}, history_size={}", sessionId, history.size());


        InputModality modality = request.getInputModality() != null
                ? request.getInputModality() : InputModality.TEXT;
        Message userMsg = new Message();
        userMsg.setSession(session);
        userMsg.setRole(MessageRole.USER);
        userMsg.setContent(request.getUserMessage());
        userMsg.setInputModality(modality);
        messageRepository.save(userMsg);


        String provider = resolveProvider(request.getProvider(), session.getProviderPreference());


        BrainAskRequestDto brainRequest = BrainAskRequestDto.builder()
                .sessionId(sessionId.toString())
                .userMessage(request.getUserMessage())
                .history(history)
                .provider(provider)
                .userFiles(List.of())
                .build();
        BrainAskResponseDto brainResponse = brainClient.ask(brainRequest);


        String metaJson = brainResponse.getMeta() != null ? brainResponse.getMeta().toString() : null;
        Message assistantMsg = new Message();
        assistantMsg.setSession(session);
        assistantMsg.setRole(MessageRole.ASSISTANT);
        assistantMsg.setContent(brainResponse.getAnswer());
        assistantMsg.setMeta(metaJson);
        assistantMsg.setInputModality(InputModality.TEXT);
        Message savedAssistant = messageRepository.save(assistantMsg);


        return ChatMessageResponseDto.builder()
                .sessionId(sessionId.toString())
                .messageId(savedAssistant.getId())
                .answer(brainResponse.getAnswer())
                .meta(metaJson)
                .build();
    }

    private String toApiRole(MessageRole role) {
        return role.name().toLowerCase();
    }





    private String resolveProvider(String requested, LlmProvider sessionPreference) {
        if (requested != null && !requested.isBlank()) {
            return requested.toLowerCase();
        }
        if (sessionPreference != null) {
            return sessionPreference.name().toLowerCase();
        }
        return DEFAULT_PROVIDER;
    }
}
