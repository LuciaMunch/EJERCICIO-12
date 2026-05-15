package com.loghub.dto;

import com.loghub.entity.LogLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class LogDTO {

    /**
     * DTO para registrar un nuevo log.
     */
    public record RegisterLogRequest(

            @NotBlank(message = "El mensaje es obligatorio.")
            String message,

            @NotNull(message = "El nivel de log es obligatorio (INFO, WARNING, ERROR, CRITICAL).")
            LogLevel logLevel,

            @NotNull(message = "El ID de la aplicación es obligatorio.")
            Long appId

    ) {}

    /**
     * DTO de respuesta al consultar logs.
     */
    public record LogResponse(
            Long id,
            String message,
            LogLevel logLevel,
            Long applicationId,
            String applicationName,
            LocalDateTime timestamp
    ) {}
}
