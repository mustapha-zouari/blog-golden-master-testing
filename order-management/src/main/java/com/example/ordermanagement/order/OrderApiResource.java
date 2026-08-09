package com.example.ordermanagement.order;

import com.example.order.OrderDto;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderApiResource {

    @Inject
    OrderService orderService;

    @GET
    @Path("/{orderId}")
    public OrderDto findOrder(@PathParam("orderId") final String orderId) {
        return orderService.findOrder(orderId);
    }
}
