package com.xtrade.order.book.service;

import com.xtrade.order.book.model.OrderBook;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class OrderBookServiceTest {

    private static final String INSTRUMENT_ID = "US5949181045";

    @Inject
    InstrumentService instrumentService;

    @Inject
    OrderBookService orderBookService;

    @Test
    public void openOrderBook() {
        final var instrument = instrumentService.getInstrument(INSTRUMENT_ID);
        final var orderBook = orderBookService.openOrderBook(instrument);
        Assertions.assertNotNull(orderBook);
        Assertions.assertEquals(OrderBook.Status.Open, orderBook.getStatus());
    }

    @Test
    public void closeOrderBook() {
        final var instrument = instrumentService.getInstrument(INSTRUMENT_ID);
        // First open, then close
        orderBookService.openOrderBook(instrument);
        orderBookService.closeOrderBook(instrument);
        final var orderBook = orderBookService.findOrderBook(instrument).orElse(null);
        Assertions.assertNotNull(orderBook);
        Assertions.assertEquals(OrderBook.Status.Closed, orderBook.getStatus());
    }
}
