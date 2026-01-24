package com.xtrade.order.book.api;

import com.xtrade.order.book.api.payload.PriceAndQuantity;
import com.xtrade.order.book.model.Order;
import com.xtrade.order.book.service.InstrumentService;
import com.xtrade.order.book.service.OrderBookService;
import com.xtrade.order.book.service.OrderService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Put;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.inject.Inject;

import java.util.List;

@Controller("/api/order")
@Secured(SecurityRule.IS_AUTHENTICATED)
public class OrderApi {

    private final OrderBookService orderBookService;
    private final OrderService orderService;
    private final InstrumentService instrumentService;

    @Inject
    public OrderApi(OrderBookService orderBookService, OrderService orderService, InstrumentService instrumentService) {
        this.orderBookService = orderBookService;
        this.orderService = orderService;
        this.instrumentService = instrumentService;
    }

    @Get(uri = "/{instrument}", produces = MediaType.APPLICATION_JSON)
    public HttpResponse<List<Order>> fetchOrders(
        @Parameter(example = "CH0031240127")
        @PathVariable(name = "instrument")
        String instrumentId
    ) {
        final var instrument = instrumentService.getInstrument(instrumentId);
        return orderBookService
            .findOrderBook(instrument)
            .map(orderService::fetchOrders)
            .map(HttpResponse::ok)
            .orElseGet(() -> HttpResponse.status(HttpStatus.NOT_FOUND));
    }

    @Put(uri = "/{instrument}", consumes = MediaType.APPLICATION_FORM_URLENCODED)
    public HttpResponse<Order> addOrder(
        @Parameter(example = "CH0031240127")
        @PathVariable(name = "instrument") String instrumentId,
        @Body PriceAndQuantity priceAndQuantity
    ) {
        final var instrument = instrumentService.getInstrument(instrumentId);
        final var order = orderService.createOrder(
            priceAndQuantity.quantity(),
            priceAndQuantity.price(),
            instrument
        );
        return HttpResponse.ok(order);
    }
}
