package com.xtrade.order.book;

import com.xtrade.order.book.service.SecurityService;
import io.micronaut.context.annotation.Primary;
import io.micronaut.context.annotation.Requires;
import jakarta.inject.Singleton;

/**
 * Mock security service for tests that provides a default user.
 */
@Singleton
@Primary
@Requires(env = "test")
public class MockSecurityService extends SecurityService {

    private String mockUsername = "user";

    public MockSecurityService() {
        super(null);
    }

    @Override
    public String getCurrentUsername() {
        return mockUsername;
    }

    @Override
    public boolean isAuthenticated() {
        return true;
    }

    public void setMockUsername(String username) {
        this.mockUsername = username;
    }
}
