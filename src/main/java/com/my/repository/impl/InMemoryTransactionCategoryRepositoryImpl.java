/*\n * Copyright 2025\n */
package com.my.repository.impl;

import com.my.mapper.TransactionCategoryMapper;
import com.my.model.TransactionCategory;
import com.my.repository.TransactionCategoryRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTransactionCategoryRepositoryImpl implements TransactionCategoryRepository {
    private final Map<UUID, TransactionCategory> repository = new ConcurrentHashMap<>();

    @Override
    public List<TransactionCategory> getAllByUserId(UUID userId) {
        return repository.values().stream().filter(tc -> tc.getUserId().equals(userId)).toList();
    }

    @Override
    public Optional<TransactionCategory> getById(UUID id) {
        return Optional.ofNullable(repository.get(id))
                .map(TransactionCategoryMapper.INSTANCE::copyTransactionCategory);
    }

    @Override
    public TransactionCategory save(TransactionCategory transactionCategory) {
        UUID id = UUID.randomUUID();
        transactionCategory.setId(id);
        repository.put(id, transactionCategory);
        return transactionCategory;
    }

    @Override
    public TransactionCategory update(TransactionCategory transactionCategory) {
        repository.put(transactionCategory.getId(), transactionCategory);
        return transactionCategory;
    }

    @Override
    public boolean existsByCategoryNameForUserIdIgnoreCase(UUID userId, String categoryName) {
        return getAllByUserId(userId).stream()
                .anyMatch(tc -> tc.getCategoryName().equalsIgnoreCase(categoryName));
    }

    @Override
    public void saveAll(List<TransactionCategory> transactionCategories) {
        transactionCategories.forEach(tc -> repository.put(tc.getId(), tc));
    }
}
