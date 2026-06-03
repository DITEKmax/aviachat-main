package ru.rutmiit.aviachat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rutmiit.aviachat.model.entity.DialogSession;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DialogSessionRepository extends JpaRepository<DialogSession, Long> {

    Optional<DialogSession> findBySessionId(UUID sessionId);

    boolean existsBySessionId(UUID sessionId);
}
