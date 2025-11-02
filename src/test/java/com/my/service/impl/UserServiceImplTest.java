/*\n * Copyright 2025\n */
package com.my.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.my.model.User;
import com.my.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class UserServiceImplTest {

    private UserRepository userRepository;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository);
    }

    @Test
    void registrationSucceedsWhenLoginAvailable() {
        when(userRepository.isPresentByLogin("newlogin")).thenReturn(false);
        User saved = new User("newlogin", "pass", "Name");
        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = userService.registration("newlogin", "pass", "Name");

        assertThat(result).isNotNull();
        assertThat(result.getLogin()).isEqualTo("newlogin");
        assertThat(result.getName()).isEqualTo("Name");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getLogin()).isEqualTo("newlogin");
    }

    @Test
    void registrationFailsWhenLoginTaken() {
        when(userRepository.isPresentByLogin("exists")).thenReturn(true);

        User result = userService.registration("exists", "pass", "Name");

        assertThat(result).isNull();
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginReturnsUserWhenCredentialsMatch() {
        User u = new User("login1", "pwd", "User1");
        when(userRepository.getByLoginAndPassword("login1", "pwd")).thenReturn(Optional.of(u));

        User result = userService.login("login1", "pwd");

        assertThat(result).isNotNull();
        assertThat(result.getLogin()).isEqualTo("login1");
    }

    @Test
    void loginReturnsNullWhenCredentialsDoNotMatch() {
        when(userRepository.getByLoginAndPassword("l", "p")).thenReturn(Optional.empty());

        User result = userService.login("l", "p");

        assertThat(result).isNull();
    }

    @Test
    void addAllDelegatesToRepositoryAndReturnsList() {
        List<User> input = List.of(new User("a", "p", "A"), new User("b", "p2", "B"));
        when(userRepository.saveAll(input)).thenReturn(input);

        List<User> result = userService.addAll(input);

        assertThat(result).isSameAs(input);
        verify(userRepository).saveAll(input);
    }
}
