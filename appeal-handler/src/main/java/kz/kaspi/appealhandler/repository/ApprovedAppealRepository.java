package kz.kaspi.appealhandler.repository;

import kz.kaspi.appealhandler.domain.ApprovedAppeal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApprovedAppealRepository extends JpaRepository<ApprovedAppeal, Long> {
    Optional<ApprovedAppeal> findByEventId(String eventId);
}
