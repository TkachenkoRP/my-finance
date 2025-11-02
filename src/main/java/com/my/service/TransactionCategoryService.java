/*\n * Copyright 2025\n */
package com.my.service;

import com.my.model.TransactionCategory;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface TransactionCategoryService {

    List<TransactionCategory> getAllByUserId(UUID userId);

    TransactionCategory getById(UUID id);

    TransactionCategory save(TransactionCategory transactionCategory);

    TransactionCategory update(UUID id, TransactionCategory sourceTransactionCategory);

    TransactionCategory setBudget(UUID id, BigDecimal budget);

    void saveAll(List<TransactionCategory> transactionCategories);
}
