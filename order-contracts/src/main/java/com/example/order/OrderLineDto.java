package com.example.order;

import java.math.BigDecimal;

public record OrderLineDto(String sku, int quantity, BigDecimal unitPrice) {
}
