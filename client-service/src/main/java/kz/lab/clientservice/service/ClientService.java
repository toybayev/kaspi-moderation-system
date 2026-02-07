package kz.lab.clientservice.service;


import kz.lab.clientservice.config.RedisConfig;
import kz.lab.clientservice.dto.ClientRequest;
import kz.lab.clientservice.dto.ClientResponse;
import kz.lab.clientservice.entity.Client;
import kz.lab.clientservice.exception.ClientAlreadyExistsException;
import kz.lab.clientservice.exception.ClientNotFoundException;
import kz.lab.clientservice.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisConfig redisConfig;


    @Transactional
    public ClientResponse createClient(ClientRequest request) {
        log.info("Создание клиента: {}", request.getClientId());

        if (clientRepository.existsByClientId(request.getClientId())) {
            log.error("Клиент с ID {} уже существует", request.getClientId());
            throw new ClientAlreadyExistsException(
                    request.getClientId(), true);
        }


        Client client = Client.builder()
                .clientId(request.getClientId())
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .vipStatus(request.getVipStatus() != null ? request.getVipStatus() : false)
                .riskLevel(request.getRiskLevel() != null ? request.getRiskLevel() : "low")
                .build();


        Client savedClient = clientRepository.save(client);
        log.info("Клиент сохранен в БД: {}", savedClient.getClientId());


        syncToRedis(savedClient);


        return ClientResponse.fromEntity(savedClient);
    }


    @Transactional(readOnly = true)
    public ClientResponse getClient(String clientId) {
        log.info("Получение клиента: {}", clientId);


        ClientResponse cachedClient = getFromRedis(clientId);
        if (cachedClient != null) {
            log.info("Клиент найден в Redis кэше: {}", clientId);
            return cachedClient;
        }


        log.info("Клиент не найден в Redis, читаем из БД: {}", clientId);

        Client client = clientRepository.findByClientId(clientId)
                .orElseThrow(() -> {
                    log.error("Клиент не найден: {}", clientId);
                    return new ClientNotFoundException(
                            clientId, true);
                });


        syncToRedis(client);

        return ClientResponse.fromEntity(client);
    }


    private ClientResponse getFromRedis(String clientId) {
        try {
            String redisKey = redisConfig.getRedisKeyPrefix() + clientId;

            Object cachedData = redisTemplate.opsForValue().get(redisKey);

            if (cachedData != null) {
                log.debug("Кэш HIT для клиента: {}", redisKey);
                return (ClientResponse) cachedData;
            } else {
                log.debug("Кэш MISS для клиента: {}", redisKey);
                return null;
            }

        } catch (Exception e) {
            log.error("Ошибка чтения из Redis для клиента {}: {}",
                    clientId, e.getMessage());
            return null;
        }
    }


    @Transactional(readOnly = true)
    public List<ClientResponse> getAllClients() {
        log.info("Получение списка всех клиентов");

        List<Client> clients = clientRepository.findAll();


        List<ClientResponse> responses = clients.stream()
                .map(ClientResponse::fromEntity)
                .collect(Collectors.toList());

        syncAllToRedis(responses);

        return responses;
    }


    @Transactional
    public ClientResponse updateClient(String clientId, ClientRequest request) {
        log.info("Обновление клиента: {}", clientId);


        Client client = clientRepository.findByClientId(clientId)
                .orElseThrow(() -> {
                    log.error("Клиент не найден: {}", clientId);
                    return new ClientNotFoundException(
                            clientId, true);
                });


        client.setName(request.getName());
        client.setEmail(request.getEmail());
        client.setPhone(request.getPhone());

        if (request.getVipStatus() != null) {
            client.setVipStatus(request.getVipStatus());
        }

        if (request.getRiskLevel() != null) {
            client.setRiskLevel(request.getRiskLevel());
        }


        Client updatedClient = clientRepository.save(client);
        log.info("Клиент обновлен в БД: {}", updatedClient.getClientId());


        syncToRedis(updatedClient);

        return ClientResponse.fromEntity(updatedClient);
    }


    @Transactional
    public void deleteClient(String clientId) {
        log.info("Удаление клиента: {}", clientId);

        if (!clientRepository.existsByClientId(clientId)) {
            log.error("Клиент не найден: {}", clientId);
            throw new ClientNotFoundException(
                    clientId, true);
        }

        clientRepository.deleteByClientId(clientId);
        log.info("Клиент удален из БД: {}", clientId);

        String redisKey = redisConfig.getRedisKeyPrefix() + clientId;
        redisTemplate.delete(redisKey);
        log.info("Клиент удален из Redis: {}", redisKey);
    }


    private void syncToRedis(Client client) {
        try {
            String redisKey = redisConfig.getRedisKeyPrefix() + client.getClientId();

            ClientResponse response = ClientResponse.fromEntity(client);

            redisTemplate.opsForValue().set(
                    redisKey,
                    response,
                    redisConfig.getRedisTtl(),
                    TimeUnit.SECONDS
            );

            log.info("Клиент синхронизирован с Redis: {} (TTL: {} сек)",
                    redisKey, redisConfig.getRedisTtl());

        } catch (Exception e) {

            log.error("Ошибка синхронизации с Redis для клиента {}: {}",
                    client.getClientId(), e.getMessage());
        }
    }

    private void syncAllToRedis(List<ClientResponse> responses) {
        try {
            for (ClientResponse response : responses) {
                String redisKey = redisConfig.getRedisKeyPrefix() + response.getClientId();
                redisTemplate.opsForValue().set(
                        redisKey,
                        response,
                        redisConfig.getRedisTtl(),
                        TimeUnit.SECONDS
                );
            }
            log.info("Все клиенты синхронизированы с Redis: {} шт.", responses.size());
        } catch (Exception e) {
            log.error("Ошибка массовой синхронизации клиентов в Redis: {}", e.getMessage());
        }
    }
}
