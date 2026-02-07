package kz.kaspi.appealhandler.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "approved_appeals",
        uniqueConstraints = @UniqueConstraint(name = "uk_approved_appeals_event_id", columnNames = "event_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovedAppeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "appeal_id", nullable = false, length = 64)
    private String appealId;

    @Column(name = "client_id", nullable = false, length = 64)
    private String clientId;

    @Column(name = "category", nullable = false, length = 64)
    private String category;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "moderation_status", nullable = false, length = 32)
    private ModerationStatus moderationStatus;

    @Column(name = "moderation_reason", columnDefinition = "text")
    private String moderationReason;

    @Column(name = "moderated_at")
    private LocalDateTime moderatedAt;

    @Column(name = "moderated_by", length = 128)
    private String moderatedBy;

    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;
}
