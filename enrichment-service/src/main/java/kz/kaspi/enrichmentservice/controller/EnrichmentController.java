package kz.kaspi.enrichmentservice.controller;


import kz.kaspi.enrichmentservice.dto.ClientData;
import kz.kaspi.enrichmentservice.service.EnrichmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/enrichment")
@Slf4j
@RequiredArgsConstructor
public class EnrichmentController {

    private final EnrichmentService enrichmentService;


    @GetMapping("/{clientId}")
    public ResponseEntity<ClientData> getClientData(@PathVariable String clientId) {

        log.info("GET /api/enrichment/{} - Запрос данных клиента", clientId);

        ClientData clientData = enrichmentService.getClientData(clientId);

        log.info("Данные клиента {} успешно возвращены", clientId);

        return ResponseEntity.ok(clientData);
    }


    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.debug("GET /api/enrichment/health - Health check");
        return ResponseEntity.ok("Enrichment Service is UP");
    }


}
