package com.xtrade.order.book.api.payload;

import com.xtrade.order.book.model.OrderBook;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record OrderBookStatus(OrderBook.Status status) {}
