/*\n * Copyright 2025\n */
package com.my.service.impl;

import com.my.model.User;
import com.my.repository.UserRepository;
import com.my.service.UserService;

import java.util.List;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public List<User> addAll(List<User> users) {
        return userRepository.saveAll(users);
    }

    @Override
    public User registration(String login, String password, String userName) {
        if (!isLoginAvailable(login)) {
            return null;
        }
        return userRepository.save(new User(login, password, userName));
    }

    @Override
    public User login(String login, String password) {
        return getUserByLoginAndPassword(login, password);
    }

    private User getUserByLoginAndPassword(String login, String password) {
        return userRepository.getByLoginAndPassword(login, password).orElse(null);
    }

    private boolean isLoginAvailable(String login) {
        return !userRepository.isPresentByLogin(login);
    }
}
