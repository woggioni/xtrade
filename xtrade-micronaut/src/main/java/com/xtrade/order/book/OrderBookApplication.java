package com.xtrade.order.book;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.runtime.Micronaut;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.persistence.Entity;

@OpenAPIDefinition(
    info = @Info(
        title = "XTrade Order Book API",
        version = "1.0",
        description = "Order Book Management API"
    )
)
@Introspected(packages = "com.xtrade.order.book.model", includedAnnotations = Entity.class)
public class OrderBookApplication {
    public static void main(String[] args) {
        Micronaut.run(OrderBookApplication.class, args);
    }
}
