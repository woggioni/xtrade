package com.xtrade.order.book.service;

import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class InstrumentServiceTest {

    @Inject
    InstrumentService instrumentService;

    @Test
    public void fetchInstrument() {
        Assertions.assertNotNull(instrumentService.getInstrument("US5949181045"));
    }
}
