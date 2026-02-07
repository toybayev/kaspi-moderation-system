package kz.lab.clientservice.exception;

public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(String message) {
        super(message);
    }
    public ClientNotFoundException(String clientId, boolean withPrefix) {
        super(String.format("Клиент с ID '%s' не найден", clientId));
    }
}
