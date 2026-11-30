package ua.edu.krnu.javatech.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "health_checks")
public class HealthCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int actualStatusCode;

    @Column(nullable = false)
    private int responseTimeMs;

    @Column(nullable = false)
    private boolean healthy;

    @Column(nullable = false)
    private Instant checkedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "endpoint_id", nullable = false)
    private ServiceEndpoint endpoint;

    protected HealthCheck() {
        // Required by JPA
    }

    public HealthCheck(
            int actualStatusCode,
            int responseTimeMs,
            boolean healthy,
            ServiceEndpoint endpoint
    ) {
        this.actualStatusCode = actualStatusCode;
        this.responseTimeMs = responseTimeMs;
        this.healthy = healthy;
        this.endpoint = endpoint;
        this.checkedAt = Instant.now();
    }

    public Long getId() { return id; }
    public int getActualStatusCode() { return actualStatusCode; }
    public int getResponseTimeMs() { return responseTimeMs; }
    public boolean isHealthy() { return healthy; }
    public Instant getCheckedAt() { return checkedAt; }
    public ServiceEndpoint getEndpoint() { return endpoint; }
}