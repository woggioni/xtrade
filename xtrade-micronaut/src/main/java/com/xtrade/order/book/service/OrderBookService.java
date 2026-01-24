package com.xtrade.order.book.service;

import com.xtrade.order.book.exception.OrderBookNotFoundException;
import com.xtrade.order.book.model.Instrument;
import com.xtrade.order.book.model.OrderBook;
import com.xtrade.order.book.model.User;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.Optional;

@Singleton
public class OrderBookService {

    @PersistenceContext
    private EntityManager em;
    
    private final SecurityService securityService;

    @Inject
    public OrderBookService(SecurityService securityService) {
        this.securityService = securityService;
    }

    @Transactional
    public OrderBook createOrderBook(Instrument instrument) {
        final var orderBook = new OrderBook();
        final var username = securityService.getCurrentUsername();
        final var user = em.find(User.class, username);
        orderBook.setUser(user);
        orderBook.setInstrument(instrument);
        orderBook.setStatus(OrderBook.Status.Open);
        em.persist(orderBook);
        return orderBook;
    }

    @Transactional
    public Optional<OrderBook> findOrderBook(Instrument instrument) {
        final var username = securityService.getCurrentUsername();
        final var user = em.find(User.class, username);
        final var cb = em.getCriteriaBuilder();
        final var query = cb.createQuery(OrderBook.class);
        final var orderBookEntity = query.from(OrderBook.class);
        final var predicate = cb.and(
            cb.equal(orderBookEntity.get("user"), user),
            cb.equal(orderBookEntity.get("instrument"), instrument)
        );
        query.select(orderBookEntity).where(predicate);
        final var result = em.createQuery(query)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
        return result;
    }

    @Transactional
    public OrderBook openOrderBook(Instrument instrument) {
        final var orderBook = findOrderBook(instrument)
            .orElseGet(() -> createOrderBook(instrument));
        orderBook.setStatus(OrderBook.Status.Open);
        em.persist(orderBook);
        return orderBook;
    }

    @Transactional
    public void closeOrderBook(Instrument instrument) {
        final var user = securityService.getCurrentUsername();
        final var orderBook = findOrderBook(instrument)
            .orElseThrow(() -> new OrderBookNotFoundException(
                String.format(
                    "Order book for instrument '%s' not found for user '%s'",
                    instrument.getId(), user
                )
            )
        );
        orderBook.setStatus(OrderBook.Status.Closed);
        em.persist(orderBook);
    }
}
