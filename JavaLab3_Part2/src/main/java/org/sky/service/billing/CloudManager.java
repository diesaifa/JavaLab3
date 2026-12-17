package org.sky.service.billing;

import org.sky.service.exception.*;
import org.sky.service.model.CloudStorage;
import org.sky.service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RequiredArgsConstructor
public class CloudManager {
    private final Map<String, CloudStorage> database = new HashMap<>();
    private final NotificationService notificationService;
    private int paidOrdersCount;
    private double paidRevenue;

    public void registerSubscription(String email, CloudStorage sub)
            throws DuplicateSubscriptionException {
        if (email == null || !email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")) {
            throw new InvalidEmailException("Некорректный Email: " + email);
        }
        if (sub == null) {
            throw new IllegalArgumentException("Подписка не указана.");
        }
        String key = email.toLowerCase(Locale.ROOT);
        if (database.containsKey(key)) {
            throw new DuplicateSubscriptionException("Email " + email + " уже зарегистрирован.");
        }
        database.put(key, sub);
    }

    public CloudStorage findSubscription(String email) throws SubscriptionNotFoundException {
        CloudStorage sub = email == null ? null : database.get(email.toLowerCase(Locale.ROOT));
        if (sub == null) {
            throw new SubscriptionNotFoundException("Пользователь с Email " + email + " не зарегистрирован.");
        }
        return sub;
    }

    public void processPaymentByEmail(String email)
            throws SubscriptionNotFoundException, PromoCodeExpiredException, InsufficientFundsException {
        CloudStorage sub = findSubscription(email);
        sub.checkPromos();
        double price = sub.calculateBillingPrice();
        sub.debit(price);
        paidOrdersCount++;
        paidRevenue += price;

        System.out.println("Подписка оплачена: " + sub.getName());
        System.out.printf("Стоимость: %.2f руб.%n", price);
        System.out.printf("Остаток баланса: %.2f руб.%n", sub.getBalance());
        notificationService.sendNotification(
                String.format("Подписка оплачена. Сумма: %.2f руб.", price), email);
    }

    public int getSubscriptionsCount() {
        return database.size();
    }

    public int getPaidOrdersCount() {
        return paidOrdersCount;
    }

    public double getPaidRevenue() {
        return paidRevenue;
    }

    // Stream API: фильтрация клиентов по итоговой стоимости подписки.
    public List<CloudStorage> findVipClients(double minimumPrice) {
        return database.values().stream()
                .filter(sub -> sub.calculateBillingPrice() > minimumPrice)
                .toList();
    }

    // Суммарная стоимость всех подписок в реестре (не только оплаченных).
    public double calculateTotalRevenue() {
        return database.values().stream()
                .mapToDouble(CloudStorage::calculateBillingPrice)
                .sum();
    }

    // Количество подписок заданного объёма хранилища.
    public long countByTariff(String storageSize) {
        return database.values().stream()
                .filter(sub -> sub.getStorageSize().equals(storageSize))
                .count();
    }
}
