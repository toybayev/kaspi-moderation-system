package kz.kaspi.appealproducer.event;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppealCreatedEvent {


    private String eventId;


    private String appealId;


    private String clientId;


    private String category;


    private String description;

    private LocalDateTime timestamp;


}
