/*\n * Copyright 2025\n */
package com.my.service;

import com.my.exception.FileDataLoadException;
import com.my.model.Transaction;
import com.my.model.TransactionCategory;
import com.my.model.User;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileDataService {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "users.csv";
    private static final String TRANSACTIONS_EXT = "_transactions.csv";
    private static final String CATEGORIES_EXT = "_categories.csv";

    public void saveUserData(
            User user, List<Transaction> transactions, List<TransactionCategory> categories) {
        saveTransactions(user.getId(), transactions);
        saveCategories(user.getId(), categories);
    }

    public List<User> loadAllUsers() {
        File file = new File(DATA_DIR, USERS_FILE);
        List<User> users = new ArrayList<>();

        if (!file.exists()) {
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                parseUserFromLine(line, users);
            }
        } catch (IOException e) {
            throw new FileDataLoadException("Ошибка загрузки пользователей");
        }

        return users;
    }

    private void parseUserFromLine(String line, List<User> users) {
        String[] fields = line.split(";", -1);
        if (fields.length >= 4) {
            try {
                User user = new User();
                user.setId(UUID.fromString(fields[0]));
                user.setLogin(fields[1]);
                user.setPassword(fields[2]);
                user.setName(fields[3]);
                users.add(user);
            } catch (Exception e) {
                System.err.println("Ошибка парсинга пользователя: " + line);
            }
        }
    }

    public List<Transaction> loadUserTransactions(UUID userId) {
        File file = new File(DATA_DIR, userId + TRANSACTIONS_EXT);
        List<Transaction> transactions = new ArrayList<>();

        if (!file.exists()) {
            return transactions;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(";", -1);
                if (fields.length >= 6) {
                    Transaction transaction = new Transaction();
                    transaction.setId(UUID.fromString(fields[0]));
                    transaction.setTransactionCategoryId(UUID.fromString(fields[1]));
                    transaction.setAmount(parseDecimal(fields[2]));
                    transaction.setIncome(Boolean.parseBoolean(fields[3]));
                    transaction.setTimestamp(LocalDateTime.parse(fields[4]));
                    transaction.setUserId(UUID.fromString(fields[5]));
                    transactions.add(transaction);
                }
            }
        } catch (IOException e) {
            throw new FileDataLoadException("Ошибка загрузки транзакций");
        }
        return transactions;
    }

    public List<TransactionCategory> loadUserCategories(UUID userId) {
        File file = new File(DATA_DIR, userId + CATEGORIES_EXT);
        List<TransactionCategory> categories = new ArrayList<>();

        if (!file.exists()) {
            return categories;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(";", -1);
                if (fields.length >= 3) {
                    TransactionCategory category = new TransactionCategory();
                    category.setId(UUID.fromString(fields[0]));
                    category.setCategoryName(fields[1]);
                    category.setUserId(UUID.fromString(fields[2]));

                    if (fields.length >= 4 && !fields[3].isEmpty()) {
                        try {
                            category.setBudget(parseDecimal(fields[3]));
                        } catch (NumberFormatException e) {
                            System.err.println("Ошибка парсинга бюджета для категории: " + fields[1]);
                            category.setBudget(null);
                        }
                    } else {
                        category.setBudget(null);
                    }

                    categories.add(category);
                }
            }
        } catch (IOException e) {
            throw new FileDataLoadException("Ошибка загрузки категорий для пользователя: " + userId);
        }

        return categories;
    }

    public void createDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public void saveUser(User user) {
        File file = new File(DATA_DIR, USERS_FILE);
        boolean fileExists = file.exists();

        try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
            if (!fileExists) {
                writer.println("id;login;password;name");
            }
            writer.printf(
                    "%s;%s;%s;%s%n", user.getId(), user.getLogin(), user.getPassword(), user.getName());
        } catch (IOException e) {
            throw new FileDataLoadException("Ошибка сохранения пользователя");
        }
    }

    private void saveTransactions(UUID userId, List<Transaction> transactions) {
        File file = new File(DATA_DIR, userId + TRANSACTIONS_EXT);

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("id;transactionCategoryId;amount;isIncome;timestamp;userId");

            for (Transaction transaction : transactions) {
                writer.printf(
                        "%s;%s;%s;%s;%s;%s%n",
                        transaction.getId(),
                        transaction.getTransactionCategoryId(),
                        transaction.getAmount(),
                        transaction.isIncome(),
                        transaction.getTimestamp(),
                        transaction.getUserId());
            }
        } catch (IOException e) {
            throw new FileDataLoadException("Ошибка сохранения транзакций");
        }
    }

    private void saveCategories(UUID userId, List<TransactionCategory> categories) {
        File file = new File(DATA_DIR, userId + CATEGORIES_EXT);

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("id;categoryName;userId;budget");

            for (TransactionCategory category : categories) {
                writer.printf(
                        "%s;%s;%s;%s%n",
                        category.getId(),
                        category.getCategoryName(),
                        category.getUserId(),
                        category.getBudget() != null ? category.getBudget().toString() : "");
            }
        } catch (IOException e) {
            throw new FileDataLoadException("Ошибка сохранения категорий");
        }
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.isEmpty()) {
            return BigDecimal.ZERO;
        }
        String normalized = value.replace(',', '.').replace(" ", "");
        return new BigDecimal(normalized);
    }
}
