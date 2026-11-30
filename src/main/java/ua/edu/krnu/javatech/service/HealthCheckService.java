package ua.edu.krnu.javatech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.krnu.javatech.dto.HealthCheckRequest;
import ua.edu.krnu.javatech.dto.HealthCheckResponse;
import ua.edu.krnu.javatech.model.HealthCheck;
import ua.edu.krnu.javatech.repository.HealthCheckRepository;
import ua.edu.krnu.javatech.repository.ServiceEndpointRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;
    private final ServiceEndpointRepository endpointRepository;

    public HealthCheckService(
            HealthCheckRepository healthCheckRepository,
            ServiceEndpointRepository endpointRepository
    ) {
        this.healthCheckRepository = healthCheckRepository;
        this.endpointRepository = endpointRepository;
    }

    public Optional<List<HealthCheckResponse>> findByEndpointId(Long endpointId) {
        if (!endpointRepository.existsById(endpointId)) {
            return Optional.empty();
        }
        return Optional.of(
                healthCheckRepository.findByEndpoint_IdOrderByCheckedAtDesc(endpointId)
                        .stream()
                        .map(HealthCheckService::toResponse)
                        .toList()
        );
    }

    @Transactional
    public Optional<HealthCheckResponse> create(Long endpointId, HealthCheckRequest request) {
        validate(request);
        return endpointRepository.findById(endpointId).map(endpoint -> {
            HealthCheck check = new HealthCheck(
                    request.actualStatusCode(),
                    request.responseTimeMs(),
                    request.healthy(),
                    endpoint
            );
            return toResponse(healthCheckRepository.save(check));
        });
    }

    private static void validate(HealthCheckRequest request) {
        if (request == null
                || request.actualStatusCode() == null
                || request.responseTimeMs() == null
                || request.healthy() == null) {
            throw new IllegalArgumentException("Required health check fields are missing.");
        }
        if (request.actualStatusCode() < 100 || request.actualStatusCode() > 599) {
            throw new IllegalArgumentException("Actual HTTP status code must be between 100 and 599.");
        }
        if (request.responseTimeMs() < 0) {
            throw new IllegalArgumentException("Response time cannot be negative.");
        }
    }

    private static HealthCheckResponse toResponse(HealthCheck check) {
        return new HealthCheckResponse(
                check.getId(),
                check.getActualStatusCode(),
                check.getResponseTimeMs(),
                check.isHealthy(),
                check.getCheckedAt(),
                check.getEndpoint().getId()
        );
    }
}