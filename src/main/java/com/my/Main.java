/*\n * Copyright 2025\n */
package com.my;

import com.my.app.AppFactory;
import com.my.app.ConsoleApp;

public class Main {
    public static void main(String[] args) {
        AppFactory appFactory = new AppFactory();
        ConsoleApp consoleApp = appFactory.createConsoleApp();
        consoleApp.start();
    }
}
