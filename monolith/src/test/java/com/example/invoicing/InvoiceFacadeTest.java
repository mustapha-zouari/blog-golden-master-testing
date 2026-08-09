package com.example.invoicing;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ordermanagement.order.OrderService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class InvoiceFacadeTest {

    private final InvoiceFacade invoiceFacade = new InvoiceFacade();

    @Test
    void createsInvoiceFromOrderTotal() {
        invoiceFacade.orderService = new OrderService();

        InvoiceDto invoice = invoiceFacade.createInvoice(new CreateInvoiceCommand("O-100", new BigDecimal("0.20")));

        assertThat(invoice.invoiceNumber()).isEqualTo("INV-O-100");
        assertThat(invoice.subtotal()).isEqualByComparingTo("228.80");
        assertThat(invoice.tax()).isEqualByComparingTo("45.76");
        assertThat(invoice.total()).isEqualByComparingTo("274.56");
    }
}
