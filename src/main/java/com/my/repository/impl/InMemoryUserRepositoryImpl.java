/*\n * Copyright 2025\n */
package com.my.repository.impl;

import com.my.mapper.UserMapper;
import com.my.model.User;
import com.my.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class InMemoryUserRepositoryImpl implements UserRepository {

    private final Map<UUID, User> repository = new ConcurrentHashMap<>();

    @Override
    public List<User> getAll() {
        return new ArrayList<>(repository.values());
    }

    @Override
    public Optional<User> getById(UUID id) {
        return Optional.ofNullable(repository.get(id)).map(UserMapper.INSTANCE::copyUser);
    }

    @Override
    public User save(User user) {
        UUID id = UUID.randomUUID();
        user.setId(id);
        repository.put(id, user);
        return user;
    }

    @Override
    public List<User> saveAll(List<User> users) {
        Map<UUID, User> userMap =
                users.stream().collect(Collectors.toMap(User::getId, Function.identity()));

        repository.putAll(userMap);
        return users;
    }

    @Override
    public boolean isPresentByLogin(String login) {
        return repository.values().stream().anyMatch(u -> u.getLogin().equalsIgnoreCase(login));
    }

    @Override
    public Optional<User> getByLoginAndPassword(String login, String password) {
        for (User u : getAll()) {
            if (u.getLogin().equalsIgnoreCase(login) && u.getPassword().equals(password)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }
}
