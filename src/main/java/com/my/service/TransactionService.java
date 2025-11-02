/*\n * Copyright 2025\n */
package com.my.service;

import com.my.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface TransactionService {

    List<Transaction> getAllByUserId(UUID userId);

    Transaction save(Transaction transaction, BigDecimal budget);

    BigDecimal getTotalIncomeByUserId(UUID userId);

    Map<UUID, BigDecimal> getIncomeForCategoryByUserId(UUID usUuid);

    BigDecimal getTotalExpensesByUserId(UUID userId);

    Map<UUID, BigDecimal> getExpensesForCategoryByUserId(UUID userId);

    void saveAll(List<Transaction> transactions);
}
