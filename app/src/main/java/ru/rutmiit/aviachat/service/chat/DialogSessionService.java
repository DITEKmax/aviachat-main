package ru.rutmiit.aviachat.service.chat;

import ru.rutmiit.aviachat.dto.session.CreateSessionDto;
import ru.rutmiit.aviachat.dto.session.DialogSessionDto;
import ru.rutmiit.aviachat.dto.session.MessageHistoryDto;
import ru.rutmiit.aviachat.model.entity.DialogSession;

import java.util.List;
import java.util.UUID;

public interface DialogSessionService {

    DialogSessionDto createSession(CreateSessionDto request);

    DialogSession getEntityBySessionId(UUID sessionId);

    DialogSessionDto getBySessionId(UUID sessionId);

    void deleteBySessionId(UUID sessionId);

    List<MessageHistoryDto> getMessages(UUID sessionId);
}
