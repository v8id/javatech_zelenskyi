package ua.edu.krnu.javatech.model;

import jakarta.persistence.*;

@Entity
@Table(name = "service_endpoints")
public class ServiceEndpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 255)
    private String url;

    @Column(nullable = false, length = 15)
    private String httpMethod;

    @Column(nullable = false)
    private int expectedStatusCode;

    @Column(nullable = false)
    private int timeoutMs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EndpointStatus status;

    @Column(nullable = false, length = 120)
    private String hostName;

    protected ServiceEndpoint() {
        // Required by JPA
    }

    public ServiceEndpoint(
            String name,
            String url,
            String httpMethod,
            int expectedStatusCode,
            int timeoutMs,
            EndpointStatus status,
            String hostName
    ) {
        this.name = name;
        this.url = url;
        this.httpMethod = httpMethod;
        this.expectedStatusCode = expectedStatusCode;
        this.timeoutMs = timeoutMs;
        this.status = status;
        this.hostName = hostName;
    }

    public ServiceEndpoint(
            Long id,
            String name,
            String url,
            String httpMethod,
            int expectedStatusCode,
            int timeoutMs,
            EndpointStatus status,
            String hostName
    ) {
        this(name, url, httpMethod, expectedStatusCode, timeoutMs, status, hostName);
        this.id = id;
    }

    public void update(
            String name,
            String url,
            String httpMethod,
            int expectedStatusCode,
            int timeoutMs,
            EndpointStatus status,
            String hostName
    ) {
        this.name = name;
        this.url = url;
        this.httpMethod = httpMethod;
        this.expectedStatusCode = expectedStatusCode;
        this.timeoutMs = timeoutMs;
        this.status = status;
        this.hostName = hostName;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getUrl() { return url; }
    public String getHttpMethod() { return httpMethod; }
    public int getExpectedStatusCode() { return expectedStatusCode; }
    public int getTimeoutMs() { return timeoutMs; }
    public EndpointStatus getStatus() { return status; }
    public String getHostName() { return hostName; }
}