/*\n * Copyright 2025\n */
package com.my.service.impl;

import com.my.io.ConsoleOutputHandler;
import com.my.service.NotificationService;

public class ConsoleNotificationServiceImpl implements NotificationService {
    @Override
    public void sendNotification(String msg) {
        ConsoleOutputHandler.displayMsg("***** Notification: " + msg);
    }
}
