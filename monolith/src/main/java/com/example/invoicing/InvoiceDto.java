package com.example.invoicing;

import java.math.BigDecimal;

public record InvoiceDto(String invoiceNumber, String orderId, BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
}
