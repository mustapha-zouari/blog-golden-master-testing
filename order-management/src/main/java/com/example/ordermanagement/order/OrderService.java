package com.example.ordermanagement.order;

import com.example.order.OrderDto;
import com.example.order.OrderLineDto;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class OrderService {

    private final Map<String, OrderDto> orders = Map.of(
            "O-100", new OrderDto(
                    "O-100",
                    "Ada Lovelace",
                    List.of(
                            new OrderLineDto("BOOK-JAVA", 2, new BigDecimal("39.90")),
                            new OrderLineDto("COURSE-EE", 1, new BigDecimal("149.00"))),
                    new BigDecimal("228.80")),
            "O-200", new OrderDto(
                    "O-200",
                    "Grace Hopper",
                    List.of(new OrderLineDto("SUPPORT", 3, new BigDecimal("19.99"))),
                    new BigDecimal("59.97")));

    public OrderDto findOrder(final String orderId) {
        final var order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Unknown order: " + orderId);
        }
        return order;
    }
}
