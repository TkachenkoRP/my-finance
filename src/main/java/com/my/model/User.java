/*\n * Copyright 2025\n */
package com.my.model;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class User {
    public User(String login, String password, String name) {
        this.login = login;
        this.password = password;
        this.name = name;
    }

    private UUID id;
    private String login;
    private String password;
    private String name;

    @Override
    public String toString() {
        return "User{" + "id=" + id + ", login='" + login + '\'' + ", name='" + name + '\'' + '}';
    }
}
