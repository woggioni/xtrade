package com.xtrade.order.book.service;

import io.micronaut.context.event.ApplicationEventListener;
import io.micronaut.context.event.StartupEvent;
import io.micronaut.transaction.TransactionOperations;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(onConstructor_ = @Inject)
@Singleton
public class StartupListener implements ApplicationEventListener<StartupEvent> {

    private final InstrumentService is;
    private final TransactionOperations<?> transactionOperations;

    @Override
    public void onApplicationEvent(StartupEvent event) {
        transactionOperations.executeWrite(status -> {
            is.loadValues();
            return null;
        });
    }
}
