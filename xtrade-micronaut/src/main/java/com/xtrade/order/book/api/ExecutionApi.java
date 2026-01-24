package com.xtrade.order.book.api;

import com.xtrade.order.book.api.payload.PriceAndQuantity;
import com.xtrade.order.book.exception.OrderNotFoundException;
import com.xtrade.order.book.model.Execution;
import com.xtrade.order.book.model.Order;
import com.xtrade.order.book.service.ExecutionService;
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
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.inject.Inject;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller("/api/execution")
@Secured(SecurityRule.IS_AUTHENTICATED)
public class ExecutionApi {

    private final InstrumentService instrumentService;
    private final OrderBookService orderBookService;
    private final OrderService orderService;
    private final ExecutionService executionService;

    @Inject
    public ExecutionApi(InstrumentService instrumentService, OrderBookService orderBookService, 
                       OrderService orderService, ExecutionService executionService) {
        this.instrumentService = instrumentService;
        this.orderBookService = orderBookService;
        this.orderService = orderService;
        this.executionService = executionService;
    }

    @Put(uri = "/{order}", consumes = MediaType.APPLICATION_FORM_URLENCODED, produces = MediaType.APPLICATION_JSON)
    public HttpResponse<Execution> addExecution(
        @PathVariable(name = "order") long orderId,
        @Body PriceAndQuantity priceAndQuantity,
        Principal principal
    ) {
        Order order = orderService.fetchOrder(orderId)
            .orElseThrow(() -> {
                    final var user = principal.getName();
                    return new OrderNotFoundException(
                        String.format(
                            "Order with id '%d' not found for user '%s'",
                            orderId,
                            user
                        )
                    );
                }
            );
        final var execution = executionService.addExecution(
            order,
            priceAndQuantity.quantity(),
            priceAndQuantity.price()
        );
        return HttpResponse.ok(execution);
    }

    @Get(uri = "/{order}", produces = MediaType.APPLICATION_JSON)
    public HttpResponse<List<Execution>> listExecutions(
        @PathVariable(name = "order") long orderId
    ) {
        return orderService.fetchOrder(orderId)
            .map(executionService::fetchExecutions)
            .map(HttpResponse::ok)
            .orElseGet(() -> HttpResponse.status(HttpStatus.NOT_FOUND));
    }

    @Get(produces = MediaType.APPLICATION_JSON)
    public HttpResponse<List<Execution>> listExecutions(
        @QueryValue(value = "order")
        @Parameter(example = "1")
        Optional<Long> orderId,
        @Parameter(example = "CH0031240127")
        @QueryValue(value = "instrument")
        Optional<String> instrumentId
    ) {
        return instrumentId
            .map(instrumentService::getInstrument)
            .flatMap(orderBookService::findOrderBook)
            .map(orderService::fetchOrders)
            .map(executionService::fetchExecutions)
            .or(() ->
                orderId.flatMap(orderService::fetchOrder).map(executionService::fetchExecutions)
            ).map(HttpResponse::ok)
            .orElseGet(() -> HttpResponse.status(HttpStatus.NOT_FOUND));
    }
}
