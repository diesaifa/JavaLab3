package org.sky.service.model;

import org.sky.service.exception.InvalidSubscriptionException;

public class CorporateSubscription extends CloudStorage {
    private final int activeLicensesCount;

    public CorporateSubscription(String name, double basePrice, String storageSize,
                                 double balance, int activeLicensesCount) {
        super(name, basePrice, storageSize, balance);
        if (activeLicensesCount < 1) {
            throw new InvalidSubscriptionException("Количество лицензий должно быть положительным.");
        }
        this.activeLicensesCount = activeLicensesCount;
    }

    public int getActiveLicensesCount() {
        return activeLicensesCount;
    }

    @Override
    public double calculateBillingPrice() {
        double price = calculateTariffPrice() * activeLicensesCount;
        for (BackupOption option : getAppliedOptions()) {
            price += option.calculatePrice();
        }
        return applyPromos(price);
    }
}
