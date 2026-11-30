package ua.edu.krnu.javatech.dto;

public record HealthCheckRequest(
        Integer actualStatusCode,
        Integer responseTimeMs,
        Boolean healthy
) {}