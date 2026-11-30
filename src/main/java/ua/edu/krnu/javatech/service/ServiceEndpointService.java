package ua.edu.krnu.javatech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.krnu.javatech.dto.ServiceEndpointRequest;
import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ServiceEndpoint;
import ua.edu.krnu.javatech.repository.HealthCheckRepository;
import ua.edu.krnu.javatech.repository.ServiceEndpointRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ServiceEndpointService {

    private final ServiceEndpointRepository repository;
    private final HealthCheckRepository healthCheckRepository;

    public ServiceEndpointService(ServiceEndpointRepository repository,
                                  HealthCheckRepository healthCheckRepository) {
        this.repository = repository;
        this.healthCheckRepository = healthCheckRepository;
    }

    public List<ServiceEndpoint> findAll(EndpointStatus status) {
        if (status == null) {
            return repository.findAll();
        }
        return repository.findByStatusOrderByIdAsc(status);
    }

    public Optional<ServiceEndpoint> findById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public ServiceEndpoint create(ServiceEndpointRequest request) {
        validate(request);
        ServiceEndpoint endpoint = new ServiceEndpoint(
                request.name().trim(),
                request.url().trim(),
                request.httpMethod().trim().toUpperCase(),
                request.expectedStatusCode(),
                request.timeoutMs(),
                request.status(),
                request.hostName().trim()
        );
        return repository.save(endpoint);
    }

    @Transactional
    public Optional<ServiceEndpoint> update(Long id, ServiceEndpointRequest request) {
        validate(request);
        return repository.findById(id).map(endpoint -> {
            endpoint.update(
                    request.name().trim(),
                    request.url().trim(),
                    request.httpMethod().trim().toUpperCase(),
                    request.expectedStatusCode(),
                    request.timeoutMs(),
                    request.status(),
                    request.hostName().trim()
            );
            return repository.save(endpoint);
        });
    }

    @Transactional
    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        healthCheckRepository.deleteByEndpoint_Id(id);
        repository.deleteById(id);
        return true;
    }

    private static void validate(ServiceEndpointRequest request) {
        if (request == null
                || isBlank(request.name())
                || isBlank(request.url())
                || isBlank(request.httpMethod())
                || isBlank(request.hostName())
                || request.expectedStatusCode() == null
                || request.timeoutMs() == null
                || request.status() == null) {
            throw new IllegalArgumentException("Required fields are missing.");
        }
        if (request.expectedStatusCode() < 100 || request.expectedStatusCode() > 599) {
            throw new IllegalArgumentException("Expected HTTP status code must be between 100 and 599.");
        }
        if (request.timeoutMs() <= 0) {
            throw new IllegalArgumentException("Timeout must be greater than 0 ms.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}