package ua.edu.krnu.javatech.service;

import ua.edu.krnu.javatech.concurrency.ServiceEndpointProcessingTask;
import ua.edu.krnu.javatech.model.ProcessingResult;
import ua.edu.krnu.javatech.model.ServiceEndpoint;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ConcurrentProcessingService {

    public List<ProcessingResult> sequential(List<ServiceEndpoint> endpoints) throws Exception {
        List<ProcessingResult> results = new ArrayList<>();
        for (ServiceEndpoint endpoint : endpoints) {
            results.add(new ServiceEndpointProcessingTask(endpoint).call());
        }
        return results;
    }

    public List<ProcessingResult> fixedPool(List<ServiceEndpoint> endpoints) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            return execute(endpoints, executor);
        }
    }

    public List<ProcessingResult> virtualThreads(List<ServiceEndpoint> endpoints) throws Exception {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            return execute(endpoints, executor);
        }
    }

    private List<ProcessingResult> execute(List<ServiceEndpoint> endpoints,
                                           ExecutorService executor) throws Exception {
        List<Future<ProcessingResult>> futures = new ArrayList<>();
        for (ServiceEndpoint endpoint : endpoints) {
            futures.add(executor.submit(new ServiceEndpointProcessingTask(endpoint)));
        }
        List<ProcessingResult> results = new ArrayList<>();
        for (Future<ProcessingResult> future : futures) {
            results.add(future.get());
        }
        return results;
    }
}