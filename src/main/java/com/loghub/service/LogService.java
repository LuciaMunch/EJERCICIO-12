package com.loghub.service;

import com.loghub.dto.LogDTO.LogResponse;
import com.loghub.dto.LogDTO.RegisterLogRequest;
import com.loghub.entity.Application;
import com.loghub.entity.Log;
import com.loghub.exception.ApplicationNotFoundException;
import com.loghub.exception.InvalidApiKeyException;
import com.loghub.repository.ApplicationRepository;
import com.loghub.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LogService {

    private final LogRepository logRepository;
    private final ApplicationRepository applicationRepository;

    /**
     * Registra un log validando que la API Key pertenezca a la aplicación indicada.
     */
    @Transactional
    public LogResponse registerLog(RegisterLogRequest request, String apiKey) {
        // 1. Buscar la aplicación por ID
        Application application = applicationRepository.findById(request.appId())
                .orElseThrow(() -> new ApplicationNotFoundException(request.appId()));

        // 2. Validar que la API Key coincida con la de esa aplicación
        if (!application.getApiKey().equals(apiKey)) {
            throw new InvalidApiKeyException(
                    "La API Key provista no corresponde a la aplicación con ID: " + request.appId());
        }

        // 3. Crear y persistir el log
        Log log = Log.builder()
                .message(request.message())
                .logLevel(request.logLevel())
                .application(application)
                .timestamp(LocalDateTime.now())
                .build();

        Log saved = logRepository.save(log);
        return toResponse(saved);
    }

    /**
     * Consulta logs con filtros opcionales: appId, desde, hasta.
     */
    @Transactional(readOnly = true)
    public List<LogResponse> findLogs(Long appId, LocalDateTime from, LocalDateTime to) {
        // Si se filtra por appId, verificar que la aplicación exista
        if (appId != null) {
            applicationRepository.findById(appId)
                    .orElseThrow(() -> new ApplicationNotFoundException(appId));
        }

        return logRepository.findByFilters(appId, from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ──────────────────────────────────────────────
    // Internal mapper
    // ──────────────────────────────────────────────
    private LogResponse toResponse(Log log) {
        return new LogResponse(
                log.getId(),
                log.getMessage(),
                log.getLogLevel(),
                log.getApplication().getId(),
                log.getApplication().getName(),
                log.getTimestamp()
        );
    }
}