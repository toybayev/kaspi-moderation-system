package kz.kaspi.moderation.service;


import kz.kaspi.moderation.dto.ClientData;
import kz.kaspi.moderation.entity.ActiveAppeal;
import kz.kaspi.moderation.entity.ProcessedEvent;
import kz.kaspi.moderation.event.AppealCreatedEvent;
import kz.kaspi.moderation.event.ModeratedAppealEvent;
import kz.kaspi.moderation.model.ModerationDecision;
import kz.kaspi.moderation.model.ModerationStatus;
import kz.kaspi.moderation.repository.ActiveAppealRepository;
import kz.kaspi.moderation.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;


@Service
@Slf4j
@RequiredArgsConstructor
public class ModerationService {

    private final EnrichmentClient enrichmentClient;
    private final ProcessedEventRepository processedEventRepository;
    private final ActiveAppealRepository activeAppealRepository;
    private final KafkaSender<String, ModeratedAppealEvent> kafkaSender;

    @Value("${app.kafka.topic.appeal-moderated}")
    private String appealModeratedTopic;

    @Value("${app.moderation.working-hours.start}")
    private int workingHoursStart;

    @Value("${app.moderation.working-hours.end}")
    private int workingHoursEnd;

    @Value("#{'${app.moderation.critical-categories}'.split(',')}")
    private List<String> criticalCategories;


    public Mono<Void> processAppeal(AppealCreatedEvent event) {
        log.info("Processing appeal: appealId={}, clientId={}",
                event.getAppealId(), event.getClientId());

        return Mono.fromCallable(() ->
                        processedEventRepository.existsByEventId(event.getEventId())
                )
                // JPA - блокирующий, запускаем в boundedElastic пуле
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(exists -> {
                    if (exists) {
                        log.info("Event already processed, skipping: eventId={}", event.getEventId());
                        return Mono.empty();
                    }
//                    client data
                    return enrichmentClient.getClientData(event.getClientId())
                            .flatMap(clientData -> {
//                              moderation rules
                                return applyModerationRules(event, clientData)
                                        .flatMap(decision -> {
//                                          save in DB
                                            return saveProcessedEvent(event)
                                                    .then(saveActiveAppeal(event, decision))
                                                    .then(
//                                                          publish to Topic-2
                                                            publishModeratedEvent(event, decision)
                                                    );
                                        });
                            });
                })
                .doOnSuccess(v ->
                        log.info("Appeal processed successfully: appealId={}", event.getAppealId())
                )
                .doOnError(error ->
                        log.error("Failed to process appeal: appealId={}, error={}",
                                event.getAppealId(), error.getMessage(), error)
                )
                .then();
    }


    private Mono<ModerationDecision> applyModerationRules(
            AppealCreatedEvent event,
            ClientData clientData) {

        log.debug("Applying moderationservice rules: appealId={}, vipStatus={}, riskLevel={}",
                event.getAppealId(), clientData.getVipStatus(), clientData.getRiskLevel());

//        vip client -> auto approve
        if (Boolean.TRUE.equals(clientData.getVipStatus())) {
            return Mono.just(ModerationDecision.builder()
                    .appealId(event.getAppealId())
                    .status(ModerationStatus.AUTO_APPROVED)
                    .reason("VIP клиент - автоматическое одобрение")
                    .build());
        }

//       hight risk -> manual review
        if ("high".equalsIgnoreCase(clientData.getRiskLevel())) {
            return Mono.just(ModerationDecision.builder()
                    .appealId(event.getAppealId())
                    .status(ModerationStatus.MANUAL_REVIEW)
                    .reason("Высокий риск клиента - требуется ручная проверка")
                    .build());
        }

//       existing category -> rejected
        return Mono.fromCallable(() ->
                        activeAppealRepository.existsByClientIdAndCategory(
                                event.getClientId(),
                                event.getCategory()
                        )
                )
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(hasActiveAppeal -> {
                    if (hasActiveAppeal) {
                        return Mono.just(ModerationDecision.builder()
                                .appealId(event.getAppealId())
                                .status(ModerationStatus.REJECTED)
                                .reason("У клиента уже есть активное обращение в категории " + event.getCategory())
                                .build());
                    }

//                     non working hourse & critical category -> manual review
                    if (isNonWorkingHours() && isCriticalCategory(event.getCategory())) {
                        return Mono.just(ModerationDecision.builder()
                                .appealId(event.getAppealId())
                                .status(ModerationStatus.MANUAL_REVIEW)
                                .reason("Нерабочее время - критичная категория требует ручной проверки")
                                .build());
                    }

//                    default -> approve
                    return Mono.just(ModerationDecision.builder()
                            .appealId(event.getAppealId())
                            .status(ModerationStatus.AUTO_APPROVED)
                            .reason("Обращение прошло все проверки - автоматическое одобрение")
                            .build());
                });
    }


    private Mono<Void> saveProcessedEvent(AppealCreatedEvent event) {
        return Mono.fromRunnable(() -> {
                    ProcessedEvent processedEvent = ProcessedEvent.builder()
                            .eventId(event.getEventId())
                            .appealId(event.getAppealId())
                            .processedAt(LocalDateTime.now())
                            .build();
                    processedEventRepository.save(processedEvent);
                    log.debug("Saved processed event: eventId={}", event.getEventId());
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }


    private Mono<Void> saveActiveAppeal(AppealCreatedEvent event, ModerationDecision decision) {
//        save only if status == Approve || Manual
        if (decision.getStatus() == ModerationStatus.REJECTED) {
            return Mono.empty();
        }

        return Mono.fromRunnable(() -> {
                    ActiveAppeal activeAppeal = ActiveAppeal.builder()
                            .appealId(event.getAppealId())
                            .clientId(event.getClientId())
                            .category(event.getCategory())
                            .createdAt(LocalDateTime.now())
                            .build();
                    activeAppealRepository.save(activeAppeal);
                    log.debug("Saved active appeal: appealId={}", event.getAppealId());
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }


    private Mono<Void> publishModeratedEvent(AppealCreatedEvent event, ModerationDecision decision) {
        ModeratedAppealEvent moderatedEvent = ModeratedAppealEvent.builder()
                .eventId("evt_" + UUID.randomUUID())
                .appealId(event.getAppealId())
                .clientId(event.getClientId())
                .category(event.getCategory())
                .description(event.getDescription())
                .moderationStatus(decision.getStatus())
                .moderationReason(decision.getReason())
                .moderatedAt(LocalDateTime.now())
                .moderatedBy("system")
                .build();

        ProducerRecord<String, ModeratedAppealEvent> producerRecord =
                new ProducerRecord<>(appealModeratedTopic, event.getAppealId(), moderatedEvent);

        return kafkaSender.send(
                        Mono.just(SenderRecord.create(producerRecord, null))
                )
                .doOnNext(result ->
                        log.info("Published moderated event: appealId={}, status={}, partition={}, offset={}",
                                event.getAppealId(),
                                decision.getStatus(),
                                result.recordMetadata().partition(),
                                result.recordMetadata().offset())
                )
                .then();
    }


    private boolean isNonWorkingHours() {
        int currentHour = LocalTime.now().getHour();
        return currentHour < workingHoursStart || currentHour >= workingHoursEnd;
    }


    private boolean isCriticalCategory(String category) {
        return criticalCategories.contains(category);
    }
}
