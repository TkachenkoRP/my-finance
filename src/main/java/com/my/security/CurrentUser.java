/*\n * Copyright 2025\n */
package com.my.security;

import com.my.model.User;
import lombok.Getter;
import lombok.Setter;

public class CurrentUser {
    @Getter
    @Setter
    private static User instance;

    private CurrentUser() {
    }

    public static boolean isLoggedIn() {
        return instance != null;
    }

    public static void logout() {
        instance = null;
    }
}
