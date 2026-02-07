package kz.kaspi.enrichmentservice.exception;


public class ClientDataNotFoundException extends RuntimeException {


    public ClientDataNotFoundException(String message) {
        super(message);
    }


    public ClientDataNotFoundException(String clientId, boolean withPrefix) {
        super(String.format("Данные клиента '%s' не найдены в кэше", clientId));
    }
}
