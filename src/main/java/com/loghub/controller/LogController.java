package com.loghub.controller;

import com.loghub.dto.LogDTO.LogResponse;
import com.loghub.dto.LogDTO.RegisterLogRequest;
import com.loghub.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@Tag(
        name = "Logs",
        description = "Gestión y consulta de logs de eventos registrados por las aplicaciones cliente"
)
public class LogController {

    private final LogService logService;

    // ──────────────────────────────────────────────
    // POST /api/logs — Registrar log (protegido con API Key)
    // ──────────────────────────────────────────────
    @PostMapping
    @SecurityRequirement(name = "X-API-KEY")
    @Operation(
            summary = "Registrar un log",
            description = """
            Registra un nuevo evento de log. **Requiere la cabecera `X-API-KEY`** con la clave
            de la aplicación que envía el log.
            
            La API Key debe corresponder a la aplicación indicada en el campo `appId`.
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Log registrado exitosamente.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LogResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos (validación fallida).",
                    content = @Content(mediaType = "application/problem+json")
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "API Key ausente, inválida o no pertenece a la aplicación indicada.",
                    content = @Content(mediaType = "application/problem+json")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "La aplicación con el ID indicado no existe.",
                    content = @Content(mediaType = "application/problem+json")
            )
    })
    public ResponseEntity<LogResponse> registerLog(
            @Valid @RequestBody RegisterLogRequest request,
            @RequestHeader("X-API-KEY")
            @Parameter(
                    description = "API Key de la aplicación registrada en LogHub.",
                    required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            String apiKey) {

        LogResponse response = logService.registerLog(request, apiKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ──────────────────────────────────────────────
    // GET /api/logs — Consultar logs con filtros
    // ──────────────────────────────────────────────
    @GetMapping
    @SecurityRequirements
    @Operation(
            summary = "Consultar logs",
            description = """
            Retorna un listado de logs ordenados por fecha descendente.
            Soporta filtros opcionales:
            - `appId`: filtra por ID de aplicación.
            - `from`: fecha/hora de inicio (inclusive). Formato: `yyyy-MM-dd'T'HH:mm:ss`.
            - `to`: fecha/hora de fin (inclusive). Formato: `yyyy-MM-dd'T'HH:mm:ss`.
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Listado de logs obtenido exitosamente.",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = LogResponse.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "La aplicación indicada en appId no existe.",
                    content = @Content(mediaType = "application/problem+json")
            )
    })
    public ResponseEntity<List<LogResponse>> findLogs(
            @RequestParam(required = false)
            @Parameter(description = "ID de la aplicación para filtrar logs.", example = "1")
            Long appId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            @Parameter(description = "Fecha/hora de inicio del rango (ISO 8601).", example = "2024-01-01T00:00:00")
            LocalDateTime from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            @Parameter(description = "Fecha/hora de fin del rango (ISO 8601).", example = "2024-12-31T23:59:59")
            LocalDateTime to) {

        List<LogResponse> logs = logService.findLogs(appId, from, to);
        return ResponseEntity.ok(logs);
    }
}