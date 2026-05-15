package com.loghub.exception;

public class InvalidApiKeyException extends RuntimeException {

    public InvalidApiKeyException() {
        super("API Key inválida o no autorizada para esta aplicación.");
    }

    public InvalidApiKeyException(String message) {
        super(message);
    }
}
