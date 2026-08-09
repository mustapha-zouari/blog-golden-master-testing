package com.example.invoicing.order;

import com.example.order.OrderDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@ApplicationScoped
public class HttpOrderRestClient implements OrderRestClient {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String orderManagementBaseUrl = System.getProperty(
            "order-management.base-url",
            "http://localhost:8080/order-management/api");

    @Override
    public OrderDto findOrder(final String orderId) {
        final var request = HttpRequest.newBuilder(URI.create(orderManagementBaseUrl + "/orders/" + orderId))
                .header("Accept", "application/json")
                .GET()
                .build();

        return send(request, OrderDto.class);
    }

    private <T> T send(final HttpRequest request, final Class<T> responseType) {
        try {
            final var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new IllegalStateException("Order management returned HTTP " + response.statusCode() + ": " + response.body());
            }
            return mapper.readValue(response.body(), responseType);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot call order management REST API", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while calling order management REST API", exception);
        }
    }
}
