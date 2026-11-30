package ua.edu.krnu.javatech.dto;

import java.time.Instant;

public record HealthCheckResponse(
        Long id,
        int actualStatusCode,
        int responseTimeMs,
        boolean healthy,
        Instant checkedAt,
        Long endpointId
) {}