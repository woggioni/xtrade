package com.xtrade.order.book.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Serdeable
@Introspected
public class Execution {
    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    private long id;

    @ManyToOne(optional = false)
    private Order order;

    @Column(nullable = false)
    private long filledQuantity;

    @Column(nullable = false)
    private BigDecimal price;
}
