package com.my.app;

import com.my.io.ConsoleInputHandler;
import com.my.io.ConsoleOutputHandler;
import com.my.model.Transaction;
import com.my.model.TransactionCategory;
import com.my.model.User;
import com.my.security.CurrentUser;
import com.my.service.FileDataService;
import com.my.service.ReportService;
import com.my.service.TransactionCategoryService;
import com.my.service.TransactionService;
import com.my.service.UserService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ConsoleApp {

    private final UserService userService;
    private final TransactionCategoryService transactionCategoryService;
    private final TransactionService transactionService;
    private final ReportService reportService;
    private final FileDataService fileDataService;

    private static final Set<Integer> AUTHENTICATED_CHOICES = Set.of(1, 2);
    private static final Set<Integer> UNAUTHENTICATED_CHOICES = Set.of(3, 4, 5, 6, 7, 8, 9);

    public void start() {
        fileDataService.createDataDirectory();
        List<User> users = fileDataService.loadAllUsers();
        userService.addAll(users);
        //        init();
        boolean working = true;
        while (working) {
            ConsoleOutputHandler.displayMenu();
            int choice = ConsoleInputHandler.getUserIntegerInput("Ваш выбор: ");
            working = handleUserChoice(choice);
        }
    }

    private void init() {
        User registration = userService.registration("qwe", "qwe", "qwerty");
        fileDataService.saveUser(registration);
        CurrentUser.setInstance(registration);
        TransactionCategory one = transactionCategoryService.save(new TransactionCategory("one"));
        TransactionCategory two = transactionCategoryService.save(new TransactionCategory("two"));
        TransactionCategory three = transactionCategoryService.save(new TransactionCategory("three"));
        transactionCategoryService.setBudget(two.getId(), BigDecimal.valueOf(500));
        transactionCategoryService.setBudget(three.getId(), BigDecimal.valueOf(1500));
        transactionService.save(new Transaction(one.getId(), BigDecimal.valueOf(100.1), true), null);
        transactionService.save(new Transaction(one.getId(), BigDecimal.valueOf(155.1), true), null);
        transactionService.save(new Transaction(one.getId(), BigDecimal.valueOf(666.1), false), null);
        transactionService.save(new Transaction(two.getId(), BigDecimal.valueOf(999.99), true), null);
        transactionService.save(new Transaction(two.getId(), BigDecimal.valueOf(111.11), false), null);
        transactionService.save(new Transaction(three.getId(), BigDecimal.valueOf(2000), true), null);
        transactionService.save(
                new Transaction(three.getId(), BigDecimal.valueOf(777.77), false), null);
        transactionService.save(
                new Transaction(three.getId(), BigDecimal.valueOf(1050.50), false), null);
        transactionService.save(
                new Transaction(three.getId(), BigDecimal.valueOf(632.11), false), null);
        transactionService.save(new Transaction(three.getId(), BigDecimal.valueOf(555), false), null);
        CurrentUser.logout();
    }

    private boolean handleUserChoice(int choice) {
        if (!CurrentUser.isLoggedIn() && UNAUTHENTICATED_CHOICES.contains(choice)) {
            choice = -1;
        }
        if (CurrentUser.isLoggedIn() && AUTHENTICATED_CHOICES.contains(choice)) {
            choice = -1;
        }
        switch (choice) {
            case 1 -> registrationUser();
            case 2 -> loginUser();
            case 3 -> displayAllCategories();
            case 4 -> addCategory();
            case 5 -> editCategory();
            case 6 -> addBudget();
            case 7 -> addTransaction(true);
            case 8 -> addTransaction(false);
            case 9 -> displayFinancialReport();
            case 0 -> {
                return exit();
            }
        }
        return true;
    }

    private void loginUser() {
        ConsoleOutputHandler.displayMsg("\nВход");
        String userLogin = ConsoleInputHandler.getUserTextInput("Введите login пользователя: ");
        String password = ConsoleInputHandler.getUserTextInput("Введите пароль: ");
        CurrentUser.setInstance(userService.login(userLogin, password));
        String msg = CurrentUser.isLoggedIn() ? "\nУспешный вход!\n" : "\nНеудачный вход!\n";
        ConsoleOutputHandler.displayMsg(msg);
        if (CurrentUser.isLoggedIn()) {
            loadUserData(CurrentUser.getInstance().getId());
        }
    }

    private void loadUserData(UUID id) {
        List<Transaction> transactions = fileDataService.loadUserTransactions(id);
        List<TransactionCategory> transactionCategories = fileDataService.loadUserCategories(id);
        transactionService.saveAll(transactions);
        transactionCategoryService.saveAll(transactionCategories);
    }

    private void registrationUser() {
        ConsoleOutputHandler.displayMsg("\nРегистрация пользователя");
        String userLogin = ConsoleInputHandler.getUserTextInput("Введите login пользователя: ");
        String userName = ConsoleInputHandler.getUserTextInput("Введите имя пользователя: ");
        String password = ConsoleInputHandler.getUserTextInput("Введите пароль: ");
        CurrentUser.setInstance(userService.registration(userLogin, password, userName));
        String msg =
                CurrentUser.isLoggedIn()
                        ? "\nРегистрация " + CurrentUser.getInstance().getLogin() + " прошла успешно!\n"
                        : "\nРегистрация не удалась\n";
        if (CurrentUser.isLoggedIn()) {
            fileDataService.saveUser(CurrentUser.getInstance());
        }
        ConsoleOutputHandler.displayMsg(msg);
    }

    private boolean exit() {
        if (CurrentUser.isLoggedIn()) {
            saveData();
            CurrentUser.logout();
            return true;
        }
        return false;
    }

    private void saveData() {
        User currentUser = CurrentUser.getInstance();
        fileDataService.saveUserData(
                currentUser,
                transactionService.getAllByUserId(currentUser.getId()),
                transactionCategoryService.getAllByUserId(currentUser.getId()));
    }

    private void displayAllCategories() {
        ConsoleOutputHandler.displayMsg("\nСписок категорий");
        List<TransactionCategory> transactionCategories =
                transactionCategoryService.getAllByUserId(CurrentUser.getInstance().getId());
        ConsoleOutputHandler.displayTransactionCategoryList(transactionCategories);
    }

    private void addCategory() {
        ConsoleOutputHandler.displayMsg("\nДобавление категории");
        String transactionCategoryName =
                ConsoleInputHandler.getUserTextInput("Введите название категории: ");
        TransactionCategory transactionCategoryRequest =
                new TransactionCategory(transactionCategoryName);
        TransactionCategory transactionCategory =
                transactionCategoryService.save(transactionCategoryRequest);
        String msg =
                transactionCategory != null
                        ? "\nДобавлена новая категория: " + transactionCategory.getCategoryName() + "\n"
                        : "\nДобавление не удалось\n";
        ConsoleOutputHandler.displayMsg(msg);
    }

    private void editCategory() {
        ConsoleOutputHandler.displayMsg("\nРедактирование категории");
        displayAllCategories();
        UUID transactionCategoryId =
                ConsoleInputHandler.getUserUUIDInput("Введите id категории для редактирования: ");
        String transactionCategoryName =
                ConsoleInputHandler.getUserTextInput("Введите название категории: ");
        TransactionCategory updated =
                transactionCategoryService.update(
                        transactionCategoryId, new TransactionCategory(transactionCategoryName));
        if (updated == null) {
            ConsoleOutputHandler.displayMsg("Ошибка: категория не найдена.");
        } else {
            ConsoleOutputHandler.displayMsg("Категория отредактирована.");
        }
    }

    private void addBudget() {
        ConsoleOutputHandler.displayMsg("\nУстановка бюджета для категории");
        displayAllCategories();
        UUID transactionCategoryId =
                ConsoleInputHandler.getUserUUIDInput("Введите id категории для установки бюджета: ");
        BigDecimal budget = ConsoleInputHandler.getUserBigDecimalInput("Введите сумму: ");
        TransactionCategory transactionCategory =
                transactionCategoryService.setBudget(transactionCategoryId, budget);
        if (transactionCategory == null) {
            ConsoleOutputHandler.displayMsg("Ошибка: категория не найдена.");
        } else {
            ConsoleOutputHandler.displayMsg("Категория отредактирована.");
        }
    }

    private void addTransaction(boolean isIncome) {
        ConsoleOutputHandler.displayMsg("\nДобавление транзакции");
        displayAllCategories();
        UUID transactionCategoryId =
                ConsoleInputHandler.getUserUUIDInput("Введите id категории для добавления транзакции: ");
        BigDecimal amount = ConsoleInputHandler.getUserBigDecimalInput("Введите сумму: ");
        BigDecimal budget = transactionCategoryService.getById(transactionCategoryId).getBudget();
        Transaction transaction =
                transactionService.save(new Transaction(transactionCategoryId, amount, isIncome), budget);
        String msg = transaction != null ? "\nДобавлена транзакция\n" : "\nДобавление не удалось\n";
        ConsoleOutputHandler.displayMsg(msg);
    }

    private void displayFinancialReport() {
        ConsoleOutputHandler.displayMsg("\nФинансовый отчет");
        BigDecimal totalIncomeByUserId =
                transactionService.getTotalIncomeByUserId(CurrentUser.getInstance().getId());
        Map<String, BigDecimal> incomeForCategoryByUserId =
                reportService.getIncomeForCategoryByUserId(CurrentUser.getInstance().getId());
        BigDecimal totalExpensesByUserId =
                transactionService.getTotalExpensesByUserId(CurrentUser.getInstance().getId());
        Map<String, BigDecimal> expensesForCategoryByUserId =
                reportService.getExpensesForCategoryByUserId(CurrentUser.getInstance().getId());
        Map<String, Map<String, BigDecimal>> categoryBudgetReport =
                reportService.getCategoryBudgetReport(CurrentUser.getInstance().getId());
        ConsoleOutputHandler.displayFinancialReport(
                totalIncomeByUserId,
                incomeForCategoryByUserId,
                totalExpensesByUserId,
                expensesForCategoryByUserId,
                categoryBudgetReport);
    }
}
