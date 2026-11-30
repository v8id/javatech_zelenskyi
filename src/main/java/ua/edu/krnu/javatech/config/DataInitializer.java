package ua.edu.krnu.javatech.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ServiceEndpoint;
import ua.edu.krnu.javatech.repository.ServiceEndpointRepository;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(ServiceEndpointRepository repository) {
        return args -> {
            if (repository.count() != 0) {
                return;
            }
            repository.saveAll(List.of(
                    new ServiceEndpoint(
                            "gateway-api",
                            "https://api.krnu.local/v1/gateway/health",
                            "GET",
                            200,
                            1000,
                            EndpointStatus.ONLINE,
                            "node-01.krnu.local"
                    ),
                    new ServiceEndpoint(
                            "billing-service",
                            "https://api.krnu.local/v1/billing/status",
                            "GET",
                            200,
                            2000,
                            EndpointStatus.DEGRADED,
                            "node-02.krnu.local"
                    ),
                    new ServiceEndpoint(
                            "legacy-sync",
                            "https://api.krnu.local/v1/sync/ping",
                            "HEAD",
                            204,
                            1500,
                            EndpointStatus.OFFLINE,
                            "node-03.krnu.local"
                    )
            ));
        };
    }
}