package kz.kaspi.moderation.consumer;

import jakarta.annotation.PreDestroy;
import kz.kaspi.moderation.event.AppealCreatedEvent;
import kz.kaspi.moderation.service.ModerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;


@Component
@Slf4j
@RequiredArgsConstructor
public class AppealConsumer {

    private final ReceiverOptions<String, AppealCreatedEvent> receiverOptions;
    private final ModerationService moderationService;

    @Value("${app.kafka.concurrency:10}")
    private int concurrency;

// для управления потоком
    private Disposable consumerDisposable;


    @EventListener(ApplicationReadyEvent.class)
    public void startConsuming() {
        log.info("Starting Reactor Kafka Consumer for topic: {}, concurrency: {}",
                receiverOptions.subscriptionTopics(), concurrency);

        consumerDisposable = KafkaReceiver.create(receiverOptions)
                .receive()


                .flatMap(record -> {
                    log.debug("Received event: appealId={}, partition={}, offset={}",
                            record.value().getAppealId(),
                            record.partition(),
                            record.offset());


                    return moderationService.processAppeal(record.value())

                            .doOnSuccess(v -> {
                                record.receiverOffset().acknowledge();
                                log.debug("Event processed and acknowledged: appealId={}",
                                        record.value().getAppealId());
                            })

                            .doOnError(error ->
                                    log.error("Failed to process event: appealId={}, error={}",
                                            record.value().getAppealId(), error.getMessage(), error)
                            )

                            .onErrorResume(error -> {
//                                 TODO:(DLQ)
                                log.warn("Skipping failed event: appealId={}",
                                        record.value().getAppealId());
                                record.receiverOffset().acknowledge();
                                return Mono.empty();
                            });

                }, concurrency)

                .subscribe(
                        null,
                        error -> log.error("Consumer error: {}", error.getMessage(), error),
                        () -> log.info("Consumer completed")
                );

        log.info("Reactor Kafka Consumer started successfully");
    }


    @PreDestroy
    public void stopConsuming() {
        log.info("Stopping Reactor Kafka Consumer...");
        if (consumerDisposable != null && !consumerDisposable.isDisposed()) {
            consumerDisposable.dispose();
            log.info("Reactor Kafka Consumer stopped");
        }
    }

}
