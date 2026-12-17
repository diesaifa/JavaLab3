package org.sky.service.service.impl;

import org.sky.service.service.NotificationService;

// Имитация отправки письма: уведомление выводится в консоль.
public class EmailNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.println("[EMAIL] " + recipient + ": " + message);
    }
}
