package com.loghub.exception;

public class ApplicationNotFoundException extends RuntimeException {

    public ApplicationNotFoundException(Long id) {
        super("Aplicación no encontrada con ID: " + id);
    }

    public ApplicationNotFoundException(String message) {
        super(message);
    }
}
