package ua.edu.krnu.javatech.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.edu.krnu.javatech.dto.HealthCheckRequest;
import ua.edu.krnu.javatech.dto.HealthCheckResponse;
import ua.edu.krnu.javatech.service.HealthCheckService;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/endpoints/{endpointId}/health-checks")
public class HealthCheckController {

    private final HealthCheckService service;

    public HealthCheckController(HealthCheckService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<HealthCheckResponse>> findAll(@PathVariable Long endpointId) {
        return service.findByEndpointId(endpointId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(
            @PathVariable Long endpointId,
            @RequestBody HealthCheckRequest request
    ) {
        try {
            return service.create(endpointId, request)
                    .<ResponseEntity<?>>map(result -> {
                        URI location = URI.create(
                                "/api/endpoints/" + endpointId + "/health-checks/" + result.id()
                        );
                        return ResponseEntity.created(location).body(result);
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}