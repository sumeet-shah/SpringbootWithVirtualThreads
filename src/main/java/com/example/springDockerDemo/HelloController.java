package com.example.springDockerDemo;

import com.example.springDockerDemo.models.Recommendation;
import com.example.springDockerDemo.service.ProcessData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.StructuredTaskScope;

@RestController
public class HelloController {

    private final ProcessData service;

    public HelloController(ProcessData service) {
        this.service = service;
    }

    @GetMapping
    public String sayHello() {
        return "Hello, Docker!";
    }

    @GetMapping(path = "/process")
    public List<Recommendation> ProcessRecommendations() {
        // start time measurement
        long startTime = System.currentTimeMillis();

        var recommendationCF = CompletableFuture.supplyAsync(this.service::getUsers)
                .thenComposeAsync(users -> CompletableFuture.supplyAsync(() -> this.service.getRecommendations(users)));
        var orderCF = CompletableFuture.supplyAsync(this.service::getOrders);

        var data = orderCF.thenCombine(recommendationCF, (orders, recommendations) -> {
            // Process orders and recommendations together
            System.out.println("Orders: " + orders);
            System.out.println("Recommendations: " + recommendations);
            return recommendations;
        }).join(); // Wait for both to complete

        // end time measurement
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        System.out.println("Execution time: " + duration + " milliseconds");
        return data;

    }

    @GetMapping("/processV2")
    public List<Recommendation> ProcessRecommendationsV2() {
        // start time measurement
        long startTime = System.currentTimeMillis();
        List<Recommendation> data = null;
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {

            var future = executor.submit(() -> {
                var orders = this.service.getOrders();
                var users = this.service.getUsers();
                var recommendations = this.service.getRecommendations(users);
                // Process orders and recommendations together
                System.out.println("Orders: " + orders);
                System.out.println("Recommendations: " + recommendations);
                return recommendations;
            });

            data = future.get();// Wait for the task to complete and get the result
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);

        }

        // end time measurement
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        System.out.println("Execution time: " + duration + " milliseconds");

        return data;

    }

    @GetMapping("/processV3")
    public List<Recommendation> ProcessRecommendationsV3() throws ExecutionException, InterruptedException {
        // start time measurement
        long startTime = System.currentTimeMillis();
        List<Recommendation> data = null;

        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {

            var order = scope.fork(() -> this.service.getOrders());
            var users = scope.fork(() -> this.service.getUsers());
            scope.join(); // Wait for both tasks to complete

            scope.throwIfFailed();

            var recommendations = scope.fork(() -> this.service.getRecommendations(users.get()));
            // Process orders and recommendations together
            scope.join();
            data = recommendations.get();

        }

        // end time measurement
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Alternative for future-proofing
        System.out.println("Execution time: " + duration + " milliseconds");
        return data;

    }

}