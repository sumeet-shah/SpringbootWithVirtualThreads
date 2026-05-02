package com.example.springDockerDemo.service;

import com.example.springDockerDemo.models.Order;
import com.example.springDockerDemo.models.Recommendation;
import com.example.springDockerDemo.models.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcessData {

    public List<User> getUsers() {
        try {
            Thread.sleep(1000); // Simulate delay
        } catch (InterruptedException e) {
            System.out.println("Error fetching users: " + e.getMessage());
        }
        return List.of(
                new User("1", "Alice"),
                new User("2", "Bob"),
                new User("3", "Charlie")
        );
    }

    // get orders data
    public List<Order> getOrders() {
        try {
            Thread.sleep(1000); // Simulate delay
        } catch (InterruptedException e) {
            System.out.println("Error fetching users: " + e.getMessage());
        }
        return List.of(
                new Order("1", "1", "Laptop"),
                new Order("2", "2", "Phone"),
                new Order("3", "3", "Tablet")
        );
    }

    // get recommendations data
    public List<Recommendation> getRecommendations(List<User> users) {
        try {
            Thread.sleep(1000); // Simulate delay
        } catch (InterruptedException e) {
            System.out.println("Error fetching users: " + e.getMessage());
        }

        return users.stream()
                .map(user ->
                        new Recommendation("rec-" + user.userId(),
                                user.userId(),
                                "Recommended Product for " + user.name()))
                .toList();

    }

}