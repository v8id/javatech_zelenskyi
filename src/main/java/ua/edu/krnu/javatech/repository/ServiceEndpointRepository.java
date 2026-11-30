package ua.edu.krnu.javatech.repository;

import org.springframework.stereotype.Repository;
import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ServiceEndpoint;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class ServiceEndpointRepository {

    private final ConcurrentMap<Long, ServiceEndpoint> storage = new ConcurrentHashMap<>();

    public ServiceEndpointRepository() {
        save(new ServiceEndpoint(
                1L, "gateway-api", "https://api.krnu.local/v1/gateway/health",
                "GET", 200, 1000, EndpointStatus.ONLINE, "node-01.krnu.local"
        ));
        save(new ServiceEndpoint(
                2L, "billing-service", "https://api.krnu.local/v1/billing/status",
                "GET", 200, 2000, EndpointStatus.DEGRADED, "node-02.krnu.local"
        ));
        save(new ServiceEndpoint(
                3L, "legacy-sync", "https://api.krnu.local/v1/sync/ping",
                "HEAD", 204, 1500, EndpointStatus.OFFLINE, "node-03.krnu.local"
        ));
    }

    public List<ServiceEndpoint> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(ServiceEndpoint::getId))
                .toList();
    }

    public List<ServiceEndpoint> findByStatus(EndpointStatus status) {
        return storage.values().stream()
                .filter(endpoint -> endpoint.getStatus() == status)
                .sorted(Comparator.comparing(ServiceEndpoint::getId))
                .toList();
    }

    public Optional<ServiceEndpoint> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public ServiceEndpoint save(ServiceEndpoint endpoint) {
        storage.put(endpoint.getId(), endpoint);
        return endpoint;
    }

    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}