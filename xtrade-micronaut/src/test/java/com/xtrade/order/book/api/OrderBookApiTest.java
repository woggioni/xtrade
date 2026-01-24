package com.xtrade.order.book.api;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

@MicronautTest(transactional = false)
public class OrderBookApiTest {

    private static final String INSTRUMENT_ID = "US5949181045";

    @Inject
    @Client("/")
    HttpClient client;

    private String getAccessToken() {
        HttpRequest<?> request = HttpRequest.POST("/login", Map.of(
            "username", "user",
            "password", "password"
        )).contentType(MediaType.APPLICATION_JSON);

        HttpResponse<Map> response = client.toBlocking().exchange(request, Map.class);
        Map<String, ?> body = response.body();
        return (String) body.get("access_token");
    }

    @Test
    public void createOrderBook() {
        String token = getAccessToken();

        HttpRequest<?> request = HttpRequest.PUT("/api/order-book/" + INSTRUMENT_ID, null)
            .bearerAuth(token);

        HttpResponse<?> response = client.toBlocking().exchange(request);
        Assertions.assertEquals(HttpStatus.OK, response.getStatus());
    }

    @Test
    public void closeOrderBook() {
        String token = getAccessToken();

        // First create the order book
        HttpRequest<?> createRequest = HttpRequest.PUT("/api/order-book/" + INSTRUMENT_ID, null)
            .bearerAuth(token);
        client.toBlocking().exchange(createRequest);

        // Then close it
        HttpRequest<?> closeRequest = HttpRequest.POST("/api/order-book/" + INSTRUMENT_ID, "status=Closed")
            .bearerAuth(token)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpResponse<?> response = client.toBlocking().exchange(closeRequest);
        Assertions.assertEquals(HttpStatus.OK, response.getStatus());
    }
}
