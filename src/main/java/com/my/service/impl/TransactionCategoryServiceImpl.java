/*\n * Copyright 2025\n */
package com.my.service.impl;

import com.my.mapper.TransactionCategoryMapper;
import com.my.model.TransactionCategory;
import com.my.repository.TransactionCategoryRepository;
import com.my.security.CurrentUser;
import com.my.service.TransactionCategoryService;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TransactionCategoryServiceImpl implements TransactionCategoryService {

    private final TransactionCategoryRepository repository;

    @Override
    public List<TransactionCategory> getAllByUserId(UUID userId) {
        return repository.getAllByUserId(userId);
    }

    @Override
    public TransactionCategory getById(UUID id) {
        return repository.getById(id).orElse(null);
    }

    @Override
    public TransactionCategory save(TransactionCategory transactionCategory) {
        transactionCategory.setUserId(CurrentUser.getInstance().getId());
        return repository.save(transactionCategory);
    }

    @Override
    public TransactionCategory update(UUID id, TransactionCategory sourceTransactionCategory) {
        TransactionCategory updatedTransactionCategory = getById(id);
        if (updatedTransactionCategory == null) {
            return null;
        }
        TransactionCategoryMapper.INSTANCE.updateTransactionCategory(
                sourceTransactionCategory, updatedTransactionCategory);
        return repository.update(updatedTransactionCategory);
    }

    @Override
    public TransactionCategory setBudget(UUID id, BigDecimal budget) {
        TransactionCategory transactionCategory = getById(id);
        transactionCategory.setBudget(budget);
        return update(id, transactionCategory);
    }

    @Override
    public void saveAll(List<TransactionCategory> transactionCategories) {
        repository.saveAll(transactionCategories);
    }
}
