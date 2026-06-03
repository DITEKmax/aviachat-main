package ru.rutmiit.aviachat.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ru.rutmiit.aviachat.model.enums.LlmProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "dialog_session", indexes = {
        @Index(name = "idx_session_id", columnList = "session_id"),
        @Index(name = "idx_updated_at", columnList = "updated_at")
})
@Getter
@Setter
public class DialogSession extends BaseEntity {

    @Column(name = "session_id", nullable = false, unique = true, columnDefinition = "uuid")
    private UUID sessionId;

    @Column(length = 255)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_preference", length = 20)
    private LlmProvider providerPreference;

    @Column(nullable = false)
    private boolean deleted = false;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    private List<Message> messages = new ArrayList<>();
}
