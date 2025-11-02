/*\n * Copyright 2025\n */
package com.my.io;

import java.math.BigDecimal;
import java.util.Scanner;
import java.util.UUID;

public class ConsoleInputHandler {
    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInputHandler() {
    }

    public static String getUserTextInput(String request) {
        ConsoleOutputHandler.displayMsg(request);
        return SCANNER.next();
    }

    public static int getUserIntegerInput(String request) {
        while (true) {
            ConsoleOutputHandler.displayMsg(request);
            if (SCANNER.hasNextInt()) {
                return SCANNER.nextInt();
            } else {
                ConsoleOutputHandler.displayMsg("Неверное значение!\n");
                SCANNER.next();
            }
        }
    }

    public static UUID getUserUUIDInput(String request) {
        while (true) {
            ConsoleOutputHandler.displayMsg(request);
            String input = SCANNER.next();
            try {
                return UUID.fromString(input);
            } catch (IllegalArgumentException e) {
                ConsoleOutputHandler.displayMsg(
                        "Неверный формат UUID! Используйте формат: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx\n");
            }
        }
    }

    public static BigDecimal getUserBigDecimalInput(String request) {
        while (true) {
            ConsoleOutputHandler.displayMsg(request);
            String input = SCANNER.next();
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                ConsoleOutputHandler.displayMsg("Неверное значение! Пожалуйста, введите число.\n");
            }
        }
    }
}
