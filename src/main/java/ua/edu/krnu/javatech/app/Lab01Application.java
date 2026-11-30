package ua.edu.krnu.javatech.app;

import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ProcessingResult;
import ua.edu.krnu.javatech.model.ServiceEndpoint;
import ua.edu.krnu.javatech.service.ConcurrentProcessingService;

import java.util.ArrayList;
import java.util.List;

public class Lab01Application {

    public static void main(String[] args) throws Exception {
        List<ServiceEndpoint> endpoints = createEndpoints(30);
        ConcurrentProcessingService service = new ConcurrentProcessingService();

        measure("Sequential", () -> service.sequential(endpoints));
        measure("Fixed pool (4 threads)", () -> service.fixedPool(endpoints));
        measure("Virtual threads", () -> service.virtualThreads(endpoints));
    }

    private static List<ServiceEndpoint> createEndpoints(int count) {
        List<ServiceEndpoint> result = new ArrayList<>();
        EndpointStatus[] states = EndpointStatus.values();
        String[] methods = {"GET", "POST", "HEAD"};

        for (int i = 1; i <= count; i++) {
            result.add(new ServiceEndpoint(
                    (long) i,
                    "api-service-" + i,
                    "https://api.internal.local/v1/health/" + i,
                    methods[i % methods.length],
                    200,
                    1000 + (i % 4) * 500,
                    states[i % states.length],
                    "node-0" + ((i % 5) + 1) + ".krnu.local"
            ));
        }
        return result;
    }

    private static void measure(String mode, Task task) throws Exception {
        long start = System.nanoTime();
        List<ProcessingResult> results = task.run();
        double timeMs = (System.nanoTime() - start) / 1_000_000.0;
        long ok = results.stream().filter(ProcessingResult::success).count();
        long virtual = results.stream().filter(ProcessingResult::virtualThread).count();

        System.out.printf("%s: %.2f ms, processed=%d, success=%d, virtual=%d%n",
                mode, timeMs, results.size(), ok, virtual);
    }

    @FunctionalInterface
    private interface Task {
        List<ProcessingResult> run() throws Exception;
    }
}