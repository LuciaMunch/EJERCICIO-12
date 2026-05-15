package com.loghub.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loghub.repository.ApplicationRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;

/**
 * Filtro que protege el endpoint POST /api/logs.
 * Verifica que la cabecera X-API-KEY exista y corresponda
 * a una aplicación registrada en la base de datos.
 *
 * Nota: la validación cruzada (API Key vs appId) se realiza
 * en LogService para mantener la lógica de negocio centralizada.
 * Este filtro solo verifica que la clave exista en el sistema.
 */
@Component
@RequiredArgsConstructor
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-KEY";
    private static final String PROTECTED_PATH = "/api/logs";

    private final ApplicationRepository applicationRepository;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // Solo proteger POST /api/logs
        boolean isProtected = path.equals(PROTECTED_PATH) && "POST".equalsIgnoreCase(method);

        if (!isProtected) {
            filterChain.doFilter(request, response);
            return;
        }

        String apiKey = request.getHeader(API_KEY_HEADER);

        if (apiKey == null || apiKey.isBlank()) {
            writeError(response, HttpStatus.UNAUTHORIZED,
                    "Falta la cabecera X-API-KEY.",
                    request.getRequestURI());
            return;
        }

        boolean keyExists = applicationRepository.findByApiKey(apiKey).isPresent();
        if (!keyExists) {
            writeError(response, HttpStatus.UNAUTHORIZED,
                    "La API Key proporcionada no es válida.",
                    request.getRequestURI());
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeError(HttpServletResponse response,
                            HttpStatus status,
                            String detail,
                            String path) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle("API Key Inválida");
        problem.setType(URI.create("https://loghub.api/errors/invalid-api-key"));
        problem.setInstance(URI.create(path));

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(problem));
    }
}
