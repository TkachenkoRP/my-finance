/*\n * Copyright 2025\n */
package com.my.model;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class TransactionCategory {
    private UUID id;
    private String categoryName;
    private UUID userId;
    private BigDecimal budget;

    public TransactionCategory(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return "TransactionCategory{" +
               "userId=" + userId +
               ", categoryName='" + categoryName + '\'' +
               ", id=" + id +
               '}';
    }
}
