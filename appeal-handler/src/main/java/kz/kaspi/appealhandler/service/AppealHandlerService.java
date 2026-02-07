package kz.kaspi.appealhandler.service;

import kz.kaspi.appealhandler.domain.ApprovedAppeal;
import kz.kaspi.appealhandler.event.ModeratedAppealEvent;
import kz.kaspi.appealhandler.repository.ApprovedAppealRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppealHandlerService {

    private final ApprovedAppealRepository repository;

    @Transactional
    public void handle(ModeratedAppealEvent event) {
        try {
            ApprovedAppeal entity = ApprovedAppeal.builder()
                    .eventId(event.getEventId())
                    .appealId(event.getAppealId())
                    .clientId(event.getClientId())
                    .category(event.getCategory())
                    .description(event.getDescription())
                    .moderationStatus(event.getModerationStatus())
                    .moderationReason(event.getModerationReason())
                    .moderatedAt(event.getModeratedAt())
                    .moderatedBy(event.getModeratedBy())
                    .receivedAt(LocalDateTime.now())
                    .build();

            repository.save(entity);
            log.info("Saved moderated appeal: eventId={}, appealId={}, status={}",
                    event.getEventId(), event.getAppealId(), event.getModerationStatus());

        } catch (DataIntegrityViolationException dup) {
            log.warn("Duplicate event ignored: eventId={}", event.getEventId());
        }
    }
}
