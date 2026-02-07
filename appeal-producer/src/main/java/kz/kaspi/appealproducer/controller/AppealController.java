package kz.kaspi.appealproducer.controller;


import jakarta.validation.Valid;
import kz.kaspi.appealproducer.dto.CreateAppealRequest;
import kz.kaspi.appealproducer.dto.CreateAppealResponse;
import kz.kaspi.appealproducer.service.AppealProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/appeals")
@Slf4j
@RequiredArgsConstructor
public class AppealController {

    private final AppealProducerService appealProducerService;


    @PostMapping
    public ResponseEntity<CreateAppealResponse> createAppeal(
            @Valid @RequestBody CreateAppealRequest request) {

        log.info("POST /api/appeals - Создание обращения: clientId={}, category={}",
                request.getClientId(), request.getCategory());
        CreateAppealResponse response = appealProducerService.createAppeal(request);

        log.info("Обращение успешно создано: appealId={}", response.getAppealId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.debug("GET /api/appeals/health - Health check");
        return ResponseEntity.ok("Appeal Producer is UP");
    }


}
