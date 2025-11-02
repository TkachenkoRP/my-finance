/*\n * Copyright 2025\n */
package com.my.service;

import com.my.model.User;

import java.util.List;

public interface UserService {

    List<User> addAll(List<User> users);

    User registration(String login, String password, String userName);

    User login(String login, String password);
}
