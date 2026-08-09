package com.example.invoicing;

import com.example.ordermanagement.order.OrderService;
import com.example.facadeinterceptor.CaptureFacadeCall;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
@CaptureFacadeCall
public class InvoiceFacade {

    @Inject
    OrderService orderService;

    public InvoiceDto createInvoice(CreateInvoiceCommand command) {
        var order = orderService.findOrder(command.orderId());
        BigDecimal tax = order.total().multiply(command.taxRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = order.total().add(tax).setScale(2, RoundingMode.HALF_UP);

        return new InvoiceDto("INV-" + order.id(), order.id(), order.total(), tax, total);
    }
}
