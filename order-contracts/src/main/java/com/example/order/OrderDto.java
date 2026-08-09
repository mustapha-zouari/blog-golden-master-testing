package com.example.order;

import java.math.BigDecimal;
import java.util.List;

public record OrderDto(String id, String customerName, List<OrderLineDto> lines, BigDecimal total) {
}
