package kz.kaspi.moderation.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModerationDecision {


    private String appealId;


    private ModerationStatus status;


    private String reason;
}
