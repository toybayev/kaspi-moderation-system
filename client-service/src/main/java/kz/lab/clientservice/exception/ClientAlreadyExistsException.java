package kz.lab.clientservice.exception;

public class ClientAlreadyExistsException extends RuntimeException {


    public ClientAlreadyExistsException(String message) {
        super(message);
    }


    public ClientAlreadyExistsException(String clientId, boolean withPrefix) {
        super(String.format("Клиент с ID '%s' уже существует", clientId));
    }
}


