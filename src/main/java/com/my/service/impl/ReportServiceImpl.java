/*\n * Copyright 2025\n */
package com.my.service.impl;

import com.my.model.TransactionCategory;
import com.my.security.CurrentUser;
import com.my.service.ReportService;
import com.my.service.TransactionCategoryService;
import com.my.service.TransactionService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TransactionService transactionService;
    private final TransactionCategoryService transactionCategoryService;

    @Override
    public Map<String, BigDecimal> getIncomeForCategoryByUserId(UUID userId) {
        Map<UUID, BigDecimal> incomeForCategoryByUserId =
                transactionService.getIncomeForCategoryByUserId(CurrentUser.getInstance().getId());
        return incomeForCategoryByUserId.entrySet().stream()
                .collect(
                        Collectors.toMap(
                                e -> {
                                    TransactionCategory transactionCategory =
                                            transactionCategoryService.getById(e.getKey());
                                    return transactionCategory.getCategoryName();
                                },
                                Map.Entry::getValue));
    }

    @Override
    public Map<String, BigDecimal> getExpensesForCategoryByUserId(UUID userId) {
        Map<UUID, BigDecimal> expensesForCategoryByUserId =
                transactionService.getExpensesForCategoryByUserId(userId);
        return expensesForCategoryByUserId.entrySet().stream()
                .collect(
                        Collectors.toMap(
                                e -> {
                                    TransactionCategory transactionCategory =
                                            transactionCategoryService.getById(e.getKey());
                                    return transactionCategory.getCategoryName();
                                },
                                Map.Entry::getValue));
    }

    @Override
    public Map<String, Map<String, BigDecimal>> getCategoryBudgetReport(UUID userId) {
        Map<UUID, BigDecimal> expenses = transactionService.getExpensesForCategoryByUserId(userId);
        List<TransactionCategory> categories = transactionCategoryService.getAllByUserId(userId);
        return categories.stream()
                .filter(category -> category.getBudget() != null)
                .collect(
                        Collectors.toMap(
                                TransactionCategory::getCategoryName,
                                category -> {
                                    BigDecimal budget = category.getBudget();
                                    BigDecimal spent = expenses.getOrDefault(category.getId(), BigDecimal.ZERO);
                                    BigDecimal remaining = budget.subtract(spent);

                                    return Map.of(
                                            "budget",
                                            budget,
                                            "remaining",
                                            remaining,
                                            "overspent",
                                            remaining.compareTo(BigDecimal.ZERO) < 0 ? remaining.abs() : BigDecimal.ZERO);
                                }));
    }
}
