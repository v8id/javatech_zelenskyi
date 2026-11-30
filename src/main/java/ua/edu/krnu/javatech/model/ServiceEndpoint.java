package ua.edu.krnu.javatech.model;

public class ServiceEndpoint {
    private final Long id;
    private final String name;
    private final String url;
    private final String httpMethod;
    private final int expectedStatusCode;
    private final int timeoutMs;
    private final EndpointStatus status;
    private final String hostName;

    public ServiceEndpoint(Long id, String name, String url, String httpMethod,
                           int expectedStatusCode, int timeoutMs,
                           EndpointStatus status, String hostName) {
        this.id = id;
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