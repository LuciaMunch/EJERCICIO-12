package com.loghub.controller;

import com.loghub.dto.ApplicationDTO.ApplicationResponse;
import com.loghub.dto.ApplicationDTO.RegisterApplicationRequest;
import com.loghub.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(
        name = "Aplicaciones",
        description = "Gestión de aplicaciones clientes registradas en LogHub"
)
public class ApplicationController {

    private final ApplicationService applicationService;

    // ──────────────────────────────────────────────
    // POST /api/applications — Registrar aplicación
    // ──────────────────────────────────────────────
    @PostMapping
    @SecurityRequirements   // Este endpoint no requiere API Key
    @Operation(
            summary = "Registrar nueva aplicación",
            description = """
            Registra una nueva aplicación cliente en LogHub.
            Al completarse, el sistema genera automáticamente una **API Key** (UUID único)
            que la aplicación deberá usar en la cabecera `X-API-KEY` para enviar logs.
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Aplicación registrada exitosamente.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApplicationResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos (validación fallida).",
                    content = @Content(mediaType = "application/problem+json")
            )
    })
    public ResponseEntity<ApplicationResponse> register(
            @Valid @RequestBody RegisterApplicationRequest request) {

        ApplicationResponse response = applicationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ──────────────────────────────────────────────
    // GET /api/applications — Listar aplicaciones
    // ──────────────────────────────────────────────
    @GetMapping
    @SecurityRequirements
    @Operation(
            summary = "Listar aplicaciones registradas",
            description = "Retorna todas las aplicaciones registradas en LogHub."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de aplicaciones obtenida exitosamente.",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ApplicationResponse.class))
                    )
            )
    })
    public ResponseEntity<List<ApplicationResponse>> findAll() {
        return ResponseEntity.ok(applicationService.findAll());
    }

    // ──────────────────────────────────────────────
    // GET /api/applications/{id} — Obtener por ID
    // ──────────────────────────────────────────────
    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(
            summary = "Obtener aplicación por ID",
            description = "Retorna los datos de una aplicación específica por su ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Aplicación encontrada.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApplicationResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Aplicación no encontrada.",
                    content = @Content(mediaType = "application/problem+json")
            )
    })
    public ResponseEntity<ApplicationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.findById(id));
    }
}
