package ua.edu.krnu.javatech.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.edu.krnu.javatech.dto.ServiceEndpointRequest;
import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ServiceEndpoint;
import ua.edu.krnu.javatech.service.ServiceEndpointService;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/endpoints")
public class ServiceEndpointController {

    private final ServiceEndpointService service;

    public ServiceEndpointController(ServiceEndpointService service) {
        this.service = service;
    }

    @GetMapping
    public List<ServiceEndpoint> findAll(
            @RequestParam(required = false) EndpointStatus status
    ) {
        return service.findAll(status);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceEndpoint> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ServiceEndpointRequest request) {
        try {
            ServiceEndpoint created = service.create(request);
            URI location = URI.create("/api/endpoints/" + created.getId());
            return ResponseEntity.created(location).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody ServiceEndpointRequest request
    ) {
        try {
            return service.update(id, request)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}