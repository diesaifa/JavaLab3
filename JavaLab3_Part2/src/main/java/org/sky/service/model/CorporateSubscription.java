package org.sky.service.model;

import lombok.Getter;
import lombok.ToString;
import lombok.Builder;

import org.sky.service.exception.InvalidSubscriptionException;

@Getter
@ToString(callSuper = true)
public class CorporateSubscription extends CloudStorage {
    private final int activeLicensesCount;

    @Builder
    public CorporateSubscription(String name, double basePrice, String storageSize,
                                 double balance, int activeLicensesCount) {
        super(name, basePrice, storageSize, balance);
        if (activeLicensesCount < 1) {
            throw new InvalidSubscriptionException("Количество лицензий должно быть положительным.");
        }
        this.activeLicensesCount = activeLicensesCount;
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
