/*\n * Copyright 2025\n */
package com.my.repository.impl;

import com.my.model.Transaction;
import com.my.repository.TransactionRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTransactionRepositoryImpl implements TransactionRepository {

    Map<UUID, Transaction> repository = new ConcurrentHashMap<>();

    @Override
    public List<Transaction> getAllByUserId(UUID userId) {
        return repository.values().stream().filter(t -> t.getUserId().equals(userId)).toList();
    }

    @Override
    public Transaction save(Transaction transaction) {
        UUID id = UUID.randomUUID();
        transaction.setId(id);
        transaction.setTimestamp(LocalDateTime.now());
        repository.put(id, transaction);
        return transaction;
    }

    @Override
    public void saveAll(List<Transaction> transactions) {
        transactions.forEach(t -> repository.put(t.getId(), t));
    }
}
