package com.xtrade.order.book.service;

import com.xtrade.order.book.model.User;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;

@Singleton
public class UserService {
    @PersistenceContext
    private EntityManager em;

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(em.find(User.class, username));
    }
}
