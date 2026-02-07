package kz.lab.clientservice.controller;


import jakarta.validation.Valid;
import kz.lab.clientservice.dto.ClientRequest;
import kz.lab.clientservice.dto.ClientResponse;
import kz.lab.clientservice.service.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@Slf4j
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    public ResponseEntity<ClientResponse> createClient(
            @Valid @RequestBody ClientRequest request) {

        log.info("POST /api/clients - Создание клиента: {}", request.getClientId());

        try {
            ClientResponse response = clientService.createClient(request);

            log.info("Клиент успешно создан: {}", response.getClientId());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (Exception e) {
            log.error("Ошибка создания клиента: {}", e.getMessage());
            throw e;
        }
    }


    @GetMapping("/{clientId}")
    public ResponseEntity<ClientResponse> getClient(
            @PathVariable String clientId) {

        log.info("GET /api/clients/{} - Получение клиента", clientId);

        try {
            ClientResponse response = clientService.getClient(clientId);

            log.info("Клиент найден: {}", clientId);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Клиент не найден: {}", clientId);
            throw e;
        }
    }


    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients() {

        log.info("GET /api/clients - Получение всех клиентов");

        try {
            List<ClientResponse> clients = clientService.getAllClients();

            log.info("Найдено клиентов: {}", clients.size());

            return ResponseEntity.ok(clients);

        } catch (Exception e) {
            log.error("Ошибка получения списка клиентов: {}", e.getMessage());
            throw e;
        }
    }


    @PutMapping("/{clientId}")
    public ResponseEntity<ClientResponse> updateClient(
            @PathVariable String clientId,
            @Valid @RequestBody ClientRequest request) {

        log.info("PUT /api/clients/{} - Обновление клиента", clientId);

        try {
            if (!clientId.equals(request.getClientId())) {
                log.error("Client ID в URL ({}) не совпадает с Client ID в теле ({})",
                        clientId, request.getClientId());
                return ResponseEntity
                        .badRequest()
                        .build();
            }

            ClientResponse response = clientService.updateClient(clientId, request);

            log.info("Клиент успешно обновлен: {}", clientId);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Ошибка обновления клиента {}: {}", clientId, e.getMessage());
            throw e;
        }
    }


    @DeleteMapping("/{clientId}")
    public ResponseEntity<Void> deleteClient(@PathVariable String clientId) {

        log.info("DELETE /api/clients/{} - Удаление клиента", clientId);

        try {
            clientService.deleteClient(clientId);

            log.info("Клиент успешно удален: {}", clientId);

            return ResponseEntity
                    .noContent()
                    .build();

        } catch (RuntimeException e) {
            log.error("Ошибка удаления клиента {}: {}", clientId, e.getMessage());
            throw e;
        }
    }


    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.debug("GET /api/clients/health - Health check");
        return ResponseEntity.ok("Client Service is UP");
    }
}
