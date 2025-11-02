/*\n * Copyright 2025\n */
package com.my.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.my.model.TransactionCategory;
import com.my.repository.TransactionCategoryRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransactionCategoryServiceImplTest {

    private TransactionCategoryRepository repository;
    private TransactionCategoryServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(TransactionCategoryRepository.class);
        service = new TransactionCategoryServiceImpl(repository);
    }

    private final UUID userId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final TransactionCategory category = new TransactionCategory();

    @Test
    void getAllByUserId_shouldReturnCategories() {
        List<TransactionCategory> expectedCategories = List.of(new TransactionCategory());
        when(repository.getAllByUserId(userId)).thenReturn(expectedCategories);

        List<TransactionCategory> result = service.getAllByUserId(userId);

        assertThat(result).isEqualTo(expectedCategories);
        verify(repository).getAllByUserId(userId);
    }

    @Test
    void getById_shouldReturnCategoryWhenExists() {
        when(repository.getById(categoryId)).thenReturn(Optional.of(category));

        TransactionCategory result = service.getById(categoryId);

        assertThat(result).isEqualTo(category);
        verify(repository).getById(categoryId);
    }

    @Test
    void getById_shouldReturnNullWhenNotExists() {
        when(repository.getById(categoryId)).thenReturn(Optional.empty());

        TransactionCategory result = service.getById(categoryId);

        assertThat(result).isNull();
        verify(repository).getById(categoryId);
    }

    @Test
    void update_shouldUpdateExistingCategory() {
        TransactionCategory source = new TransactionCategory();
        source.setCategoryName("Updated Name");

        when(repository.getById(categoryId)).thenReturn(Optional.of(category));
        when(repository.update(category)).thenReturn(category);

        TransactionCategory result = service.update(categoryId, source);

        assertThat(result).isEqualTo(category);
        verify(repository).getById(categoryId);
        verify(repository).update(category);
    }

    @Test
    void update_shouldReturnNullWhenCategoryNotFound() {
        TransactionCategory source = new TransactionCategory();
        when(repository.getById(categoryId)).thenReturn(Optional.empty());

        TransactionCategory result = service.update(categoryId, source);

        assertThat(result).isNull();
        verify(repository, never()).update(any());
    }

    @Test
    void setBudget_shouldUpdateBudget() {
        BigDecimal budget = new BigDecimal("1000.00");
        when(repository.getById(categoryId)).thenReturn(Optional.of(category));
        when(repository.update(category)).thenReturn(category);

        TransactionCategory result = service.setBudget(categoryId, budget);

        assertThat(result).isEqualTo(category);
        assertThat(category.getBudget()).isEqualTo(budget);
        verify(repository).update(category);
    }

    @Test
    void saveAll_shouldCallRepositorySaveAll() {
        List<TransactionCategory> categories = List.of(new TransactionCategory());

        service.saveAll(categories);

        verify(repository).saveAll(categories);
    }
}
