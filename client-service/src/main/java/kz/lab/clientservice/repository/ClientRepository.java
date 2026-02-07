package kz.lab.clientservice.repository;


import kz.lab.clientservice.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository  // Говорит Spring что это Repository компонент
public interface ClientRepository extends JpaRepository<Client, Long> {


    Optional<Client> findByClientId(String clientId);


    boolean existsByClientId(String clientId);


    void deleteByClientId(String clientId);


}
