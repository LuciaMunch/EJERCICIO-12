package com.loghub.service;

import com.loghub.dto.ApplicationDTO.ApplicationResponse;
import com.loghub.dto.ApplicationDTO.RegisterApplicationRequest;
import com.loghub.entity.Application;
import com.loghub.exception.ApplicationNotFoundException;
import com.loghub.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    @Transactional
    public ApplicationResponse register(RegisterApplicationRequest request) {
        Application application = Application.builder()
                .name(request.name())
                .description(request.description())
                .responsibleEmail(request.responsibleEmail())
                .apiKey(UUID.randomUUID().toString())
                .build();

        Application saved = applicationRepository.save(application);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> findAll() {
        return applicationRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse findById(Long id) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException(id));
        return toResponse(app);
    }

    // ──────────────────────────────────────────────
    // Internal mapper
    // ──────────────────────────────────────────────
    private ApplicationResponse toResponse(Application app) {
        return new ApplicationResponse(
                app.getId(),
                app.getName(),
                app.getDescription(),
                app.getResponsibleEmail(),
                app.getApiKey()
        );
    }
}
