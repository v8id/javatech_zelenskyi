package ua.edu.krnu.javatech.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ServiceEndpoint;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

public class ServiceEndpointServlet extends HttpServlet {

    private final List<ServiceEndpoint> endpoints = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(100);

    @Override
    public void init() {
        endpoints.add(new ServiceEndpoint(
                1L, "gateway-api", "https://api.krnu.local/v1/gateway/health",
                "GET", 200, 1000, EndpointStatus.ONLINE, "node-01.krnu.local"
        ));
        endpoints.add(new ServiceEndpoint(
                2L, "billing-service", "https://api.krnu.local/v1/billing/status",
                "GET", 200, 2000, EndpointStatus.DEGRADED, "node-02.krnu.local"
        ));
        endpoints.add(new ServiceEndpoint(
                3L, "legacy-sync", "https://api.krnu.local/v1/sync/ping",
                "HEAD", 204, 1500, EndpointStatus.OFFLINE, "node-03.krnu.local"
        ));
        System.out.println("ServiceEndpointServlet initialized.");
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        String statusFilter = request.getParameter("status");

        HttpSession session = request.getSession(false);
        String message = null;
        if (session != null) {
            Object value = session.getAttribute("message");
            if (value != null) {
                message = value.toString();
                session.removeAttribute("message");
            }
        }

        PrintWriter out = response.getWriter();
        out.println("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Service Endpoints</title>
                </head>
                <body>
                <h1>Web / API Service Endpoints</h1>
                """);

        if (message != null) {
            out.printf("<p><strong>%s</strong></p>%n", escapeHtml(message));
        }

        out.println("""
                <p><a href="/endpoint-form.html">Add new service endpoint</a></p>
                <p>
                  Filter by status:
                  <a href="/endpoints">ALL</a> |
                  <a href="/endpoints?status=ONLINE">ONLINE</a> |
                  <a href="/endpoints?status=OFFLINE">OFFLINE</a> |
                  <a href="/endpoints?status=DEGRADED">DEGRADED</a> |
                  <a href="/endpoints?status=MAINTENANCE">MAINTENANCE</a>
                </p>
                <table border="1" cellpadding="5">
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>URL</th>
                    <th>Method</th>
                    <th>Expected Code</th>
                    <th>Timeout (ms)</th>
                    <th>Status</th>
                    <th>Host</th>
                </tr>
                """);

        for (ServiceEndpoint ep : endpoints) {
            if (statusFilter != null
                    && !statusFilter.isBlank()
                    && !ep.getStatus().name().equalsIgnoreCase(statusFilter)) {
                continue;
            }
            out.printf("""
                    <tr>
                      <td>%d</td>
                      <td>%s</td>
                      <td>%s</td>
                      <td>%s</td>
                      <td>%d</td>
                      <td>%d</td>
                      <td>%s</td>
                      <td>%s</td>
                    </tr>
                    """,
                    ep.getId(),
                    escapeHtml(ep.getName()),
                    escapeHtml(ep.getUrl()),
                    escapeHtml(ep.getHttpMethod()),
                    ep.getExpectedStatusCode(),
                    ep.getTimeoutMs(),
                    ep.getStatus(),
                    escapeHtml(ep.getHostName())
            );
        }

        out.println("""
                </table>
                <p><a href="/">Home</a></p>
                </body>
                </html>
                """);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String url = request.getParameter("url");
        String httpMethod = request.getParameter("httpMethod");
        String expectedCodeText = request.getParameter("expectedStatusCode");
        String timeoutText = request.getParameter("timeoutMs");
        String hostName = request.getParameter("hostName");
        String statusText = request.getParameter("status");

        if (isBlank(name) || isBlank(url) || isBlank(httpMethod) || isBlank(hostName)) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Required text fields (name, url, httpMethod, hostName) must not be empty."
            );
            return;
        }

        int expectedStatusCode;
        int timeoutMs;
        try {
            expectedStatusCode = Integer.parseInt(expectedCodeText.trim());
            timeoutMs = Integer.parseInt(timeoutText.trim());
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Expected status code and timeout must be valid integers."
            );
            return;
        }

        if (expectedStatusCode < 100 || expectedStatusCode > 599 || timeoutMs <= 0) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid HTTP status code range or non-positive timeout."
            );
            return;
        }

        EndpointStatus status;
        try {
            status = EndpointStatus.valueOf(statusText);
        } catch (IllegalArgumentException | NullPointerException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid endpoint status."
            );
            return;
        }

        ServiceEndpoint endpoint = new ServiceEndpoint(
                idSequence.incrementAndGet(),
                name.trim(),
                url.trim(),
                httpMethod.trim().toUpperCase(),
                expectedStatusCode,
                timeoutMs,
                status,
                hostName.trim()
        );
        endpoints.add(endpoint);

        HttpSession session = request.getSession();
        session.setAttribute("message", "Service endpoint '" + endpoint.getName() + "' was added.");

        response.sendRedirect(request.getContextPath() + "/endpoints");
    }

    @Override
    public void destroy() {
        System.out.println("ServiceEndpointServlet destroyed.");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}