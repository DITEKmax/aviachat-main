package ru.rutmiit.aviachat.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.rutmiit.aviachat.model.entity.Message;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.session.sessionId = :sessionId ORDER BY m.createdAt DESC")
    List<Message> findRecentBySessionId(@Param("sessionId") UUID sessionId, Pageable pageable);

    List<Message> findBySession_SessionIdOrderByCreatedAtAsc(UUID sessionId);
}
