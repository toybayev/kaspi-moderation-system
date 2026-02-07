package kz.kaspi.appealhandler.event;

import kz.kaspi.appealhandler.domain.ModerationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModeratedAppealEvent {
    private String eventId;
    private String appealId;
    private String clientId;
    private String category;
    private String description;
    private ModerationStatus moderationStatus;
    private String moderationReason;
    private LocalDateTime moderatedAt;
    private String moderatedBy;
}
