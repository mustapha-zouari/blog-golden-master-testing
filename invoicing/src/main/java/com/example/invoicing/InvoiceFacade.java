package com.example.invoicing;

import com.example.facadeinterceptor.CaptureFacadeCall;
import com.example.invoicing.order.OrderRestClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.RoundingMode;

@ApplicationScoped
@CaptureFacadeCall
public class InvoiceFacade {

    @Inject
    OrderRestClient orderRestClient;

    public InvoiceDto createInvoice(final CreateInvoiceCommand command) {
        final var order = orderRestClient.findOrder(command.orderId());
        final var tax = order.total().multiply(command.taxRate()).setScale(2, RoundingMode.HALF_UP);
        final var total = order.total().add(tax).setScale(2, RoundingMode.HALF_UP);

        return new InvoiceDto("INV-" + order.id(), order.id(), order.total(), tax, total);
    }
}
