package com.example.ordermanagement.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.order.OrderDto;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    private final OrderService orderService = new OrderService();

    @Test
    void findsKnownOrder() {
        OrderDto order = orderService.findOrder("O-100");

        assertThat(order.customerName()).isEqualTo("Ada Lovelace");
        assertThat(order.lines()).hasSize(2);
        assertThat(order.total()).isEqualByComparingTo("228.80");
    }

    @Test
    void rejectsUnknownOrder() {
        assertThatThrownBy(() -> orderService.findOrder("missing"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unknown order: missing");
    }
}
