package com.xtrade.order.book.service;

import com.xtrade.order.book.exception.InstrumentNotFoundException;
import com.xtrade.order.book.model.Instrument;
import io.micronaut.cache.annotation.Cacheable;
import io.micronaut.context.event.StartupEvent;
import io.micronaut.runtime.event.annotation.EventListener;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.transaction.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Optional;

@Singleton
public class InstrumentService {
    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void createInstruments(Iterable<String> ids) {
        for (final var id : ids) {
            final var instrument = new Instrument();
            instrument.setId(id);
            em.persist(instrument);
        }
    }

    @Transactional
    public Instrument getInstrument(String id) {
        return Optional.ofNullable(em.find(Instrument.class, id))
            .orElseThrow(
                () -> new InstrumentNotFoundException(
                    String.format(
                        "Instrument '%s' not found",
                        id
                    )
                ));
    }

    @Cacheable("all-instruments")
    @Transactional
    public List<Instrument> getAllInstruments() {
        final var cb = em.getCriteriaBuilder();
        final var query = cb.createQuery(Instrument.class);
        final var entity = query.from(Instrument.class);
        return em.createQuery(query.select(entity)).getResultList();
    }

    @Transactional
    public void loadValues() {
        final var cb = em.getCriteriaBuilder();
        if(countInstruments(em, cb) == 0) {
            final var query = cb.createQuery(Long.class);
            final var entity = query.from(Instrument.class);
            query.select(cb.count(entity.as(Long.class)));
            String resourceURL = "db/instruments.txt";
            try (BufferedReader br = Optional.ofNullable(
                    getClass().getClassLoader().getResourceAsStream(resourceURL)
                )
                .map(InputStreamReader::new)
                .map(BufferedReader::new)
                .orElseThrow()) {
                br.lines().map(line -> {
                    Instrument instrument = new Instrument();
                    instrument.setId(line);
                    return instrument;
                }).forEach(em::persist);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load instruments", e);
            }
        }
    }

    private long countInstruments(EntityManager em, CriteriaBuilder cb) {
        final var query = cb.createQuery(Long.class);
        final var entity = query.from(Instrument.class);
        query.select(cb.count(entity.as(String.class)));
        return em.createQuery(query).getSingleResult();
    }
}
