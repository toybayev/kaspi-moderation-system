package kz.kaspi.enrichmentservice.service;


import kz.kaspi.enrichmentservice.config.RedisConfig;
import kz.kaspi.enrichmentservice.dto.ClientData;
import kz.kaspi.enrichmentservice.exception.ClientDataNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;


@Service
@Slf4j
@RequiredArgsConstructor
public class EnrichmentService {

    private final RedisTemplate<String, ClientData> redisTemplate;
    private final RedisConfig redisConfig;


    public ClientData getClientData(String clientId) {
        log.info("Запрос данных клиента из кэша: {}", clientId);

        // Формируем ключ Redis
        String redisKey = redisConfig.getRedisKeyPrefix() + clientId;

        log.debug("Читаем из Redis: key={}", redisKey);

        try {
            //Читаем из Redis
            Object cachedData = redisTemplate.opsForValue().get(redisKey);

            if (cachedData == null) {
                // Данных нет в кэше
                log.warn("Данные клиента не найдены в кэше: {}", clientId);

                throw new ClientDataNotFoundException(clientId, true);
            }


            ClientData clientData = (ClientData) cachedData;

            log.info("Данные клиента успешно получены из кэша: clientId={}, vipStatus={}, riskLevel={}",
                    clientData.getClientId(),
                    clientData.getVipStatus(),
                    clientData.getRiskLevel());

            return clientData;

        } catch (ClientDataNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при чтении данных клиента {} из Redis: {}", clientId, e.getMessage(), e);
            throw new RuntimeException("Ошибка при получении данных клиента из кэша", e);
        }
    }


}
