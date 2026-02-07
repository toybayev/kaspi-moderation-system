package kz.kaspi.moderation.repository;


import kz.kaspi.moderation.entity.ActiveAppeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface ActiveAppealRepository extends JpaRepository<ActiveAppeal, Long> {


    boolean existsByClientIdAndCategory(String clientId, String category);

     List<ActiveAppeal> findByClientId(String clientId);

     Optional<ActiveAppeal> findByAppealId(String appealId);

     void deleteByAppealId(String appealId);

     long countByClientId(String clientId);

     long countByCategory(String category);



}
