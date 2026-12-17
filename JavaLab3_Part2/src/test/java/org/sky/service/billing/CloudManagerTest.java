package org.sky.service.billing;

import org.junit.jupiter.api.Test;
import org.sky.service.exception.*;
import org.sky.service.model.*;
import org.sky.service.service.impl.EmailNotification;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CloudManagerTest {
    @Test
    void calculatesPriceWithOptionsAndPromo() throws PromoCodeExpiredException {
        // Arrange — базовая цена 500, тариф 512 ГБ (коэффициент 2).
        UserSubscription sub = new UserSubscription("Иван", 500, "512 ГБ", 3000);
        sub.addOption(new BackupOption("Резервное копирование", 100, 3));
        sub.addOption(new BackupOption("Хранение копий", 200));
        sub.addPromo(new PromoCode("SAVE10", 10, LocalDate.now().plusDays(1)));

        // Act
        double price = sub.calculateBillingPrice();

        // Assert — (500 * 2 + 100 * 3 + 200) * 0,9 = 1350.
        assertEquals(1350.0, price, 0.0001);
    }

    @Test
    void rejectsNegativeBasePrice() {
        // Arrange
        String name = "Иван";

        // Act + Assert
        assertThrows(InvalidSubscriptionException.class,
                () -> new UserSubscription(name, -500, "100 ГБ", 1000));
    }

    @Test
    void rejectsPaymentForUnknownEmail() {
        // Arrange
        CloudManager manager = new CloudManager(new EmailNotification());

        // Act + Assert
        assertThrows(SubscriptionNotFoundException.class,
                () -> manager.processPaymentByEmail("fake@mail.com"));
    }

    @Test
    void findsOnlyVipClients() throws DuplicateSubscriptionException {
        // Arrange — стоимости 500, 1000 и 2000.
        CloudManager manager = new CloudManager(new EmailNotification());
        UserSubscription standard = new UserSubscription("Иван", 500, "100 ГБ", 5000);
        UserSubscription medium = new UserSubscription("Анна", 500, "512 ГБ", 5000);
        UserSubscription vip = new UserSubscription("Пётр", 500, "2 ТБ", 5000);
        manager.registerSubscription("ivan@example.com", standard);
        manager.registerSubscription("anna@example.com", medium);
        manager.registerSubscription("petr@example.com", vip);

        // Act
        List<CloudStorage> result = manager.findVipClients(1000);

        // Assert — подписка ровно на пороге не считается VIP.
        assertEquals(List.of(vip), result);
    }

    @Test
    void calculatesTotalRevenue() throws DuplicateSubscriptionException {
        // Arrange — обычная подписка 500 и корпоративная 500 * 2 * 3.
        CloudManager manager = new CloudManager(new EmailNotification());
        manager.registerSubscription("ivan@example.com",
                new UserSubscription("Иван", 500, "100 ГБ", 5000));
        manager.registerSubscription("company@example.com",
                new CorporateSubscription("Компания", 500, "512 ГБ", 10000, 3));

        // Act
        double totalRevenue = manager.calculateTotalRevenue();

        // Assert
        assertEquals(3500.0, totalRevenue, 0.0001);
    }

    @Test
    void rejectsDuplicateEmail() throws DuplicateSubscriptionException {
        // Arrange
        CloudManager manager = new CloudManager(new EmailNotification());
        UserSubscription first = new UserSubscription("Иван", 500, "100 ГБ", 5000);
        UserSubscription second = new UserSubscription("Анна", 500, "512 ГБ", 5000);
        manager.registerSubscription("ivan@example.com", first);

        // Act + Assert
        assertThrows(DuplicateSubscriptionException.class,
                () -> manager.registerSubscription("ivan@example.com", second));
        assertEquals(1, manager.getSubscriptionsCount());
    }

    @Test
    void rejectsPaymentWithInsufficientBalance() throws DuplicateSubscriptionException {
        // Arrange
        CloudManager manager = new CloudManager(new EmailNotification());
        UserSubscription sub = new UserSubscription("Иван", 500, "100 ГБ", 100);
        manager.registerSubscription("ivan@example.com", sub);

        // Act + Assert
        assertThrows(InsufficientFundsException.class,
                () -> manager.processPaymentByEmail("ivan@example.com"));
        assertEquals(100.0, sub.getBalance(), 0.0001);
        assertEquals(0, manager.getPaidOrdersCount());
    }
}
