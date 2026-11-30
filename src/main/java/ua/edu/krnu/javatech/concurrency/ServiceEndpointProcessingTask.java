package ua.edu.krnu.javatech.concurrency;

import ua.edu.krnu.javatech.model.ProcessingResult;
import ua.edu.krnu.javatech.model.ServiceEndpoint;

import java.util.concurrent.Callable;

public class ServiceEndpointProcessingTask implements Callable<ProcessingResult> {
    private final ServiceEndpoint endpoint;

    public ServiceEndpointProcessingTask(ServiceEndpoint endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public ProcessingResult call() throws InterruptedException {
        long delayMs = 100 + (endpoint.getId() % 5) * 50;
        Thread.sleep(delayMs); // імітація блокуючого мережевого HTTP-запиту

        Thread current = Thread.currentThread();
        boolean success = endpoint.getUrl() != null
                && !endpoint.getUrl().isBlank()
                && delayMs <= endpoint.getTimeoutMs();

        return new ProcessingResult(
                endpoint.getId(),
                endpoint.getName(),
                success,
                current.threadId(),
                current.isVirtual(),
                delayMs
        );
    }
}