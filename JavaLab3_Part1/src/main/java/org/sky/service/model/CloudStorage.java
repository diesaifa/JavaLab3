package org.sky.service.model;

import org.sky.service.exception.InsufficientFundsException;
import org.sky.service.exception.InvalidSubscriptionException;
import org.sky.service.exception.PromoCodeExpiredException;
import java.util.ArrayList;
import java.util.List;

public abstract class CloudStorage {
    private final String name;
    private final double basePrice;
    private final String storageSize;
    private double balance;

    // Динамические списки дополнительных услуг и промокодов.
    private final List<BackupOption> appliedOptions = new ArrayList<>();
    private final List<PromoCode> appliedPromos = new ArrayList<>();

    protected CloudStorage(String name, double basePrice, String storageSize, double balance) {
        if (name == null || name.isBlank()
                || !Double.isFinite(basePrice) || basePrice <= 0
                || !Double.isFinite(balance) || balance < 0) {
            throw new InvalidSubscriptionException("Некорректные данные подписки.");
        }
        if (!"100 ГБ".equals(storageSize) && !"512 ГБ".equals(storageSize)
                && !"2 ТБ".equals(storageSize)) {
            throw new InvalidSubscriptionException("Неизвестный тариф: " + storageSize);
        }
        this.name = name;
        this.basePrice = basePrice;
        this.storageSize = storageSize;
        this.balance = balance;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getStorageSize() {
        return storageSize;
    }

    public double getBalance() {
        return balance;
    }

    // Копии списков защищают коллекции от обхода проверок при добавлении.
    public List<BackupOption> getAppliedOptions() {
        return List.copyOf(appliedOptions);
    }

    public List<PromoCode> getAppliedPromos() {
        return List.copyOf(appliedPromos);
    }

    public void addOption(BackupOption option) {
        if (option == null) {
            throw new IllegalArgumentException("Дополнительная услуга не указана.");
        }
        appliedOptions.add(option);
    }

    public void addPromo(PromoCode promo) throws PromoCodeExpiredException {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод не указан.");
        }
        promo.checkExpiration();
        appliedPromos.add(promo);
    }

    public void checkPromos() throws PromoCodeExpiredException {
        for (PromoCode promo : appliedPromos) {
            promo.checkExpiration();
        }
    }

    // Коэффициенты тарифов сохранены из ЛР2.
    protected double calculateTariffPrice() {
        double coefficient = switch (storageSize) {
            case "100 ГБ" -> 1.0;
            case "512 ГБ" -> 2.0;
            case "2 ТБ" -> 4.0;
            default -> throw new InvalidSubscriptionException("Неизвестный тариф.");
        };
        return basePrice * coefficient;
    }

    // Скидки применяются последовательно к полной стоимости.
    protected double applyPromos(double price) {
        for (PromoCode promo : appliedPromos) {
            if (!promo.getExpirationDate().isBefore(java.time.LocalDate.now())) {
                price = promo.applyDiscount(price);
            }
        }
        return price;
    }

    public abstract double calculateBillingPrice();

    public void debit(double amount) throws InsufficientFundsException {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new InvalidSubscriptionException("Некорректная сумма оплаты.");
        }
        if (balance < amount) {
            throw new InsufficientFundsException("Недостаточно средств у клиента " + name + ".");
        }
        balance -= amount;
    }
}
