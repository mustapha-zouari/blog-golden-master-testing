package com.example.invoicing.order;

import com.example.order.OrderDto;

public interface OrderRestClient {

    OrderDto findOrder(final String orderId);
}
