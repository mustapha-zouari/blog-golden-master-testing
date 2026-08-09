package com.example.invoicing;

import java.math.BigDecimal;

public record CreateInvoiceCommand(String orderId, BigDecimal taxRate) {
}
