package kz.kaspi.appealhandler.consumer;

import kz.kaspi.appealhandler.event.ModeratedAppealEvent;
import kz.kaspi.appealhandler.service.AppealHandlerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ModeratedAppealConsumer {

    private final AppealHandlerService service;

    @KafkaListener(topics = "${app.kafka.topic}", groupId = "appeal-handler-group")
    public void onMessage(ModeratedAppealEvent event) {
        log.info("Topic-2 message received: eventId={}, appealId={}", event.getEventId(), event.getAppealId());
        service.handle(event);
    }
}
