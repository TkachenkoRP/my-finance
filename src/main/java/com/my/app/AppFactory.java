package com.my.app;

import com.my.repository.TransactionCategoryRepository;
import com.my.repository.TransactionRepository;
import com.my.repository.UserRepository;
import com.my.repository.impl.InMemoryTransactionCategoryRepositoryImpl;
import com.my.repository.impl.InMemoryTransactionRepositoryImpl;
import com.my.repository.impl.InMemoryUserRepositoryImpl;
import com.my.service.FileDataService;
import com.my.service.NotificationService;
import com.my.service.ReportService;
import com.my.service.TransactionCategoryService;
import com.my.service.TransactionService;
import com.my.service.UserService;
import com.my.service.impl.ConsoleNotificationServiceImpl;
import com.my.service.impl.ReportServiceImpl;
import com.my.service.impl.TransactionCategoryServiceImpl;
import com.my.service.impl.TransactionServiceImpl;
import com.my.service.impl.UserServiceImpl;

public class AppFactory {

    private final UserService userService;
    private final TransactionCategoryService categoryService;
    private final TransactionService transactionService;
    private final ReportService reportService;
    private final FileDataService fileDataService;

    public AppFactory() {
        UserRepository userRepository = new InMemoryUserRepositoryImpl();
        TransactionRepository transactionRepository = new InMemoryTransactionRepositoryImpl();
        TransactionCategoryRepository categoryRepository =
                new InMemoryTransactionCategoryRepositoryImpl();
        NotificationService notificationService = new ConsoleNotificationServiceImpl();

        this.userService = new UserServiceImpl(userRepository);
        this.categoryService = new TransactionCategoryServiceImpl(categoryRepository);
        this.transactionService =
                new TransactionServiceImpl(transactionRepository, notificationService);
        this.reportService = new ReportServiceImpl(transactionService, categoryService);
        this.fileDataService = new FileDataService();
    }

    public ConsoleApp createConsoleApp() {
        return new ConsoleApp(
                userService, categoryService, transactionService, reportService, fileDataService);
    }
}
