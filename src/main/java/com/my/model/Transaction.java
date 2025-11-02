/*\n * Copyright 2025\n */
package com.my.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Transaction {
    private UUID id;
    private UUID transactionCategoryId;
    private BigDecimal amount;
    private boolean isIncome;
    private LocalDateTime timestamp;
    private UUID userId;

    public Transaction(UUID transactionCategoryId, BigDecimal amount, boolean isIncome) {
        this.transactionCategoryId = transactionCategoryId;
        this.amount = amount;
        this.isIncome = isIncome;
    }

    @Override
    public String toString() {
        return "Transaction{"
               + "id="
               + id
               + ", transactionCategoryId="
               + transactionCategoryId
               + ", amount="
               + amount
               + ", isIncome="
               + isIncome
               + ", timestamp="
               + timestamp
               + ", userId="
               + userId
               + '}';
    }
}
