package com.xtrade.order.book.service;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class SecurityService {

    private final io.micronaut.security.utils.SecurityService micronautSecurityService;

    @Inject
    public SecurityService(io.micronaut.security.utils.SecurityService micronautSecurityService) {
        this.micronautSecurityService = micronautSecurityService;
    }

    public String getCurrentUsername() {
        return micronautSecurityService.username().orElse("anonymous");
    }

    public boolean isAuthenticated() {
        return micronautSecurityService.isAuthenticated();
    }
}
