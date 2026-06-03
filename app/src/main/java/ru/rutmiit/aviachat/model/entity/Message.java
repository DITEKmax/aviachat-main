package ru.rutmiit.aviachat.model.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;
import ru.rutmiit.aviachat.model.enums.InputModality;
import ru.rutmiit.aviachat.model.enums.MessageRole;

@Entity
@Table(name = "message", indexes = {
        @Index(name = "idx_session_db_id_created", columnList = "session_db_id, created_at")
})
@Getter
@Setter
public class Message extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_db_id", nullable = false)
    private DialogSession session;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageRole role;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private String meta;

    @Enumerated(EnumType.STRING)
    @Column(name = "input_modality", length = 20)
    private InputModality inputModality = InputModality.TEXT;
}
