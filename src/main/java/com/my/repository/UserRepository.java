/*\n * Copyright 2025\n */
package com.my.repository;

import com.my.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    List<User> getAll();

    Optional<User> getById(UUID id);

    User save(User user);

    List<User> saveAll(List<User> users);

    boolean isPresentByLogin(String login);

    Optional<User> getByLoginAndPassword(String login, String password);
}
