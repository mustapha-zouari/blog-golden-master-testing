package com.example.ordermanagement.order;

import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class OrderService {

    private final Map<String, Order> orders = Map.of(
            "O-100", new Order(
                    "O-100",
                    "Ada Lovelace",
                    List.of(
                            new OrderLine("BOOK-JAVA", 2, new BigDecimal("39.90")),
                            new OrderLine("COURSE-EE", 1, new BigDecimal("149.00"))),
                    new BigDecimal("228.80")),
            "O-200", new Order(
                    "O-200",
                    "Grace Hopper",
                    List.of(new OrderLine("SUPPORT", 3, new BigDecimal("19.99"))),
                    new BigDecimal("59.97")));

    public Order findOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Unknown order: " + orderId);
        }
        return order;
    }
}
