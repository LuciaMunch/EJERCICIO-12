package com.loghub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// ──────────────────────────────────────────────
// REQUEST DTOs
// ──────────────────────────────────────────────

public class ApplicationDTO {

    /**
     * DTO para registrar una nueva aplicación.
     */
    public record RegisterApplicationRequest(

            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres.")
            String name,

            @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.")
            String description,

            @NotBlank(message = "El correo del responsable es obligatorio.")
            @Email(message = "El correo ingresado no es válido.")
            String responsibleEmail

    ) {}

    /**
     * DTO de respuesta al registrar o listar una aplicación.
     */
    public record ApplicationResponse(
            Long id,
            String name,
            String description,
            String responsibleEmail,
            String apiKey
    ) {}
}