package ua.edu.krnu.javatech.dto;

import ua.edu.krnu.javatech.model.EndpointStatus;

public record ServiceEndpointRequest(
        String name,
        String url,
        String httpMethod,
        Integer expectedStatusCode,
        Integer timeoutMs,
        EndpointStatus status,
        String hostName
) {}