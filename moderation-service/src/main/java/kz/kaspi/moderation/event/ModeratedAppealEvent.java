package kz.kaspi.moderation.event;


import com.fasterxml.jackson.annotation.JsonFormat;
import kz.kaspi.moderation.model.ModerationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
