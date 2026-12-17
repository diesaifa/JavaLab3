package org.sky.service;

import org.sky.service.billing.CloudManager;
import org.sky.service.exception.*;
import org.sky.service.model.*;
import org.sky.service.service.impl.EmailNotification;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        CloudManager manager = new CloudManager(new EmailNotification());

        UserSubscription user = new UserSubscription("Иван Петров", 500, "512 ГБ", 3000);
        CorporateSubscription company = new CorporateSubscription("Компания Альфа", 500, "2 ТБ", 20000, 5);
        UserSubscription lowBalance = new UserSubscription("Анна Смирнова", 500, "100 ГБ", 100);

        try {
            // Регистрация трёх подписок с несколькими услугами.
            user.addOption(new BackupOption("Резервное копирование", 100, 3));
            user.addOption(new BackupOption("Хранение дополнительных копий", 200));
            user.addPromo(new PromoCode("SAVE10", 10, LocalDate.now().plusDays(30)));

            company.addOption(new BackupOption("Резервное копирование", 100, 2));
            company.addOption(new BackupOption("Расширенное хранение копий", 300));
            company.addPromo(new PromoCode("BUSINESS5", 5, LocalDate.now().plusDays(30)));

            lowBalance.addOption(new BackupOption("Резервное копирование", 100));
            lowBalance.addOption(new BackupOption("Хранение дополнительных копий", 200));

            manager.registerSubscription("ivan@example.com", user);
            manager.registerSubscription("company@example.com", company);
            manager.registerSubscription("anna@example.com", lowBalance);
        } catch (DuplicateSubscriptionException | PromoCodeExpiredException e) {
            System.out.println("Ошибка регистрации: " + e.getMessage());
            return;
        }

        System.out.println("1. Успешная оплата");
        try {
            manager.processPaymentByEmail("ivan@example.com");
            manager.processPaymentByEmail("company@example.com");
        } catch (SubscriptionNotFoundException | PromoCodeExpiredException | InsufficientFundsException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n2. Несуществующий Email");
        try {
            manager.processPaymentByEmail("fake@mail.com");
        } catch (SubscriptionNotFoundException | PromoCodeExpiredException | InsufficientFundsException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } finally {
            System.out.println("Попытка оплаты завершена.");
        }

        System.out.println("\n3. Отрицательная стоимость подписки");
        try {
            new UserSubscription("Тест", -500, "100 ГБ", 1000);
        } catch (InvalidSubscriptionException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n4. Повторная регистрация");
        try {
            manager.registerSubscription("ivan@example.com", user);
        } catch (DuplicateSubscriptionException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n5. Просроченный промокод");
        try {
            user.addPromo(new PromoCode("OLD10", 10, LocalDate.now().minusDays(1)));
        } catch (PromoCodeExpiredException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n6. Недостаточно средств");
        try {
            manager.processPaymentByEmail("anna@example.com");
        } catch (SubscriptionNotFoundException | PromoCodeExpiredException | InsufficientFundsException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n7. Некорректный промокод");
        try {
            new PromoCode("BAD CODE", 150, LocalDate.now().plusDays(1));
        } catch (InvalidPromoCodeException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n8. Некорректный Email");
        try {
            manager.registerSubscription("invalid-email", user);
        } catch (InvalidEmailException | DuplicateSubscriptionException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\nОбщая статистика:");
        System.out.println("Зарегистрировано подписок: " + manager.getSubscriptionsCount());
        System.out.println("Оплачено подписок: " + manager.getPaidOrdersCount());
        System.out.printf("Выручка: %.2f руб.%n", manager.getPaidRevenue());
        System.out.println("Программа завершила работу без аварийного завершения.");
    }
}
