package com.example.invoicing;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.invoicing.order.OrderRestClient;
import com.example.order.OrderDto;
import com.example.order.OrderLineDto;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class InvoiceFacadeTest {

    private final InvoiceFacade invoiceFacade = new InvoiceFacade();

    @Test
    void createsInvoiceFromOrderTotal() {
        invoiceFacade.orderRestClient = new StubOrderRestClient();

        InvoiceDto invoice = invoiceFacade.createInvoice(new CreateInvoiceCommand("O-100", new BigDecimal("0.20")));

        assertThat(invoice.invoiceNumber()).isEqualTo("INV-O-100");
        assertThat(invoice.subtotal()).isEqualByComparingTo("228.80");
        assertThat(invoice.tax()).isEqualByComparingTo("45.76");
        assertThat(invoice.total()).isEqualByComparingTo("274.56");
    }

    private static class StubOrderRestClient implements OrderRestClient {

        @Override
        public OrderDto findOrder(String orderId) {
            return new OrderDto(
                    orderId,
                    "Ada Lovelace",
                    List.of(new OrderLineDto("BOOK-JAVA", 2, new BigDecimal("39.90"))),
                    new BigDecimal("228.80"));
        }
    }
}
