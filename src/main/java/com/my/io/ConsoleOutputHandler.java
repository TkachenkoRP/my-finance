/*\n * Copyright 2025\n */
package com.my.io;

import com.my.model.TransactionCategory;
import com.my.model.User;
import com.my.security.CurrentUser;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;

public class ConsoleOutputHandler {
    private ConsoleOutputHandler() {
    }

    public static void displayMsg(String msg) {
        System.out.println(msg);
    }

    public static void displayMenu() {
        User currentUser = CurrentUser.getInstance();
        StringBuilder menu = new StringBuilder("Доступные команды:\n");
        if (currentUser == null) {
            menu.append(
                    """
                            1 - регистрация пользователя;
                            2 - авторизация пользователя;
                            0 - завершить работу.
                            """);
        } else {
            menu.append(currentUser.getName())
                    .append("\n")
                    .append(
                            """
                                    3 - отобразить все категории.
                                    4 - добавить категорию.
                                    5 - редактировать категорию.
                                    6 - установить бюджет для категории.
                                    7 - добавить доход.
                                    8 - добавить расход.
                                    9 - отобразить финансовый отчет.
                                    0 - выход.
                                    """);
        }
        displayMsg(menu.toString());
    }

    public static void displayTransactionCategoryList(
            List<TransactionCategory> transactionCategories) {
        transactionCategories.forEach(
                t ->
                        System.out.println(
                                MessageFormat.format(
                                        "{0} - {1}{2}",
                                        t.getId(),
                                        t.getCategoryName(),
                                        t.getBudget() != null ? " - Бюджет: " + t.getBudget() : "")));
    }

    public static void displayFinancialReport(
            BigDecimal totalIncome,
            Map<String, BigDecimal> incomeForCategory,
            BigDecimal totalExpenses,
            Map<String, BigDecimal> expensesForCategory,
            Map<String, Map<String, BigDecimal>> categoryBudgetReport) {
        StringBuilder msg = new StringBuilder();

        msg.append("Общий доход: ")
                .append(totalIncome)
                .append(System.lineSeparator())
                .append("Доходы по категориям: ")
                .append(System.lineSeparator());
        incomeForCategory.forEach(
                (categoryName, amount) ->
                        msg.append("\t• ")
                                .append(categoryName)
                                .append(": ")
                                .append(amount)
                                .append(System.lineSeparator()));

        msg.append("Общие расходы: ")
                .append(totalExpenses)
                .append(System.lineSeparator())
                .append("Расходы по категориям: ")
                .append(System.lineSeparator());
        expensesForCategory.forEach(
                (categoryId, amount) ->
                        msg.append("\t• ")
                                .append(categoryId)
                                .append(": ")
                                .append(amount)
                                .append(System.lineSeparator()));

        msg.append("Бюджет по категориям: ").append(System.lineSeparator());
        categoryBudgetReport.forEach(
                (categoryName, budgetData) -> {
                    msg.append("\t• ").append(categoryName).append(": ");
                    BigDecimal overspent = budgetData.get("overspent");

                    if (overspent.compareTo(BigDecimal.ZERO) > 0) {
                        msg.append("перерасход на ").append(overspent).append(System.lineSeparator());
                    } else {
                        msg.append(budgetData.get("budget"))
                                .append(", Оставшийся бюджет: ")
                                .append(budgetData.get("remaining"))
                                .append(System.lineSeparator());
                    }
                });

        BigDecimal balance = totalIncome.subtract(totalExpenses);
        msg.append(System.lineSeparator())
                .append("Итоговый баланс: ")
                .append(balance)
                .append(System.lineSeparator());

        System.out.println(msg);
    }
}
