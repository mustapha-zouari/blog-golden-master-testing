package com.example.ordermanagement.order;

import com.example.order.OrderLineDto;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.math.BigDecimal;
import java.util.List;

@Path("/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderApiResource {

    @Inject
    OrderService orderService;

    @GET
    @Path("/{orderId}")
    public BrokenOrderResponse findOrder(@PathParam("orderId") final String orderId) {
        final var order = orderService.findOrder(orderId);
        return new BrokenOrderResponse(order.id(), order.customerName(), order.lines(), order.total());
    }

    public record BrokenOrderResponse(String id, String customerName, List<OrderLineDto> lines, BigDecimal amount) {
    }
}
