package com.xtrade.order.book.api;

import com.xtrade.order.book.api.payload.OrderBookStatus;
import com.xtrade.order.book.service.InstrumentService;
import com.xtrade.order.book.service.OrderBookService;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Put;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.inject.Inject;

@Controller("/api/order-book")
@Secured(SecurityRule.IS_AUTHENTICATED)
public class OrderBookApi {

    private final OrderBookService orderBookService;
    private final InstrumentService instrumentService;

    @Inject
    public OrderBookApi(OrderBookService orderBookService, InstrumentService instrumentService) {
        this.orderBookService = orderBookService;
        this.instrumentService = instrumentService;
    }

    @Put(uri = "/{instrument}")
    public void createOrderBook(
        @Parameter(example = "CH0031240127")
        @PathVariable(name = "instrument")
        String id
    ) {
        orderBookService.createOrderBook(instrumentService.getInstrument(id));
    }

    @Post(uri = "/{instrument}", consumes = MediaType.APPLICATION_FORM_URLENCODED)
    public void updateOrderBook(
        @Parameter(example = "CH0031240127")
        @PathVariable(name = "instrument")
        String id,
        @Body OrderBookStatus status
    ) {
        final var instrument_obj = instrumentService.getInstrument(id);
        switch (status.status()) {
            case Open -> orderBookService.openOrderBook(instrument_obj);
            case Closed -> orderBookService.closeOrderBook(instrument_obj);
        }
    }
}
