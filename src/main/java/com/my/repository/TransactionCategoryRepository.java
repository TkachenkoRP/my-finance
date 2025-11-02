/*\n * Copyright 2025\n */
package com.my.repository;

import com.my.model.TransactionCategory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionCategoryRepository {
    List<TransactionCategory> getAllByUserId(UUID userId);

    Optional<TransactionCategory> getById(UUID id);

    TransactionCategory save(TransactionCategory transactionCategory);

    TransactionCategory update(TransactionCategory transactionCategory);

    boolean existsByCategoryNameForUserIdIgnoreCase(UUID userId, String categoryName);

    void saveAll(List<TransactionCategory> transactionCategories);
}
