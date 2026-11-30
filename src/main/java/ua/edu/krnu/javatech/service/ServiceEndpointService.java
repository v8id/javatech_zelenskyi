package ua.edu.krnu.javatech.service;

import org.springframework.stereotype.Service;
import ua.edu.krnu.javatech.dto.ServiceEndpointRequest;
import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ServiceEndpoint;
import ua.edu.krnu.javatech.repository.ServiceEndpointRepository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ServiceEndpointService {

    private final ServiceEndpointRepository repository;
    private final AtomicLong idSequence = new AtomicLong(100);

    public ServiceEndpointService(ServiceEndpointRepository repository) {
        this.repository = repository;
    }

    public List<ServiceEndpoint> findAll(EndpointStatus status) {
        return status == null
                ? repository.findAll()
                : repository.findByStatus(status);
    }

    public Optional<ServiceEndpoint> findById(Long id) {
        return repository.findById(id);
    }

    public ServiceEndpoint create(ServiceEndpointRequest request) {
        validate(request);
        ServiceEndpoint endpoint = new ServiceEndpoint(
                idSequence.incrementAndGet(),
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

    public Optional<ServiceEndpoint> update(Long id, ServiceEndpointRequest request) {
        validate(request);
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        ServiceEndpoint updated = new ServiceEndpoint(
                id,
                request.name().trim(),
                request.url().trim(),
                request.httpMethod().trim().toUpperCase(),
                request.expectedStatusCode(),
                request.timeoutMs(),
                request.status(),
                request.hostName().trim()
        );
        return Optional.of(repository.save(updated));
    }

    public boolean delete(Long id) {
        return repository.deleteById(id);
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