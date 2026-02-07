package kz.kaspi.moderation.service;


import kz.kaspi.moderation.dto.ClientData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;


@Service
@Slf4j
@RequiredArgsConstructor
public class EnrichmentClient {

    private static final String ENRICHMENT_URI = "/api/enrichment/";

    private final WebClient enrichmentWebClient;


    @Value("${app.enrichment.url}")
    private String enrichmentBaseUrl;


    public Mono<ClientData> getClientData(String clientId) {
        log.debug("Requesting client data: clientId={}", clientId);

        return enrichmentWebClient
                .get()
                .uri("/api/enrichment/{clientId}", clientId)
                .retrieve()
                .bodyToMono(ClientData.class)
                .timeout(Duration.ofSeconds(5))
                .doOnSuccess(data ->
                        log.info("Client data received: clientId={}, vipStatus={}, riskLevel={}",
                                clientId, data.getVipStatus(), data.getRiskLevel())
                )
                .doOnError(error ->
                        log.error("Failed to get client data: clientId={}, error={}",
                                clientId, error.getMessage())
                )

                .onErrorResume(error -> {
                    log.warn("Using fallback for client data: clientId={}", clientId);
                    return Mono.error(new RuntimeException(
                            "Failed to fetch client data for clientId: " + clientId, error));
                });
    }

}
