package com.xtrade.order.book.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(indexes = {
    @Index(columnList = "\"user\", instrument_id", unique = true)
})
@Entity
@Serdeable
@Introspected
public class OrderBook {

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    private long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Instrument instrument;

    @Column(nullable = false)
    private Status status;

    public enum Status {
        Open, Closed
    }
}
