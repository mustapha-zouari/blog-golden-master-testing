package com.example.ordermanagement.order;

import java.math.BigDecimal;
import java.util.List;

public record Order(String id, String customerName, List<OrderLine> lines, BigDecimal total) {
}
