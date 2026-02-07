package kz.kaspi.moderation.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Table(name = "processed_events", indexes = {
        @Index(name = "idx_event_id", columnList = "event_id", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedEvent {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "event_id", nullable = false, unique = true, length = 100)
    private String eventId;


    @Column(name = "appeal_id", nullable = false, length = 100)
    private String appealId;


    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;


}
