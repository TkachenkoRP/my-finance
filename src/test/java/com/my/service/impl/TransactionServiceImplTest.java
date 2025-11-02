/*\n * Copyright 2025\n */
package com.my.service.impl;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.my.model.Transaction;
import com.my.model.User;
import com.my.repository.TransactionRepository;
import com.my.security.CurrentUser;
import com.my.service.NotificationService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {
    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private final UUID userId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = new User("login", "pass", "name");
        currentUser.setId(userId);
        CurrentUser.setInstance(currentUser);
    }

    @Test
    void getAllByUserId_shouldReturnTransactions() {
        List<Transaction> expectedTransactions =
                Arrays.asList(
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(100), false),
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(200), true));
        when(transactionRepository.getAllByUserId(userId)).thenReturn(expectedTransactions);

        List<Transaction> result = transactionService.getAllByUserId(userId);

        assertThat(result).isEqualTo(expectedTransactions);
        verify(transactionRepository).getAllByUserId(userId);
    }

    @Test
    void save_shouldSetUserIdSaveTransactionAndCheckBudgets() {
        BigDecimal budget = BigDecimal.valueOf(1000);
        Transaction transactionToSave = createTransaction(categoryId, BigDecimal.valueOf(100), false);

        when(transactionRepository.save(transactionToSave)).thenReturn(transactionToSave);
        when(transactionRepository.getAllByUserId(userId)).thenReturn(Collections.emptyList());

        Transaction result = transactionService.save(transactionToSave, budget);

        assertThat(result).isEqualTo(transactionToSave);
        assertThat(transactionToSave.getUserId()).isEqualTo(userId);
        verify(transactionRepository).save(transactionToSave);
    }

    @Test
    void getTotalIncomeByUserId_shouldReturnCorrectSum() {
        List<Transaction> transactions =
                Arrays.asList(
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(1000), true),
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(500), true),
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(200), false));
        when(transactionRepository.getAllByUserId(userId)).thenReturn(transactions);

        BigDecimal result = transactionService.getTotalIncomeByUserId(userId);

        assertThat(result).isEqualByComparingTo("1500");
        verify(transactionRepository).getAllByUserId(userId);
    }

    @Test
    void getTotalExpensesByUserId_shouldReturnCorrectSum() {
        List<Transaction> transactions =
                Arrays.asList(
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(300), false),
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(150), false),
                        createTransaction(UUID.randomUUID(), BigDecimal.valueOf(200), true));
        when(transactionRepository.getAllByUserId(userId)).thenReturn(transactions);

        BigDecimal result = transactionService.getTotalExpensesByUserId(userId);

        assertThat(result).isEqualByComparingTo("450");
        verify(transactionRepository).getAllByUserId(userId);
    }

    @Test
    void getIncomeForCategoryByUserId_shouldReturnGroupedIncomes() {
        UUID category1 = UUID.randomUUID();
        UUID category2 = UUID.randomUUID();

        List<Transaction> transactions =
                Arrays.asList(
                        createTransaction(category1, BigDecimal.valueOf(1000), true),
                        createTransaction(category1, BigDecimal.valueOf(500), true),
                        createTransaction(category2, BigDecimal.valueOf(300), true),
                        createTransaction(category1, BigDecimal.valueOf(200), false) // Should be excluded
                );
        when(transactionRepository.getAllByUserId(userId)).thenReturn(transactions);

        Map<UUID, BigDecimal> result = transactionService.getIncomeForCategoryByUserId(userId);

        assertThat(result).hasSize(2);
        assertThat(result.get(category1)).isEqualByComparingTo("1500");
        assertThat(result.get(category2)).isEqualByComparingTo("300");
    }

    @Test
    void getExpensesForCategoryByUserId_shouldReturnGroupedExpenses() {
        UUID category1 = UUID.randomUUID();
        UUID category2 = UUID.randomUUID();

        List<Transaction> transactions =
                Arrays.asList(
                        createTransaction(category1, BigDecimal.valueOf(400), false),
                        createTransaction(category1, BigDecimal.valueOf(100), false),
                        createTransaction(category2, BigDecimal.valueOf(250), false),
                        createTransaction(category1, BigDecimal.valueOf(200), true) // Should be excluded
                );
        when(transactionRepository.getAllByUserId(userId)).thenReturn(transactions);

        Map<UUID, BigDecimal> result = transactionService.getExpensesForCategoryByUserId(userId);

        assertThat(result).hasSize(2);
        assertThat(result.get(category1)).isEqualByComparingTo("500");
        assertThat(result.get(category2)).isEqualByComparingTo("250");
    }

    @Test
    void saveAll_shouldCallRepositorySaveAll() {
        List<Transaction> transactions =
                Arrays.asList(
                        createTransaction(categoryId, BigDecimal.valueOf(100), false),
                        createTransaction(categoryId, BigDecimal.valueOf(200), true));

        transactionService.saveAll(transactions);

        verify(transactionRepository).saveAll(transactions);
    }

    @Test
    void checkBudgetExceeded_shouldNotSendNotificationWhenBudgetIsNull() {
        Transaction transaction = createTransaction(categoryId, BigDecimal.valueOf(100), false);

        when(transactionRepository.save(transaction)).thenReturn(transaction);
        when(transactionRepository.getAllByUserId(userId)).thenReturn(Collections.emptyList());

        transactionService.save(transaction, null);

        verify(notificationService, never()).sendNotification(contains("бюджет"));
    }

    private Transaction createTransaction(UUID categoryId, BigDecimal amount, boolean isIncome) {
        Transaction transaction = new Transaction();
        transaction.setTransactionCategoryId(categoryId);
        transaction.setAmount(amount);
        transaction.setIncome(isIncome);
        return transaction;
    }
}
