package org.sky.service.service.impl;

import org.sky.service.service.NotificationService;

public class SmsNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null || !recipient.matches("(\\+7|8)[0-9]{10}")) {
            throw new IllegalArgumentException("Некорректный номер телефона.");
        }
        System.out.println("[SMS] " + recipient + ": " + message);
    }
}
