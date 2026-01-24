package com.xtrade.order.book.api;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

@MicronautTest
public class LoginApiTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    public void loginTest() {
        // Micronaut's built-in login endpoint accepts JSON
        HttpRequest<?> request = HttpRequest.POST("/login", Map.of(
            "username", "user",
            "password", "password"
        )).contentType(MediaType.APPLICATION_JSON);

        HttpResponse<?> response = client.toBlocking().exchange(request);
        Assertions.assertEquals(HttpStatus.OK, response.getStatus());
    }

    @Test
    public void loginWithInvalidCredentials() {
        HttpRequest<?> request = HttpRequest.POST("/login", Map.of(
            "username", "user",
            "password", "wrongpassword"
        )).contentType(MediaType.APPLICATION_JSON);

        Assertions.assertThrows(HttpClientResponseException.class, () -> {
            client.toBlocking().exchange(request);
        });
    }
}
