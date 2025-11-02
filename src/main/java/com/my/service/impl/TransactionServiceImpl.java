/*\n * Copyright 2025\n */
package com.my.service.impl;

import com.my.model.Transaction;
import com.my.repository.TransactionRepository;
import com.my.security.CurrentUser;
import com.my.service.NotificationService;
import com.my.service.TransactionService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    @Override
    public List<Transaction> getAllByUserId(UUID userId) {
        return transactionRepository.getAllByUserId(userId);
    }

    @Override
    public Transaction save(Transaction transaction, BigDecimal budget) {
        transaction.setUserId(CurrentUser.getInstance().getId());
        Transaction saved = transactionRepository.save(transaction);
        checkBudgetExceeded(saved.getTransactionCategoryId(), budget);
        checkIncomeExceeded();
        return saved;
    }

    private void checkIncomeExceeded() {
        BigDecimal totalIncome = getTotalIncomeByUserId(CurrentUser.getInstance().getId());
        BigDecimal totalExpenses = getTotalExpensesByUserId(CurrentUser.getInstance().getId());

        if (totalIncome == null) {
            totalIncome = BigDecimal.ZERO;
        }
        if (totalExpenses == null) {
            totalExpenses = BigDecimal.ZERO;
        }

        BigDecimal difference = totalExpenses.subtract(totalIncome);
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            notificationService.sendNotification("Расходы превысили доходы на " + difference);
        }
    }

    private void checkBudgetExceeded(UUID transactionCategoryId, BigDecimal budget) {
        if (budget == null) {
            return;
        }
        BigDecimal totalExpensesForCategory =
                transactionRepository.getAllByUserId(CurrentUser.getInstance().getId()).stream()
                        .filter(
                                t -> !t.isIncome() && t.getTransactionCategoryId().equals(transactionCategoryId))
                        .map(Transaction::getAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        checkBudgetThresholds(totalExpensesForCategory, budget);

        if (totalExpensesForCategory.compareTo(budget) > 0) {
            notificationService.sendNotification(
                    "Перерасход бюджета на " + totalExpensesForCategory.subtract(budget));
        }
    }

    private void checkBudgetThresholds(BigDecimal spent, BigDecimal budget) {
        BigDecimal percentage =
                spent.divide(budget, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
        if (spent.compareTo(budget) > 0) {
            BigDecimal overspent = spent.subtract(budget);
            String message = String.format("Перерасход бюджета на %.2f", overspent);
            notificationService.sendNotification(message);
        } else if (percentage.compareTo(new BigDecimal("90")) >= 0) {
            BigDecimal remaining = budget.subtract(spent);
            String message =
                    String.format(
                            "Критическое приближение к лимиту. " + "Использовано: %.1f%%, осталось: %.2f",
                            percentage, remaining);
            notificationService.sendNotification(message);
        } else if (percentage.compareTo(new BigDecimal("50")) >= 0
                   && percentage.compareTo(new BigDecimal("80")) < 0) {
            String message = "Использовано 50%% бюджета";
            notificationService.sendNotification(message);
        }
    }

    @Override
    public BigDecimal getTotalIncomeByUserId(UUID userId) {
        return transactionRepository.getAllByUserId(userId).stream()
                .filter(Transaction::isIncome)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<UUID, BigDecimal> getIncomeForCategoryByUserId(UUID userId) {
        return transactionRepository.getAllByUserId(userId).stream()
                .filter(Transaction::isIncome)
                .collect(
                        Collectors.groupingBy(
                                Transaction::getTransactionCategoryId,
                                Collectors.mapping(
                                        Transaction::getAmount,
                                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    @Override
    public BigDecimal getTotalExpensesByUserId(UUID userId) {
        return transactionRepository.getAllByUserId(userId).stream()
                .filter(t -> !t.isIncome())
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<UUID, BigDecimal> getExpensesForCategoryByUserId(UUID userId) {
        return transactionRepository.getAllByUserId(userId).stream()
                .filter(t -> !t.isIncome())
                .collect(
                        Collectors.groupingBy(
                                Transaction::getTransactionCategoryId,
                                Collectors.mapping(
                                        Transaction::getAmount,
                                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    @Override
    public void saveAll(List<Transaction> transactions) {
        transactionRepository.saveAll(transactions);
    }
}
