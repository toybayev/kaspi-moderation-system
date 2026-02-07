package kz.kaspi.moderation.repository;


import kz.kaspi.moderation.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;


@Repository
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {


    boolean existsByEventId(String eventId);

    void deleteByProcessedAtBefore(LocalDateTime threshold);

    long countByProcessedAtBetween(LocalDateTime start, LocalDateTime end);

}
