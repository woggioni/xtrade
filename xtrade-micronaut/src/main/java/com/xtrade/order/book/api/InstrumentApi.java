package com.xtrade.order.book.api;

import com.xtrade.order.book.model.Instrument;
import com.xtrade.order.book.service.InstrumentService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import jakarta.inject.Inject;

import java.util.List;

@Controller("/api/instrument")
@Secured(SecurityRule.IS_AUTHENTICATED)
public class InstrumentApi {

    private final InstrumentService instrumentService;

    @Inject
    public InstrumentApi(InstrumentService instrumentService) {
        this.instrumentService = instrumentService;
    }

    @Get(produces = MediaType.APPLICATION_JSON)
    public HttpResponse<List<Instrument>> listInstruments() {
        return HttpResponse.ok(instrumentService.getAllInstruments());
    }
}
