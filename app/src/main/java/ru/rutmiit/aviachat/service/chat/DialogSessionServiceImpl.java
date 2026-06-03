package ru.rutmiit.aviachat.service.chat;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.aviachat.dto.session.CreateSessionDto;
import ru.rutmiit.aviachat.dto.session.DialogSessionDto;
import ru.rutmiit.aviachat.dto.session.MessageHistoryDto;
import ru.rutmiit.aviachat.model.entity.DialogSession;
import ru.rutmiit.aviachat.model.entity.Message;
import ru.rutmiit.aviachat.model.exception.SessionNotFoundException;
import ru.rutmiit.aviachat.repository.DialogSessionRepository;
import ru.rutmiit.aviachat.repository.MessageRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DialogSessionServiceImpl implements DialogSessionService {

    private final DialogSessionRepository sessionRepository;
    private final MessageRepository messageRepository;
    private final ModelMapper mapper;

    @Override
    @Transactional
    public DialogSessionDto createSession(CreateSessionDto request) {
        DialogSession session = new DialogSession();
        session.setSessionId(UUID.randomUUID());
        if (request != null) {
            session.setTitle(request.getTitle());
            session.setProviderPreference(request.getProviderPreference());
        }
        DialogSession saved = sessionRepository.save(session);
        log.info("Создана сессия: {}", saved.getSessionId());
        return toDto(saved, 0);
    }

    @Override
    public DialogSession getEntityBySessionId(UUID sessionId) {
        return sessionRepository.findBySessionId(sessionId)
                .filter(s -> !s.isDeleted())
                .orElseThrow(() -> new SessionNotFoundException("Сессия не найдена: " + sessionId));
    }

    @Override
    public DialogSessionDto getBySessionId(UUID sessionId) {
        DialogSession session = getEntityBySessionId(sessionId);
        return toDto(session, session.getMessages().size());
    }

    @Override
    @Transactional
    public void deleteBySessionId(UUID sessionId) {
        DialogSession session = getEntityBySessionId(sessionId);
        session.setDeleted(true);
        sessionRepository.save(session);
        log.info("Soft-deleted сессия: {}", sessionId);
    }

    @Override
    public List<MessageHistoryDto> getMessages(UUID sessionId) {
        getEntityBySessionId(sessionId);
        return messageRepository.findBySession_SessionIdOrderByCreatedAtAsc(sessionId).stream()
                .map(this::toHistoryDto)
                .toList();
    }

    private DialogSessionDto toDto(DialogSession session, Integer messagesCount) {
        DialogSessionDto dto = mapper.map(session, DialogSessionDto.class);

        dto.setProviderPreference(session.getProviderPreference() != null
                ? session.getProviderPreference().name().toLowerCase()
                : null);
        dto.setMessagesCount(messagesCount);
        return dto;
    }

    private MessageHistoryDto toHistoryDto(Message message) {
        MessageHistoryDto dto = mapper.map(message, MessageHistoryDto.class);
        dto.setRole(message.getRole() != null ? message.getRole().name().toLowerCase() : null);
        dto.setInputModality(message.getInputModality() != null
                ? message.getInputModality().name().toLowerCase()
                : null);
        return dto;
    }
}
