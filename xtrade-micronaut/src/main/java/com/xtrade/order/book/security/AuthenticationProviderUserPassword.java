package com.xtrade.order.book.security;

import com.xtrade.order.book.model.Role;
import com.xtrade.order.book.model.User;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.HttpRequest;
import io.micronaut.security.authentication.AuthenticationFailureReason;
import io.micronaut.security.authentication.AuthenticationRequest;
import io.micronaut.security.authentication.AuthenticationResponse;
import io.micronaut.security.authentication.provider.HttpRequestAuthenticationProvider;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.stream.Collectors;

@Slf4j
@Singleton
public class AuthenticationProviderUserPassword<B> implements HttpRequestAuthenticationProvider<B> {

    @PersistenceContext
    private final EntityManager em;

    private final PasswordEncoder passwordEncoder;

    public AuthenticationProviderUserPassword(EntityManager em, PasswordEncoder passwordEncoder) {
        this.em = em;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public @NonNull AuthenticationResponse authenticate(
            @Nullable HttpRequest<B> httpRequest,
            @NonNull AuthenticationRequest<String, String> authenticationRequest
    ) {
        String username = authenticationRequest.getIdentity();
        String password = authenticationRequest.getSecret();

        log.debug("Attempting authentication for user: {}", username);

        User user = em.find(User.class, username);

        if (user == null) {
            log.debug("User not found: {}", username);
            return AuthenticationResponse.failure(AuthenticationFailureReason.USER_NOT_FOUND);
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.debug("Invalid password for user: {}", username);
            return AuthenticationResponse.failure(AuthenticationFailureReason.CREDENTIALS_DO_NOT_MATCH);
        }

        var roles = user.getRoles().stream()
                .map(Role::getName)
                .map(role -> "ROLE_" + role)
                .collect(Collectors.toList());

        log.debug("Authentication successful for user: {} with roles: {}", username, roles);

        return AuthenticationResponse.success(username, roles);
    }
}
