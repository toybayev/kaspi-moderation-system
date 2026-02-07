package kz.kaspi.appealproducer.service;


import kz.kaspi.appealproducer.dto.CreateAppealRequest;
import kz.kaspi.appealproducer.dto.CreateAppealResponse;
import kz.kaspi.appealproducer.event.AppealCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
@Slf4j
@RequiredArgsConstructor
public class AppealProducerService {

    private final KafkaTemplate<String, AppealCreatedEvent> kafkaTemplate;


    @Value("${app.kafka.topic.appeal-created}")
    private String appealCreatedTopic;


    public CreateAppealResponse createAppeal(CreateAppealRequest request) {

        String appealId = "A_" + UUID.randomUUID().toString();


        String eventId = "evt_" + UUID.randomUUID().toString();

        log.info("Создание обращения: appealId={}, clientId={}, category={}",
                appealId, request.getClientId(), request.getCategory());


        AppealCreatedEvent event = AppealCreatedEvent.builder()
                .eventId(eventId)
                .appealId(appealId)
                .clientId(request.getClientId())
                .category(request.getCategory())
                .description(request.getDescription())
                .timestamp(LocalDateTime.now())
                .build();


        try {

            kafkaTemplate.send(appealCreatedTopic, appealId, event);

            log.info("Событие успешно опубликовано в Kafka: topic={}, appealId={}, eventId={}",
                    appealCreatedTopic, appealId, eventId);

        } catch (Exception e) {
            log.error("Ошибка публикации события в Kafka: appealId={}, error={}",
                    appealId, e.getMessage(), e);

            throw new RuntimeException("Не удалось опубликовать обращение в очередь обработки", e);
        }

        CreateAppealResponse response = CreateAppealResponse.builder()
                .appealId(appealId)
                .status("CREATED")
                .message("Обращение создано и отправлено на модерацию")
                .build();

        log.info("Обращение успешно создано: appealId={}", appealId);

        return response;
    }


}
