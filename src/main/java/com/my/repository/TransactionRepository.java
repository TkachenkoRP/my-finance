/*\n * Copyright 2025\n */
package com.my.repository;

import com.my.model.Transaction;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository {
    List<Transaction> getAllByUserId(UUID userId);

    Transaction save(Transaction transaction);

    void saveAll(List<Transaction> transactions);
}
